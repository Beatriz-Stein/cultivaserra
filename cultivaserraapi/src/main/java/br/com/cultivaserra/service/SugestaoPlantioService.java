package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.SugestaoPlantioResponseDTO;
import br.com.cultivaserra.dto.SugestaoPlantioResponseDTO.GrupoSugestao;
import br.com.cultivaserra.dto.SugestaoPlantioResponseDTO.Sugestao;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.CulturaRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sugere o que plantar em um talhão por regras agronômicas explicáveis:
 * cada ajuste de pontuação gera uma frase em linguagem simples para o produtor.
 */
@Service
@RequiredArgsConstructor
public class SugestaoPlantioService {

    private static final int PONTUACAO_BASE = 60;

    private final TalhaoService talhaoService;
    private final CulturaRepository culturaRepository;
    private final AnaliseSoloRepository analiseSoloRepository;
    private final PlantioRepository plantioRepository;
    private final FertilidadeSoloService fertilidadeSoloService;

    /**
     * Exigências de cada tipo de cultura usadas nas regras. A V desejada (sem irrigação / com irrigação) vem do capítulo
     * 6 do Manual do Incaper (Prezotti et al., 2007): café p. 113; banana p. 133 e 135; alface p. 172; brássicas p. 184;
     * gengibre p. 193; inhame p. 194; tomate p. 211; pimenta-do-reino p. 226; cana p. 242; feijão p. 245; mandioca
     * p. 249; milho p. 250. "Outra" usa o mínimo de 60% que
     * o Guia (p. 44) indica para culturas anuais e perenes.
     */
    enum Perfil {
        CAFE(60, 60, false, false, true),
        MILHO(60, 70, false, false, false),
        FEIJAO(60, 70, true, false, false),
        TOMATE(70, 70, true, true, false),
        ALFACE(70, 70, true, true, false),
        BRASSICAS(70, 70, true, true, false),
        BANANA(70, 80, false, false, true),
        GENGIBRE(60, 60, true, false, false),
        INHAME(50, 50, false, false, false),
        AIPIM(50, 50, false, false, false),
        PIMENTA_DO_REINO(70, 70, false, false, true),
        CANA(60, 60, false, false, true),
        OUTRA(60, 60, false, false, false);

        /** V desejada sem irrigação. */
        final int saturacaoBasesIdeal;
        /** V desejada com irrigação (igual à de sequeiro quando o Manual não distingue). */
        final int saturacaoBasesIrrigado;
        final boolean sensivelAluminio;
        final boolean hortalica;
        final boolean perene;

        Perfil(int saturacaoBasesIdeal, int saturacaoBasesIrrigado, boolean sensivelAluminio, boolean hortalica, boolean perene) {
            this.saturacaoBasesIdeal = saturacaoBasesIdeal;
            this.saturacaoBasesIrrigado = saturacaoBasesIrrigado;
            this.sensivelAluminio = sensivelAluminio;
            this.hortalica = hortalica;
            this.perene = perene;
        }

        int saturacaoBases(boolean irrigado) {
            return irrigado ? saturacaoBasesIrrigado : saturacaoBasesIdeal;
        }

        static Perfil de(String nomeCultura) {
            String nome = normalizar(nomeCultura);
            if (nome.contains("cafe")) return CAFE;
            if (nome.contains("milho")) return MILHO;
            if (nome.contains("feijao")) return FEIJAO;
            if (nome.contains("tomate")) return TOMATE;
            if (nome.contains("alface")) return ALFACE;
            if (nome.contains("brassica") || nome.contains("repolho") || nome.contains("couve")) return BRASSICAS;
            if (nome.contains("banana")) return BANANA;
            if (nome.contains("gengibre")) return GENGIBRE;
            if (nome.contains("inhame") || nome.contains("taro")) return INHAME;
            if (nome.contains("aipim") || nome.contains("mandioca")) return AIPIM;
            if (nome.contains("pimenta-do-reino") || nome.contains("pimenta do reino")) return PIMENTA_DO_REINO;
            if (nome.contains("cana")) return CANA;
            return OUTRA;
        }
    }

    private record Contexto(
            Talhao talhao,
            AnaliseSolo analise,
            BigDecimal saturacaoBases,
            boolean irrigado,
            Plantio ultimoPlantio
    ) {
    }

    @Transactional(readOnly = true)
    public SugestaoPlantioResponseDTO sugerir(Long talhaoId) {
        Talhao talhao = talhaoService.obterEntidadeDoUsuario(talhaoId);
        List<AnaliseSolo> analises = analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(talhaoId);
        AnaliseSolo analise = analises.isEmpty() ? null : analises.getFirst();
        List<Plantio> plantios = plantioRepository.findByTalhaoIdOrderByDataInicioDesc(talhaoId);
        // Talhão com mais de uma cultura ao mesmo tempo (ex.: café e banana): uma lista de "o que plantar depois" para
        // cada uma. Sem nada em andamento, a referência é o último plantio.
        List<Plantio> emAndamento = plantios.stream()
                .filter(p -> !PlantioService.statusAtual(p).isEncerrado())
                .filter(distintoPorCultura())
                .toList();
        List<Plantio> referencias = !emAndamento.isEmpty() ? emAndamento : plantios.isEmpty() ? List.of() : List.of(plantios.getFirst());
        BigDecimal saturacao = analise == null ? null : saturacaoBases(analise);
        boolean irrigado = talhao.getTipoIrrigacao() != null && !normalizar(talhao.getTipoIrrigacao().getNome()).contains("sequeiro");

        List<GrupoSugestao> porCultura = referencias.stream()
                .map(plantio -> new GrupoSugestao(plantio.getCultura().getNome(), !PlantioService.statusAtual(plantio).isEncerrado(),
                        avaliarTodas(new Contexto(talhao, analise, saturacao, irrigado, plantio))))
                .toList();
        Contexto geral = new Contexto(talhao, analise, saturacao, irrigado, referencias.isEmpty() ? null : referencias.getFirst());
        List<Sugestao> sugestoes = porCultura.isEmpty() ? avaliarTodas(geral) : porCultura.getFirst().sugestoes();

        return new SugestaoPlantioResponseDTO(
                talhao.getId(),
                talhao.getNome(),
                talhao.getPropriedade().getNome(),
                talhao.getPropriedade().getMunicipio() == null ? null : talhao.getPropriedade().getMunicipio().getNome(),
                talhao.getDeclividade(),
                talhao.getTipoIrrigacao() == null ? null : talhao.getTipoIrrigacao().getNome(),
                analise == null ? null : analise.getDataAnalise(),
                situacaoSolo(geral),
                plantios.isEmpty() ? null : nomes(referencias),
                emAndamento.isEmpty() ? null : nomes(emAndamento),
                preparoSolo(geral),
                sugestoes,
                porCultura
        );
    }

    private List<Sugestao> avaliarTodas(Contexto contexto) {
        List<Sugestao> sugestoes = new ArrayList<>(culturaRepository.findAll().stream()
                .map(cultura -> avaliar(cultura, contexto))
                .toList());
        sugestoes.sort(Comparator.comparingInt(Sugestao::pontuacao).reversed());
        return sugestoes;
    }

    private static Predicate<Plantio> distintoPorCultura() {
        Set<Long> vistas = new HashSet<>();
        return plantio -> vistas.add(plantio.getCultura().getId());
    }

    private static String nomes(List<Plantio> plantios) {
        List<String> lista = plantios.stream().map(p -> p.getCultura().getNome()).toList();
        return lista.size() == 1 ? lista.getFirst()
                : String.join(", ", lista.subList(0, lista.size() - 1)) + " e " + lista.getLast();
    }

    /**
     * Só entra na comparação o que tem fonte: a V desejada de cada cultura (Manual do Incaper, cap. 6) e a rotação
     * (ver {@link #rotacao}). As regras de declividade, alumínio, matéria orgânica e irrigação foram retiradas por não
     * terem referência; a nota só serve para ordenar as culturas.
     */
    Sugestao avaliar(Cultura cultura, Contexto contexto) {
        Perfil perfil = Perfil.de(cultura.getNome());
        List<String> positivos = new ArrayList<>();
        List<String> cuidados = new ArrayList<>();
        int pontos = PONTUACAO_BASE;

        BigDecimal v = contexto.saturacaoBases();
        if (v == null) {
            cuidados.add("Sem análise de solo, não dá para comparar as culturas.");
        } else {
            int desejada = perfil.saturacaoBases(contexto.irrigado());
            int diferenca = desejada - v.intValue();
            if (diferenca > 0) {
                pontos -= diferenca / 2 + 5;
                cuidados.add("O solo está ácido para esta cultura: ela pede saturação por bases de " + desejada
                        + "% e o solo tem " + v.intValue() + "%. Aplique calcário antes de plantar.");
            } else {
                pontos += 10;
                positivos.add("A acidez do solo já está boa para esta cultura (ela pede saturação por bases de " + desejada + "%).");
            }
        }

        pontos += rotacao(cultura, perfil, contexto.ultimoPlantio(), positivos, cuidados);

        int pontuacao = Math.max(0, Math.min(100, pontos));
        return new Sugestao(cultura.getId(), cultura.getNome(), cultura.getCicloDias(), pontuacao, nivel(pontuacao), positivos, cuidados);
    }

    /**
     * Rotação com o que foi plantado antes no talhão (só para culturas anuais; nas perenes não há rotação a cada safra).
     * Fontes: evitar a sucessão com a mesma cultura (Chaveiro et al., 2022, Research, Society and Development 11(9),
     * p. 7); o princípio básico é escolher famílias botânicas distintas e incluir gramíneas, como o milho, na rotação
     * com hortaliças (Lourenço Jr., Lopes e Reis, 2016, Embrapa Hortaliças, Circular Técnica 152, p. 7).
     */
    private static int rotacao(Cultura cultura, Perfil perfil, Plantio ultimo, List<String> positivos, List<String> cuidados) {
        if (ultimo == null || perfil.perene) return 0;
        Cultura anterior = ultimo.getCultura();
        String familiaAnterior = normalizar(anterior.getFamiliaBotanica());
        String familiaAtual = normalizar(cultura.getFamiliaBotanica());
        if (anterior.getId().equals(cultura.getId())) {
            cuidados.add("Repetir " + cultura.getNome() + " no mesmo talhão favorece doenças do solo: prefira outra cultura.");
            return -25;
        }
        if (familiaAtual.isBlank() || familiaAnterior.isBlank()) return 0;
        if (familiaAtual.equals(familiaAnterior)) {
            cuidados.add("É da mesma família de " + anterior.getNome() + ", plantada antes: as doenças do solo podem se repetir.");
            return -15;
        }
        if (familiaAtual.equals("poaceae")) {
            positivos.add("Depois de " + anterior.getNome() + ", uma gramínea como o milho é recomendada pela Embrapa para reduzir doenças do solo.");
            return 10;
        }
        positivos.add("É de família diferente de " + anterior.getNome() + ", plantada antes: boa rotação.");
        return 5;
    }

    /** Classes do Manual do Incaper: V baixa abaixo de 50%, pH muito ácido abaixo de 5,0 (Quadro 1, p. 15), alumínio
     *  alto acima de 1,0 cmolc/dm³ e matéria orgânica baixa abaixo de 1,5 dag/kg (mesmas faixas da tela de análise). */
    private List<String> preparoSolo(Contexto contexto) {
        List<String> passos = new ArrayList<>();
        AnaliseSolo analise = contexto.analise();
        if (analise == null) {
            passos.add("Faça uma análise de solo: com ela as sugestões ficam muito mais precisas.");
            return passos;
        }
        if (soloAcido(contexto)) {
            passos.add("Aplique calcário de 60 a 90 dias antes do plantio para corrigir a acidez.");
        }
        if (maiorQue(analise.getAluminio(), "1.0")) {
            passos.add("O alumínio está alto: o calcário ajuda a neutralizá-lo.");
        }
        if (menorQue(analise.getMateriaOrganica(), "1.5")) {
            passos.add("Pouca matéria orgânica: use esterco, composto ou deixe a palhada no solo.");
        }
        return passos;
    }

    private String situacaoSolo(Contexto contexto) {
        if (contexto.analise() == null) return "Sem análise de solo";
        return soloAcido(contexto) ? "Solo ácido: precisa de correção" : "Solo em boas condições";
    }

    private static boolean soloAcido(Contexto contexto) {
        return menorQue(contexto.saturacaoBases(), "50") || menorQue(contexto.analise().getPh(), "5.0");
    }

    private String nivel(int pontuacao) {
        if (pontuacao >= 75) return "Muito indicada";
        if (pontuacao >= 60) return "Indicada";
        if (pontuacao >= 40) return "Possível com cuidados";
        return "Não indicada agora";
    }

    private BigDecimal saturacaoBases(AnaliseSolo analise) {
        if (analise.getSaturacaoBases() != null) return analise.getSaturacaoBases();
        if (analise.getCalcio() == null || analise.getHAl() == null) return null;
        BigDecimal ctc = fertilidadeSoloService.calcularCtcTotal(analise);
        if (ctc.signum() == 0) return null;
        return fertilidadeSoloService.calcularSomaBases(analise).multiply(BigDecimal.valueOf(100)).divide(ctc, 1, RoundingMode.HALF_UP);
    }

    private static boolean menorQue(BigDecimal valor, String limite) {
        return valor != null && valor.compareTo(new BigDecimal(limite)) < 0;
    }

    private static boolean maiorQue(BigDecimal valor, String limite) {
        return valor != null && valor.compareTo(new BigDecimal(limite)) > 0;
    }

    static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
