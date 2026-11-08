package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.MedidaLaudoDTO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Transforma as linhas que a IA copiou do laudo (nome, unidade, número) nos campos da análise de solo.
 *
 * O campo é escolhido pelo NOME da linha, não pela posição: "Potássio" sempre vira potássio, "H + Al" nunca
 * é confundido com "H" (hidrogênio) e "P-rem" nunca com fósforo. Por isso funciona com laudos de laboratórios
 * diferentes, com as determinações em ordens diferentes, em linhas ou em colunas. Quem converte unidades
 * também é este código (a IA errava o fator em parte das leituras quando ela mesma convertia).
 *
 * Unidades do sistema: K e Na em mg/dm³; Ca, Mg, Al, H+Al, SB e CTC em cmolc/dm³; matéria orgânica em dag/kg.
 */
final class MapeadorMedidasLaudo {

    /** Campos que o sistema reconhece no laudo. Os índices do laboratório servem para conferir a leitura. */
    enum Campo {
        PH, FOSFORO, P_REM, POTASSIO, SODIO, CALCIO, MAGNESIO, ALUMINIO, H_AL, MATERIA_ORGANICA, ENXOFRE,
        SOMA_BASES, CTC_EFETIVA, CTC_POTENCIAL, SAT_BASES, SAT_ALUMINIO, RELACAO_CA_MG, RELACAO_CA_K, RELACAO_MG_K,
        PCT_CTC_CALCIO, PCT_CTC_MAGNESIO, PCT_CTC_POTASSIO, PCT_CTC_ALUMINIO, ARGILA
    }

    record Resultado(Map<Campo, BigDecimal> valores, List<String> avisos) {
    }

    static final BigDecimal FATOR_K = new BigDecimal("391");
    static final BigDecimal FATOR_NA = new BigDecimal("230");
    private static final BigDecimal FATOR_CARBONO_PARA_MO = new BigDecimal("1.72");
    private static final BigDecimal DEZ = BigDecimal.TEN;

    private static final Pattern RELACAO_ENTRE_BASES = Pattern.compile("\\b(ca|mg|k)\\s*/\\s*(ca|mg|k)\\b");
    private static final Pattern BASE_NA_CTC = Pattern.compile("(?:%\\s*|\\bde\\s+)(ca|mg|na|al|k|h)");
    private static final Pattern H_MAIS_AL = Pattern.compile("h\\s*\\+\\s*al");
    private static final Pattern SOMA_DE_BASES = Pattern.compile("soma de bases|\\bs\\.?b\\.?(\\s|$)");
    private static final Pattern SIGLA_PH = Pattern.compile("\\bph\\b");
    private static final Pattern FOSFORO_REMANESCENTE = Pattern.compile("\\bp-?rem\\b|remanescente|equilibrio");
    private static final Pattern MATERIA_ORGANICA = Pattern.compile("materia organica|carbono organico|^m\\.?o\\b");
    private static final Pattern SAT_ABREVIADA = Pattern.compile("\\bsat\\b");
    private static final Pattern SIMBOLO_DE_BASE = Pattern.compile("\\b(ca|mg|na|al|k|h)\\b");
    private static final Pattern SIGLA_AL = Pattern.compile("\\bal\\b");

    private MapeadorMedidasLaudo() {
    }

    static Resultado mapear(List<MedidaLaudoDTO> medidas) {
        Map<Campo, BigDecimal> valores = new EnumMap<>(Campo.class);
        List<String> avisos = new ArrayList<>();
        BigDecimal phEmSal = null;

        for (MedidaLaudoDTO medida : medidas == null ? List.<MedidaLaudoDTO>of() : medidas) {
            if (medida == null || medida.valor() == null || medida.rotulo() == null) continue;
            Campo campo = classificar(medida.rotulo(), medida.unidade());
            if (campo == null) continue;

            String rotulo = normalizar(medida.rotulo());
            if (campo == Campo.PH && (rotulo.contains("cacl") || rotulo.contains("kcl") || rotulo.contains("smp") || rotulo.contains("sal"))) {
                if (phEmSal == null) phEmSal = medida.valor();
                continue;
            }
            if (valores.containsKey(campo)) continue;

            BigDecimal convertido = converter(campo, medida.valor(), medida.unidade(), rotulo, avisos);
            if (convertido != null) valores.put(campo, convertido);
        }

        if (!valores.containsKey(Campo.PH) && phEmSal != null) {
            avisos.add("O laudo traz só o pH em CaCl2 (" + formatar(phEmSal) + "), e o sistema usa o pH em água. Digite o pH em água, se ele estiver no laudo.");
        }
        return new Resultado(valores, avisos);
    }

    /** Descobre a que campo a linha pertence, só pelo nome (e pela unidade, quando o nome é só uma sigla). */
    static Campo classificar(String nomeDaLinha, String unidade) {
        String r = normalizar(nomeDaLinha);
        String u = normalizar(unidade);
        if (r.isEmpty()) return null;

        Matcher relacao = RELACAO_ENTRE_BASES.matcher(r);
        if (relacao.find()) {
            return switch (relacao.group(1) + "/" + relacao.group(2)) {
                case "ca/mg" -> Campo.RELACAO_CA_MG;
                case "ca/k" -> Campo.RELACAO_CA_K;
                case "mg/k" -> Campo.RELACAO_MG_K;
                default -> null;
            };
        }
        // Saturações e índices ("Saturação de bases", "Sat. Alumínio (m)", "Sat. Ca na CTC", "Índice Sat. Sódio ou PST"):
        // são porcentagens, nunca o teor do nutriente, mesmo quando o nome traz "sódio" ou "alumínio".
        if (r.contains("saturacao") || SAT_ABREVIADA.matcher(r).find() || r.contains("indice")) {
            if (r.contains("ctc") || r.contains("c.t.c")) return baseNaCtc(r);
            if (r.contains("aluminio") || SIGLA_AL.matcher(r).find()) return Campo.SAT_ALUMINIO;
            return r.contains("bases") ? Campo.SAT_BASES : null;
        }
        if (r.contains("argila")) return Campo.ARGILA;
        if (MATERIA_ORGANICA.matcher(r).find()) return Campo.MATERIA_ORGANICA;
        if (r.contains("%")) return classificarPorcentagem(r);

        if (r.contains("ctc") || r.contains("c.t.c") || r.contains("capacidade de troca")) {
            if (r.contains("efetiva")) return Campo.CTC_EFETIVA;
            boolean aPh7 = r.contains("ph 7") || r.contains("ph7") || r.contains("potencial") || r.contains("total");
            return aPh7 ? Campo.CTC_POTENCIAL : null;
        }
        if (SOMA_DE_BASES.matcher(r).find()) return Campo.SOMA_BASES;
        if (H_MAIS_AL.matcher(r).find() || r.contains("acidez potencial")) return Campo.H_AL;
        if (SIGLA_PH.matcher(r).find()) return Campo.PH;
        if (FOSFORO_REMANESCENTE.matcher(r).find()) return Campo.P_REM;
        // Palavra inteira: o extrator do enxofre ("monocálcio") não pode virar cálcio.
        if (palavra(r, "fosforo") || comecaCom(r, "p")) return Campo.FOSFORO;
        if (palavra(r, "potassio") || comecaCom(r, "k")) return Campo.POTASSIO;
        if (palavra(r, "sodio") || comecaCom(r, "na")) return Campo.SODIO;
        if (palavra(r, "calcio") || comecaCom(r, "ca")) return Campo.CALCIO;
        if (palavra(r, "magnesio") || comecaCom(r, "mg")) return Campo.MAGNESIO;
        if (palavra(r, "aluminio") || comecaCom(r, "al")) return Campo.ALUMINIO;
        if (palavra(r, "enxofre") || comecaCom(r, "s")) return Campo.ENXOFRE;
        if (u.contains("%") && comecaCom(r, "v")) return Campo.SAT_BASES;
        return null;
    }

    /** Linhas em porcentagem: "% da CTC ocupada por uma base" e as siglas V% e m%. */
    private static Campo classificarPorcentagem(String r) {
        if (r.contains("ctc") || r.contains("c.t.c") || r.contains("capacidade")) return baseNaCtc(r);
        if (comecaCom(r, "v")) return Campo.SAT_BASES;
        if (comecaCom(r, "m")) return Campo.SAT_ALUMINIO;
        return null;
    }

    /** "% de Ca na CTC", "%K CTC" ou "Sat. Mg na CTC (T)": qual base ocupa essa parte da CTC. */
    private static Campo baseNaCtc(String r) {
        Matcher base = BASE_NA_CTC.matcher(r);
        if (!base.find()) {
            base = SIMBOLO_DE_BASE.matcher(r);
            if (!base.find()) return null;
        }
        return switch (base.group(1)) {
            case "ca" -> Campo.PCT_CTC_CALCIO;
            case "mg" -> Campo.PCT_CTC_MAGNESIO;
            case "k" -> Campo.PCT_CTC_POTASSIO;
            case "al" -> Campo.PCT_CTC_ALUMINIO;
            default -> null;
        };
    }

    private static BigDecimal converter(Campo campo, BigDecimal valor, String unidade, String rotulo, List<String> avisos) {
        String u = normalizar(unidade);
        return switch (campo) {
            case POTASSIO -> paraMgDm3("Potássio", valor, u, unidade, FATOR_K, avisos);
            case SODIO -> paraMgDm3("Sódio", valor, u, unidade, FATOR_NA, avisos);
            case CALCIO -> paraCmolc("Cálcio", valor, u, unidade, avisos);
            case MAGNESIO -> paraCmolc("Magnésio", valor, u, unidade, avisos);
            case ALUMINIO -> paraCmolc("Alumínio", valor, u, unidade, avisos);
            case H_AL -> paraCmolc("Acidez potencial (H + Al)", valor, u, unidade, avisos);
            case SOMA_BASES -> paraCmolc("Soma de bases", valor, u, unidade, avisos);
            case CTC_EFETIVA -> paraCmolc("CTC efetiva", valor, u, unidade, avisos);
            case CTC_POTENCIAL -> paraCmolc("CTC a pH 7", valor, u, unidade, avisos);
            case MATERIA_ORGANICA -> materiaOrganica(valor, u, unidade, rotulo.contains("carbono"), avisos);
            case ARGILA -> u.startsWith("g/kg") ? valor.divide(DEZ, 2, RoundingMode.HALF_UP) : valor;
            default -> valor;
        };
    }

    /** K e Na: mg/dm³ fica igual; cmolc (ou meq/100 cm³) multiplica pelo fator; mmolc multiplica por fator/10. */
    private static BigDecimal paraMgDm3(String nome, BigDecimal valor, String u, String unidade, BigDecimal fatorCmolc, List<String> avisos) {
        if (u.isEmpty() || u.startsWith("mg") || u.contains("ppm")) return valor;
        if (ehMmolc(u)) return valor.multiply(fatorCmolc).divide(DEZ, 2, RoundingMode.HALF_UP);
        if (ehCmolc(u)) return valor.multiply(fatorCmolc).setScale(2, RoundingMode.HALF_UP);
        return desconhecida(nome, unidade, avisos);
    }

    /** Ca, Mg, Al, H+Al, SB e CTC: cmolc (ou meq/100 cm³) fica igual; mmolc divide por 10. */
    private static BigDecimal paraCmolc(String nome, BigDecimal valor, String u, String unidade, List<String> avisos) {
        if (u.isEmpty() || ehCmolc(u)) return valor;
        if (ehMmolc(u)) return valor.divide(DEZ, 2, RoundingMode.HALF_UP);
        return desconhecida(nome, unidade, avisos);
    }

    /** Matéria orgânica: dag/kg ou % fica igual; g/kg divide por 10; carbono orgânico multiplica por 1,72 (Guia, p. 30). */
    private static BigDecimal materiaOrganica(BigDecimal valor, String u, String unidade, boolean carbono, List<String> avisos) {
        BigDecimal emDagKg;
        if (u.isEmpty() || u.startsWith("dag") || u.startsWith("%")) {
            emDagKg = valor;
        } else if (u.startsWith("g/kg") || u.startsWith("g kg")) {
            emDagKg = valor.divide(DEZ, 3, RoundingMode.HALF_UP);
        } else {
            return desconhecida("Matéria orgânica", unidade, avisos);
        }
        return (carbono ? emDagKg.multiply(FATOR_CARBONO_PARA_MO) : emDagKg).setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * cmolc/dm³ e meq/100 cm³, aceitando como a unidade aparece escrita ou lida da foto: "cmol c", "cmolc dm-3",
     * e erros de leitura comuns como "comolc" ou "cmo1c" (visto em produção: a IA leu "comolc/dm3" e o valor ficava em branco).
     */
    static boolean ehCmolc(String u) {
        String c = u.replaceAll("[\\s._]", "");
        return c.matches("c[o0]?m[o0][l1].*") || c.startsWith("meq");
    }

    static boolean ehMmolc(String u) {
        String c = u.replaceAll("[\\s._]", "");
        return c.matches("mm[o0][l1].*");
    }

    private static BigDecimal desconhecida(String nome, String unidade, List<String> avisos) {
        avisos.add(nome + ": o laudo usa a unidade \"" + unidade + "\", que o sistema não reconhece. O valor ficou em branco; confira no laudo.");
        return null;
    }

    private static boolean palavra(String texto, String palavra) {
        return Pattern.compile("\\b" + Pattern.quote(palavra) + "\\b").matcher(texto).find();
    }

    private static boolean comecaCom(String texto, String sigla) {
        return Pattern.compile("^" + Pattern.quote(sigla) + "\\b").matcher(texto).find();
    }

    static String normalizar(String texto) {
        if (texto == null) return "";
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return semAcento.toLowerCase(Locale.ROOT).replaceAll("\\s+", " ").trim();
    }

    static String formatar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString().replace('.', ',');
    }
}
