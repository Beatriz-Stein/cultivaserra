package br.com.cultivaserra.service;

import static br.com.cultivaserra.service.MapeadorMedidasLaudo.FATOR_K;
import static br.com.cultivaserra.service.MapeadorMedidasLaudo.FATOR_NA;
import static br.com.cultivaserra.service.MapeadorMedidasLaudo.formatar;

import br.com.cultivaserra.service.MapeadorMedidasLaudo.Campo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Confere os números lidos com os índices que o próprio laboratório calculou e imprimiu no laudo
 * (soma de bases, CTC a pH 7, relações Ca/Mg, Ca/K e Mg/K e a % da CTC de cada base).
 *
 * Cada índice é uma "conta" que envolve alguns nutrientes. Um nutriente só é apontado quando a maioria
 * das contas de que ele participa não fecha. Assim, se a leitura errou só uma linha de índice (por exemplo,
 * a "% de K na CTC", que fica num bloco apertado do laudo), o nutriente que está certo não é acusado:
 * as outras contas dele fecham. Só gera avisos; quem decide é a pessoa, na tela de conferência.
 */
final class CoerenciaLaudo {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    /** Uma conta do laudo: o valor impresso, o valor que os números lidos dão e os nutrientes envolvidos. */
    private record Conta(String nome, BigDecimal informado, BigDecimal calculado, Set<Campo> envolvidos, boolean fecha) {
    }

    private static final Map<Campo, String> NOMES = new LinkedHashMap<>();

    static {
        NOMES.put(Campo.CALCIO, "cálcio");
        NOMES.put(Campo.MAGNESIO, "magnésio");
        NOMES.put(Campo.POTASSIO, "potássio");
        NOMES.put(Campo.SODIO, "sódio");
        NOMES.put(Campo.ALUMINIO, "alumínio");
        NOMES.put(Campo.H_AL, "H + Al");
    }

    private CoerenciaLaudo() {
    }

    static void conferir(Map<Campo, BigDecimal> v, List<String> avisos) {
        List<Conta> contas = montarContas(v);

        // 1ª etapa: nutrientes em que a maioria clara das contas não fecha.
        Set<Campo> suspeitos = EnumSet.noneOf(Campo.class);
        for (Campo campo : NOMES.keySet()) {
            if (falhas(contas, campo, Set.of()).size() > acertos(contas, campo, Set.of())) suspeitos.add(campo);
        }
        // 2ª etapa: para os outros, as contas que envolvem um nutriente já apontado não contam
        // (se cálcio e magnésio estão trocados, a relação Ca/K falha por causa deles, não do potássio).
        Set<Campo> apontados = EnumSet.noneOf(Campo.class);
        apontados.addAll(suspeitos);
        for (Campo campo : NOMES.keySet()) {
            if (suspeitos.contains(campo)) continue;
            List<Conta> naoFecham = falhas(contas, campo, suspeitos);
            if (!naoFecham.isEmpty() && naoFecham.size() >= acertos(contas, campo, suspeitos)) apontados.add(campo);
        }

        for (Campo campo : NOMES.keySet()) {
            if (!apontados.contains(campo)) continue;
            String quais = String.join(", ", falhas(contas, campo, Set.of()).stream().map(Conta::nome).distinct().toList());
            avisos.add("Confira o " + NOMES.get(campo) + ": o valor lido (" + formatar(v.get(campo)) + ") não fecha com "
                    + quais + " do laudo. Compare com o papel.");
        }
    }

    /** Contas que envolvem o campo e não fecham, desconsiderando as que envolvem algum campo de "ignorar". */
    private static List<Conta> falhas(List<Conta> contas, Campo campo, Set<Campo> ignorar) {
        return contas.stream().filter(c -> c.envolvidos().contains(campo) && !c.fecha() && semComum(c, campo, ignorar)).toList();
    }

    private static int acertos(List<Conta> contas, Campo campo, Set<Campo> ignorar) {
        return (int) contas.stream().filter(c -> c.envolvidos().contains(campo) && c.fecha() && semComum(c, campo, ignorar)).count();
    }

    private static boolean semComum(Conta conta, Campo campo, Set<Campo> ignorar) {
        return conta.envolvidos().stream().noneMatch(outro -> outro != campo && ignorar.contains(outro));
    }

    private static List<Conta> montarContas(Map<Campo, BigDecimal> v) {
        BigDecimal ca = v.get(Campo.CALCIO);
        BigDecimal mg = v.get(Campo.MAGNESIO);
        BigDecimal k = v.get(Campo.POTASSIO);
        BigDecimal na = v.get(Campo.SODIO);
        BigDecimal al = v.get(Campo.ALUMINIO);
        BigDecimal hAl = v.get(Campo.H_AL);
        BigDecimal sbLaudo = v.get(Campo.SOMA_BASES);
        BigDecimal tLaudo = v.get(Campo.CTC_POTENCIAL);
        BigDecimal kCmolc = k == null ? null : k.divide(FATOR_K, 6, RoundingMode.HALF_UP);
        BigDecimal naCmolc = na == null ? null : na.divide(FATOR_NA, 6, RoundingMode.HALF_UP);

        List<Conta> contas = new ArrayList<>();

        // Soma de bases = Ca + Mg + K + Na (o sódio entra só se o laudo trouxer)
        if (sbLaudo != null && ca != null && mg != null && kCmolc != null) {
            BigDecimal soma = ca.add(mg).add(kCmolc).add(naCmolc == null ? BigDecimal.ZERO : naCmolc);
            Set<Campo> envolvidos = naCmolc == null ? Set.of(Campo.CALCIO, Campo.MAGNESIO, Campo.POTASSIO)
                    : Set.of(Campo.CALCIO, Campo.MAGNESIO, Campo.POTASSIO, Campo.SODIO);
            contas.add(conta("a soma de bases", sbLaudo, soma, envolvidos, "0.15", "0.2"));
        }

        // CTC a pH 7 = soma de bases + (H + Al). Usa a soma de bases do laudo, que já foi conferida acima.
        if (tLaudo != null && sbLaudo != null && hAl != null) {
            contas.add(conta("a CTC a pH 7", tLaudo, sbLaudo.add(hAl), Set.of(Campo.H_AL), "0.02", "0.06"));
        }

        // Relações entre bases (pegam cálcio e magnésio trocados de lugar, potássio errado...)
        relacao(contas, "a relação Ca/Mg", v.get(Campo.RELACAO_CA_MG), ca, mg, Campo.CALCIO, Campo.MAGNESIO);
        relacao(contas, "a relação Ca/K", v.get(Campo.RELACAO_CA_K), ca, kCmolc, Campo.CALCIO, Campo.POTASSIO);
        relacao(contas, "a relação Mg/K", v.get(Campo.RELACAO_MG_K), mg, kCmolc, Campo.MAGNESIO, Campo.POTASSIO);

        // % da CTC ocupada por cada base: base / T
        if (tLaudo != null && tLaudo.signum() > 0) {
            Map<Campo, BigDecimal> calculadas = new LinkedHashMap<>();
            calculadas.put(Campo.CALCIO, porcentagemDaCtc(ca, tLaudo));
            calculadas.put(Campo.MAGNESIO, porcentagemDaCtc(mg, tLaudo));
            calculadas.put(Campo.POTASSIO, porcentagemDaCtc(kCmolc, tLaudo));
            calculadas.put(Campo.ALUMINIO, porcentagemDaCtc(al, tLaudo));
            porcentagem(contas, v.get(Campo.PCT_CTC_CALCIO), Campo.CALCIO, calculadas);
            porcentagem(contas, v.get(Campo.PCT_CTC_MAGNESIO), Campo.MAGNESIO, calculadas);
            porcentagem(contas, v.get(Campo.PCT_CTC_POTASSIO), Campo.POTASSIO, calculadas);
            porcentagem(contas, v.get(Campo.PCT_CTC_ALUMINIO), Campo.ALUMINIO, calculadas);
        }
        return contas;
    }

    private static BigDecimal porcentagemDaCtc(BigDecimal cmolc, BigDecimal t) {
        return cmolc == null ? null : cmolc.multiply(CEM).divide(t, 2, RoundingMode.HALF_UP);
    }

    /**
     * Se a % lida para uma base é a % de OUTRA base, a linha de índice foi lida no lugar errado (o bloco de
     * porcentagens é apertado no laudo): essa conta não prova nada contra ninguém e fica de fora.
     */
    private static void porcentagem(List<Conta> contas, BigDecimal informada, Campo campo, Map<Campo, BigDecimal> calculadas) {
        BigDecimal calculada = calculadas.get(campo);
        if (informada == null || calculada == null) return;
        Conta conta = conta("a % da CTC", informada, calculada, Set.of(campo), "0.08", "1");
        boolean eDeOutraBase = calculadas.entrySet().stream()
                .anyMatch(outra -> outra.getKey() != campo && outra.getValue() != null
                        && !diferente(outra.getValue(), informada, "0.08", "0.3"));
        if (conta.fecha() || !eDeOutraBase) contas.add(conta);
    }

    private static void relacao(List<Conta> contas, String nome, BigDecimal informada, BigDecimal a, BigDecimal b, Campo campoA, Campo campoB) {
        if (informada == null || a == null || b == null || b.signum() <= 0) return;
        contas.add(conta(nome, informada, a.divide(b, 4, RoundingMode.HALF_UP), Set.of(campoA, campoB), "0.1", "0.3"));
    }

    private static Conta conta(String nome, BigDecimal informado, BigDecimal calculado, Set<Campo> envolvidos, String fracao, String minimo) {
        return new Conta(nome, informado, calculado, envolvidos, !diferente(calculado, informado, fracao, minimo));
    }

    /** Diferença maior que a folga: a maior entre uma fração do valor informado e um mínimo absoluto (arredondamento do laudo). */
    private static boolean diferente(BigDecimal calculado, BigDecimal informado, String fracao, String minimoAbsoluto) {
        BigDecimal folga = informado.abs().multiply(new BigDecimal(fracao)).max(new BigDecimal(minimoAbsoluto));
        return calculado.subtract(informado).abs().compareTo(folga) > 0;
    }
}
