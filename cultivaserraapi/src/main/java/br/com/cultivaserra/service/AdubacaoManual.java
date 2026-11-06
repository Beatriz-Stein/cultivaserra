package br.com.cultivaserra.service;

import br.com.cultivaserra.service.SugestaoPlantioService.Perfil;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Doses de adubação do capítulo 6 do Manual do Incaper (PREZOTTI, L. C. et al. Manual de recomendação de calagem e
 * adubação para o Estado do Espírito Santo: 5ª aproximação. Vitória: SEEA/Incaper/CEDAGRO, 2007).
 *
 * Nas tabelas do Manual, as classes de fósforo e potássio (baixo, médio, alto) são o "teor apresentado na análise
 * de solo", interpretado pelos Quadros 3 e 4 (p. 15 e 16) conforme o grupo da cultura. O café é a exceção: tem
 * classes próprias, que dependem do P-rem (fósforo) e do teor de K em mg/dm³ (p. 114).
 *
 * Os números estão exatamente como no Manual; a página de cada tabela fica no campo "fonte".
 */
final class AdubacaoManual {

    /** Recomendação pronta para a tela; null quando o Manual não traz tabela para a cultura. */
    record Recomendacao(List<String> plantio, List<String> cobertura, List<String> observacoes, String fonte) {
    }

    private static final int BAIXO = 0;
    private static final int MEDIO = 1;
    private static final int ALTO = 2;

    private AdubacaoManual() {
    }

    /**
     * @param classeP classe do fósforo ("Baixo", "Médio", "Alto" ou "Não informado")
     * @param classeK classe do potássio, idem
     * @param texturaPRem textura pelo P-rem (só o café usa), ou null
     * @param potassio teor de K em mg/dm³ (só o café usa), ou null
     */
    static Recomendacao recomendar(Perfil perfil, boolean irrigado, String classeP, String classeK,
                                   FertilidadeSoloService.Textura texturaPRem, BigDecimal fosforo, BigDecimal potassio) {
        return switch (perfil) {
            case CAFE -> cafe(texturaPRem, fosforo, potassio);
            case ALFACE -> tabelaNpk(classeP, classeK, "kg/ha", new int[] {40, 40, 40}, new int[] {300, 200, 100}, new int[] {100, 80, 50},
                    List.of("Aplicar 60 a 80 kg/ha de N, parcelado aos 15, 30 e 45 dias após a germinação (ou aos 10, 20 e 30 dias, se for por transplante de mudas)."),
                    List.of("Esterco: 5 a 8 L/m² de esterco bovino (ou 1/3 disso de esterco de ave), incorporado a 10–15 cm nos canteiros antes do plantio.",
                            "Se a cultura anterior recebeu muito adubo (batata, tomate), pode-se dispensar a adubação mineral de plantio."),
                    "Manual, p. 172–173 (alface, almeirão, chicória e agrião)");
            case BRASSICAS -> tabelaNpk(classeP, classeK, "kg/ha", new int[] {40, 40, 40}, new int[] {300, 200, 100}, new int[] {150, 100, 70},
                    List.of("Aplicar 20 a 40 kg/ha de N e 30 a 40 kg/ha de K₂O aos 15, 40 e 60 dias após o transplantio."),
                    List.of("Esterco: 1 a 2 L/cova de esterco bovino (ou 1/3 disso de esterco de ave), incorporado antes do plantio.",
                            "Enxofre baixo na análise: aplicar 40 a 60 kg/ha de S. Boro baixo: 3 a 4 kg/ha de B junto com a adubação de plantio.",
                            "Se a cultura anterior recebeu muito adubo (batata, tomate), pode-se dispensar a adubação mineral de plantio."),
                    "Manual, p. 184–185 (brócolis, couve-flor e repolho)");
            case TOMATE -> tabelaNpk(classeP, classeK, "kg/ha", new int[] {100, 100, 100}, new int[] {400, 300, 200}, new int[] {200, 150, 100},
                    List.of("Aplicar 100 a 200 kg/ha de N e 100 kg/ha de K₂O, parcelado aos 15, 45, 60, 75 e 90 dias após o transplantio, "
                            + "reduzindo aos poucos o N e aumentando o K₂O."),
                    List.of("Esterco: 20 t/ha de esterco bovino (ou 1/3 disso de esterco de ave), na cova, antes do transplantio.",
                            "Enxofre baixo: 30 kg/ha de S. Boro e zinco baixos: 3 kg/ha de B e 5 kg/ha de Zn junto com a adubação de plantio."),
                    "Manual, p. 211–212");
            case GENGIBRE -> tabelaNpk(classeP, classeK, "kg/ha", new int[] {20, 20, 20}, new int[] {400, 300, 200}, new int[] {40, 30, 20},
                    List.of("Aplicar 30 a 50 kg/ha de N e 80 a 100 kg/ha de K₂O em cada uma das três amontoas."),
                    List.of("Aplicar 70% do P₂O₅ no plantio e 30% na segunda amontoa (espaçamento de 1 m entre linhas).",
                            "Esterco: 20 a 30 t/ha de esterco bovino (ou 1/3 disso de cama de ave) antes do plantio, repetindo na 1ª e na 2ª amontoa."),
                    "Manual, p. 193");
            // Na célula Alto/Alto o Manual imprime "40 – 800 – 50"; pela linha (80 nas outras colunas) é erro de impressão de 80.
            case INHAME -> tabelaNpk(classeP, classeK, "kg/ha", new int[] {40, 40, 40}, new int[] {200, 100, 80}, new int[] {100, 80, 50},
                    List.of("Aplicar 15 kg/ha de N e 15 kg/ha de K₂O cerca de 40 a 45 dias após o plantio (no inhame, na amontoa)."),
                    List.of("Esterco, se houver: cerca de 0,5 L/cova ou 1 L/m de sulco de esterco bovino (ou 1/3 disso de esterco de ave), "
                            + "misturado aos adubos minerais na cova."),
                    "Manual, p. 194–195 (inhame/taro, cará e mandioquinha-salsa)");
            case AIPIM -> separado(classeP, classeK, "kg/ha", "N 0", new int[] {60, 40, 0}, new int[] {60, 40, 0},
                    List.of("Aplicar 60 kg/ha de N em cobertura: 30% aos 20 dias e 70% aos 60 dias após o plantio."),
                    List.of("A adubação pode ser dispensada após rotação com culturas que receberam doses altas de adubo."),
                    "Manual, p. 249 (mandioca)");
            case PIMENTA_DO_REINO -> pimenta(classeP, classeK);
            case FEIJAO -> irrigado
                    ? separado(classeP, classeK, "kg/ha", "N 10 a 15", new int[] {100, 70, 50}, new int[] {45, 30, 0},
                        List.of("40 a 50 kg/ha de N, parcelado aos 15 e 30 dias após o plantio, com a irrigação.",
                                "Potássio baixo em solo arenoso: mais 30 kg/ha de K₂O em cobertura, junto com o N."),
                        observacoesFeijao(), "Manual, p. 245–246 (feijão, acima de 2.000 kg/ha, típico de lavoura irrigada)")
                    : separado(classeP, classeK, "kg/ha", "N 0", new int[] {60, 40, 0}, new int[] {30, 20, 0},
                        List.of("30 kg/ha de N em aplicação única, 25 dias após o plantio, com chuva."),
                        observacoesFeijao(), "Manual, p. 245–246 (feijão, 1.000 a 2.000 kg/ha)");
            case MILHO -> irrigado
                    ? separado(classeP, classeK, "kg/ha", "N 10 a 15", new int[] {105, 80, 50}, new int[] {70, 50, 30},
                        List.of("100 a 120 kg/ha de N em até quatro parcelas (30% aos 15 dias, 30% aos 30, 20% aos 45 e 20% aos 60 dias após a germinação).",
                                "K₂O em cobertura: " + porClasse(classeK, new int[] {40, 20, 0}, "kg/ha") + ", aos 30 e 50 dias, junto com o N."),
                        observacoesMilho("Com fósforo baixo, o Manual indica de 100 a 110 kg/ha de P₂O₅ no plantio (mostramos 105)."),
                        "Manual, p. 250–251 (milho, acima de 5.500 kg/ha, típico de lavoura irrigada)")
                    : separado(classeP, classeK, "kg/ha", "N 10", new int[] {70, 40, 0}, new int[] {40, 20, 0},
                        List.of("60 kg/ha de N em parcela única, 30 dias após a germinação, ao lado da linha, com chuva.",
                                "K₂O em cobertura: " + porClasse(classeK, new int[] {20, 0, 0}, "kg/ha") + ", junto com o N."),
                        observacoesMilho(null), "Manual, p. 250–251 (milho, 3.500 a 5.500 kg/ha)");
            case BANANA -> irrigado ? bananaIrrigada(classeP, classeK) : bananaSequeiro(classeP, classeK);
            // Cana: a tabela do Manual (p. 242) tem três números por célula sob o título "P₂O₅-K₂O", sem dizer o que é o
            // primeiro; não usamos até conferir. Adubação verde e outras culturas não têm tabela no Manual.
            case CANA, COBERTURA, OUTRA -> null;
        };
    }

    private static List<String> observacoesFeijao() {
        return List.of("Enxofre baixo: 40 kg/ha de S no plantio.",
                "Micronutrientes baixos: 4 a 5 kg de Zn, 1 kg de Cu, 1 kg de B, 1 kg de Mn, 0,15 kg de Mo e 0,1 kg de Co por hectare, no plantio.");
    }

    private static List<String> observacoesMilho(String extra) {
        List<String> obs = new ArrayList<>();
        obs.add("Adubo de plantio no sulco, 5 cm abaixo e ao lado das sementes.");
        obs.add("Enxofre baixo: 50 kg/ha de S no plantio. Micronutrientes baixos: 5 kg de Zn, 1 kg de Cu, 1,5 kg de B, 1 kg de Mn e 0,15 kg de Mo por hectare, no sulco.");
        if (extra != null) obs.add(extra);
        return obs;
    }

    /** Tabelas P x K do Manual em que o N é fixo e o P₂O₅ depende só do P e o K₂O só do K. */
    private static Recomendacao tabelaNpk(String classeP, String classeK, String unidade, int[] n, int[] p, int[] k,
                                          List<String> cobertura, List<String> observacoes, String fonte) {
        return separado(classeP, classeK, unidade, "N " + n[0], p, k, cobertura, observacoes, fonte);
    }

    private static Recomendacao separado(String classeP, String classeK, String unidade, String nitrogenio, int[] p, int[] k,
                                         List<String> cobertura, List<String> observacoes, String fonte) {
        List<String> plantio = new ArrayList<>();
        plantio.add(nitrogenio + " " + unidade);
        plantio.add("P₂O₅: " + porClasse(classeP, p, unidade) + rotulo(classeP, "fósforo"));
        plantio.add("K₂O: " + porClasse(classeK, k, unidade) + rotulo(classeK, "potássio"));
        return new Recomendacao(plantio, cobertura, observacoes, fonte);
    }

    private static Recomendacao pimenta(String classeP, String classeK) {
        List<String> plantio = List.of(
                "P₂O₅: " + porClasse(classeP, new int[] {70, 60, 50}, "g/cova") + rotulo(classeP, "fósforo"),
                "K₂O: " + porClasse(classeK, new int[] {30, 15, 0}, "g/cova") + rotulo(classeK, "potássio"));
        List<String> cobertura = List.of(
                "1º ano: 50 g/planta de N; P₂O₅ " + porClasse(classeP, new int[] {30, 15, 0}, "g/planta")
                        + "; K₂O " + porClasse(classeK, new int[] {100, 80, 50}, "g/planta") + ". N e K a cada 30 dias, desde o 1º mês.",
                "2º ano: 100 g/planta de N; P₂O₅ " + porClasse(classeP, new int[] {60, 40, 20}, "g/planta")
                        + "; K₂O " + porClasse(classeK, new int[] {150, 100, 80}, "g/planta") + ".");
        List<String> obs = List.of(
                "Misture o esterco e os adubos na terra da cova no plantio. Calcário na cova: misture com pelo menos 45 dias de antecedência.",
                "A adubação de produção (a partir do 3º ano) é feita pela análise foliar (Manual, p. 228).");
        return new Recomendacao(plantio, cobertura, obs, "Manual, p. 226–228 (pimenta-do-reino)");
    }

    private static Recomendacao bananaIrrigada(String classeP, String classeK) {
        List<String> plantio = List.of(
                "P₂O₅: " + porClasse(classeP, new int[] {60, 30, 15}, "g/m de sulco") + rotulo(classeP, "fósforo"),
                "K₂O: " + porClasse(classeK, new int[] {30, 15, 0}, "g/m de sulco") + rotulo(classeK, "potássio"));
        List<String> cobertura = List.of(
                "Por muda: 6 a 8 g de N e 15 a 20 g de K₂O 30 dias após o plantio; depois 30 g de N e 30 g de K₂O a cada 60 dias. "
                        + "Acrescentar 50 g de P₂O₅ no terceiro parcelamento.");
        List<String> obs = List.of("Micronutrientes baixos: 3 g de Zn, 1 g de Cu, 1 g de B e 1,5 g de Mn por muda, 30 dias após o plantio.");
        return new Recomendacao(plantio, cobertura, obs, "Manual, p. 133–134 (banana irrigada)");
    }

    /** Banana sem irrigação (p. 135): o N da cova depende da classe de K (120, 80, 40 g). */
    private static Recomendacao bananaSequeiro(String classeP, String classeK) {
        List<String> plantio = List.of(
                "N: " + porClasse(classeK, new int[] {120, 80, 40}, "g/cova") + " (no Manual, varia com o potássio)",
                "P₂O₅: " + porClasse(classeP, new int[] {80, 40, 20}, "g/cova") + rotulo(classeP, "fósforo"),
                "K₂O: " + porClasse(classeK, new int[] {180, 120, 60}, "g/cova") + rotulo(classeK, "potássio"));
        List<String> cobertura = List.of(
                "N: 1/4 da dose aos 30, 120, 270 e 330 dias após o plantio. K: 1/3 da dose junto com a 2ª, a 3ª e a 4ª parcela de N. "
                        + "P: dose única, junto com a 1ª parcela de N.");
        List<String> obs = List.of("Micronutrientes baixos: 3 g de Zn, 1 g de Cu, 1 g de B e 1,5 g de Mn por cova, 30 dias após o plantio.");
        return new Recomendacao(plantio, cobertura, obs, "Manual, p. 135–136 (banana sem irrigação)");
    }

    /** Café (p. 114): fósforo na cova/sulco com classes próprias pelo P-rem; formação com K pelo teor em mg/dm³. */
    private static Recomendacao cafe(FertilidadeSoloService.Textura textura, BigDecimal fosforo, BigDecimal potassio) {
        List<String> plantio = new ArrayList<>();
        if (fosforo == null) {
            plantio.add("O laudo não traz o fósforo: não dá para indicar o P₂O₅ da cova.");
        } else {
            FertilidadeSoloService.Textura t = textura == null ? FertilidadeSoloService.Textura.MEDIA : textura;
            // P-rem < 20: baixo < 10, médio 10–20; 20 a 40: < 20 e 20–50; > 40: < 30 e 30–60 (mg/dm³).
            BigDecimal[] limites = switch (t) {
                case ARGILOSA -> new BigDecimal[] {new BigDecimal("10"), new BigDecimal("20")};
                case MEDIA -> new BigDecimal[] {new BigDecimal("20"), new BigDecimal("50")};
                case ARENOSA -> new BigDecimal[] {new BigDecimal("30"), new BigDecimal("60")};
            };
            int classe = fosforo.compareTo(limites[0]) < 0 ? BAIXO : fosforo.compareTo(limites[1]) <= 0 ? MEDIO : ALTO;
            String nome = classe == BAIXO ? "baixo" : classe == MEDIO ? "médio" : "alto";
            plantio.add("P₂O₅ na cova de 40 x 40 x 40 cm: " + new int[] {40, 30, 20}[classe] + " g/cova; em sulco: "
                    + new int[] {60, 50, 30}[classe] + " g/m (fósforo " + nome + " para o café, solo de textura " + t.descricao + ").");
        }
        List<String> cobertura = new ArrayList<>();
        cobertura.add("Após o pegamento das mudas: 5 g de N e 10 g de K₂O por planta, três vezes, a cada mês "
                + "(5 g de K₂O se o solo tiver mais de 80 mg/dm³ de K).");
        if (potassio == null) {
            cobertura.add("Formação (1º e 2º ano): o laudo não traz o potássio, que define a dose de K₂O.");
        } else {
            int coluna = potassio.compareTo(new BigDecimal("60")) < 0 ? 0
                    : potassio.compareTo(new BigDecimal("120")) <= 0 ? 1
                    : potassio.compareTo(new BigDecimal("200")) <= 0 ? 2 : 3;
            cobertura.add("Formação, 1º ano: 10 g de N e " + new int[] {20, 10, 5, 0}[coluna] + " g de K₂O por planta, em cada uma de três aplicações no período chuvoso.");
            cobertura.add("Formação, 2º ano: 20 g de N e " + new int[] {30, 20, 10, 0}[coluna] + " g de K₂O por planta, em cada uma de três aplicações no período chuvoso.");
        }
        List<String> obs = List.of(
                "Esterco, se houver: 10 L de esterco de curral ou 3 L de esterco de galinha por cova (com o de galinha, reduza o fósforo em 20%).",
                "Zinco abaixo de 6 mg/dm³ e boro abaixo de 0,6 mg/dm³: 2,5 g de Zn e 1 g de B por cova de 64 dm³.");
        return new Recomendacao(plantio, cobertura, obs, "Manual, p. 113–116 (cafeeiro)");
    }

    // ---------------------------------------------------------------------------------------------------------
    // Adubação de produção: depende da produtividade esperada (café em sc/ha, banana em t/ha).
    // ---------------------------------------------------------------------------------------------------------

    /** Café arábica, p. 115. Linhas: 20–30, 31–50, 51–70, 71–100, 101–130, > 130 sc/ha. */
    private static final int[] ARABICA_LIMITES = {30, 50, 70, 100, 130};
    private static final String[] ARABICA_FAIXAS = {"20 a 30", "31 a 50", "51 a 70", "71 a 100", "101 a 130", "acima de 130"};
    private static final int[] ARABICA_N = {260, 320, 380, 450, 520, 600};
    /** K₂O por teor de K no solo: < 60, 60–120, 120–200, > 200 mg/dm³. */
    private static final int[][] ARABICA_K = {{230, 160, 90, 0}, {290, 220, 150, 0}, {350, 280, 210, 80},
            {410, 340, 270, 140}, {480, 400, 330, 200}, {550, 460, 390, 260}};
    /** P₂O₅ por classe de P do café: muito baixo, baixo, médio, alto. */
    private static final int[][] ARABICA_P = {{70, 50, 0, 0}, {90, 70, 0, 0}, {110, 90, 30, 0},
            {130, 110, 50, 0}, {150, 130, 70, 30}, {180, 150, 90, 50}};

    /** Café conilon, p. 116: mesma estrutura, com as linhas 131–170 e > 170 sc/ha. */
    private static final int[] CONILON_LIMITES = {30, 50, 70, 100, 130, 170};
    private static final String[] CONILON_FAIXAS = {"20 a 30", "31 a 50", "51 a 70", "71 a 100", "101 a 130", "131 a 170", "acima de 170"};
    private static final int[] CONILON_N = {260, 320, 380, 440, 500, 560, 620};
    private static final int[][] CONILON_K = {{230, 160, 90, 0}, {290, 220, 150, 0}, {350, 280, 210, 80},
            {410, 340, 270, 140}, {470, 400, 330, 200}, {530, 460, 390, 260}, {600, 520, 450, 320}};
    private static final int[][] CONILON_P = {{45, 35, 0, 0}, {60, 45, 0, 0}, {75, 60, 20, 0},
            {90, 75, 35, 0}, {105, 90, 50, 20}, {120, 105, 65, 40}, {140, 120, 80, 60}};

    /** Banana irrigada, p. 134. Colunas: < 20, 20–30, 31–40, 41–50, 51–60, > 60 t/ha. [classe baixo/médio/alto][coluna]. */
    private static final String[] BANANA_IRRIGADA_FAIXAS = {"abaixo de 20", "20 a 30", "31 a 40", "41 a 50", "51 a 60", "acima de 60"};
    private static final int[] BANANA_IRRIGADA_N = {120, 190, 270, 350, 430, 500};
    private static final int[][] BANANA_IRRIGADA_P = {{80, 100, 140, 180, 220, 260}, {60, 80, 110, 140, 170, 200}, {40, 50, 70, 90, 110, 130}};
    private static final int[][] BANANA_IRRIGADA_K = {{300, 400, 450, 550, 650, 700}, {200, 300, 380, 470, 550, 630}, {150, 200, 280, 350, 450, 530}};

    /** Banana sem irrigação, p. 136. Colunas: < 10, 10–15, 16–20, 21–30, > 30 t/ha. */
    private static final String[] BANANA_SEQUEIRO_FAIXAS = {"abaixo de 10", "10 a 15", "16 a 20", "21 a 30", "acima de 30"};
    private static final int[] BANANA_SEQUEIRO_N = {80, 100, 150, 200, 270};
    private static final int[][] BANANA_SEQUEIRO_P = {{50, 60, 80, 90, 100}, {30, 40, 60, 70, 80}, {15, 20, 30, 50, 60}};
    private static final int[][] BANANA_SEQUEIRO_K = {{100, 150, 250, 400, 450}, {80, 100, 200, 300, 370}, {60, 80, 120, 250, 280}};

    /**
     * Linhas da adubação de produção (lavoura formada). Só café e banana têm tabela por produtividade esperada;
     * para as outras culturas, lista vazia. Sem a produtividade, uma linha pedindo que o produtor a informe.
     */
    static List<String> producao(Perfil perfil, String nomeCultura, boolean irrigado, BigDecimal produtividade,
                                 String classeP, String classeK, FertilidadeSoloService.Textura textura,
                                 BigDecimal fosforo, BigDecimal potassio) {
        if (perfil == Perfil.CAFE) return producaoCafe(nomeCultura, produtividade, textura, fosforo, potassio);
        if (perfil == Perfil.BANANA) return producaoBanana(irrigado, produtividade, classeP, classeK);
        return List.of();
    }

    private static List<String> producaoCafe(String nomeCultura, BigDecimal produtividade, FertilidadeSoloService.Textura textura,
                                             BigDecimal fosforo, BigDecimal potassio) {
        boolean conilon = nomeCultura != null && nomeCultura.toLowerCase(java.util.Locale.ROOT).contains("conilon");
        String pagina = conilon ? "Manual, p. 116 (café conilon)" : "Manual, p. 115 (café arábica)";
        if (produtividade == null) {
            return List.of("Para ver a adubação da lavoura em produção, informe no plantio quantas sacas por hectare você espera colher.");
        }
        int[] limites = conilon ? CONILON_LIMITES : ARABICA_LIMITES;
        int linha = posicao(produtividade, limites);
        List<String> linhas = new ArrayList<>();
        linhas.add("Para " + numero(produtividade) + " sacas/ha (faixa de " + (conilon ? CONILON_FAIXAS : ARABICA_FAIXAS)[linha]
                + " sc/ha), por ano:");
        linhas.add("N: " + (conilon ? CONILON_N : ARABICA_N)[linha] + " kg/ha");
        if (fosforo == null) {
            linhas.add("P₂O₅: o laudo não traz o fósforo.");
        } else {
            int classe = classeFosforoProducaoCafe(textura == null ? FertilidadeSoloService.Textura.MEDIA : textura, fosforo);
            linhas.add("P₂O₅: " + (conilon ? CONILON_P : ARABICA_P)[linha][classe] + " kg/ha (fósforo "
                    + new String[] {"muito baixo", "baixo", "médio", "alto"}[classe] + " para o café)");
        }
        if (potassio == null) {
            linhas.add("K₂O: o laudo não traz o potássio.");
        } else {
            linhas.add("K₂O: " + (conilon ? CONILON_K : ARABICA_K)[linha][colunaPotassioCafe(potassio)] + " kg/ha");
        }
        linhas.add("Divida em pelo menos três parcelas: florada (agosto–setembro), chumbinho (novembro–dezembro) e granação (fevereiro–março).");
        if (produtividade.compareTo(new BigDecimal("20")) < 0) {
            linhas.add("O Manual começa em 20 sc/ha: abaixo disso, usamos a linha de 20 a 30 sc/ha.");
        }
        linhas.add("Vale para a lavoura em produção, depois dos dois anos de formação. Fonte: " + pagina + ".");
        return linhas;
    }

    private static List<String> producaoBanana(boolean irrigado, BigDecimal produtividade, String classeP, String classeK) {
        String pagina = irrigado ? "Manual, p. 134 (banana irrigada)" : "Manual, p. 136 (banana sem irrigação)";
        if (produtividade == null) {
            return List.of("Para ver a adubação do bananal em produção, informe no plantio quantas toneladas por hectare você espera colher por ano.");
        }
        int coluna = irrigado
                ? (produtividade.compareTo(new BigDecimal("20")) < 0 ? 0 : 1 + posicao(produtividade, new int[] {30, 40, 50, 60}))
                : (produtividade.compareTo(new BigDecimal("10")) < 0 ? 0 : 1 + posicao(produtividade, new int[] {15, 20, 30}));
        int[][] p = irrigado ? BANANA_IRRIGADA_P : BANANA_SEQUEIRO_P;
        int[][] k = irrigado ? BANANA_IRRIGADA_K : BANANA_SEQUEIRO_K;
        List<String> linhas = new ArrayList<>();
        linhas.add("Para " + numero(produtividade) + " t/ha (faixa " + (irrigado ? BANANA_IRRIGADA_FAIXAS : BANANA_SEQUEIRO_FAIXAS)[coluna]
                + " t/ha), por ano:");
        linhas.add("N: " + (irrigado ? BANANA_IRRIGADA_N : BANANA_SEQUEIRO_N)[coluna] + " kg/ha");
        linhas.add("P₂O₅: " + porClasse(classeP, new int[] {p[0][coluna], p[1][coluna], p[2][coluna]}, "kg/ha") + rotulo(classeP, "fósforo"));
        linhas.add("K₂O: " + porClasse(classeK, new int[] {k[0][coluna], k[1][coluna], k[2][coluna]}, "kg/ha") + rotulo(classeK, "potássio"));
        linhas.add(irrigado
                ? "Aplique o N e o K₂O a cada 15 dias (no máximo a cada 30); o P₂O₅ pode ir de uma vez."
                : "Aplique o N e o K₂O em 3 ou 4 parcelas iguais, de setembro a março; o P₂O₅ junto com a primeira parcela.");
        linhas.add("Adube no sentido dos seguidores (filho/neto), em meia-lua nos terrenos inclinados ou em círculo nos planos.");
        linhas.add("O Manual tem também uma coluna para teor \"muito alto\", mas os Quadros 3 e 4 não dizem onde ela começa: "
                + "por isso usamos a de teor alto. Fonte: " + pagina + ".");
        return linhas;
    }

    /** Café, adubação de produção: P muito baixo, baixo, médio ou alto conforme o P-rem (p. 115–116). */
    private static int classeFosforoProducaoCafe(FertilidadeSoloService.Textura textura, BigDecimal fosforo) {
        // P-rem < 20: < 3, 3–6, 7–10, > 10; 20 a 40: < 5, 5–10, 11–20, > 20; > 40: < 10, 10–20, 21–30, > 30 (mg/dm³).
        int[] limites = switch (textura) {
            case ARGILOSA -> new int[] {3, 6, 10};
            case MEDIA -> new int[] {5, 10, 20};
            case ARENOSA -> new int[] {10, 20, 30};
        };
        if (fosforo.compareTo(BigDecimal.valueOf(limites[0])) < 0) return 0;
        if (fosforo.compareTo(BigDecimal.valueOf(limites[1])) <= 0) return 1;
        if (fosforo.compareTo(BigDecimal.valueOf(limites[2])) <= 0) return 2;
        return 3;
    }

    /** Colunas de K do café (p. 114–116): < 60, 60–120, 120–200, > 200 mg/dm³. */
    private static int colunaPotassioCafe(BigDecimal potassio) {
        return potassio.compareTo(new BigDecimal("60")) < 0 ? 0
                : potassio.compareTo(new BigDecimal("120")) <= 0 ? 1
                : potassio.compareTo(new BigDecimal("200")) <= 0 ? 2 : 3;
    }

    /** Primeira posição cujo limite (inclusive) não é ultrapassado; depois do último, o tamanho do vetor. */
    private static int posicao(BigDecimal valor, int[] limites) {
        for (int i = 0; i < limites.length; i++) {
            if (valor.compareTo(BigDecimal.valueOf(limites[i])) <= 0) return i;
        }
        return limites.length;
    }

    private static String numero(BigDecimal valor) {
        return valor.stripTrailingZeros().toPlainString().replace('.', ',');
    }

    private static String porClasse(String classe, int[] valores, String unidade) {
        int i = indice(classe);
        return i < 0 ? "depende da análise (baixo " + valores[0] + ", médio " + valores[1] + ", alto " + valores[2] + " " + unidade + ")"
                : valores[i] + " " + unidade;
    }

    private static String rotulo(String classe, String nutriente) {
        return indice(classe) < 0 ? " — o laudo não traz o " + nutriente : " (" + nutriente + " " + classe.toLowerCase() + ")";
    }

    private static int indice(String classe) {
        return switch (classe) {
            case "Baixo" -> BAIXO;
            case "Médio" -> MEDIO;
            case "Alto" -> ALTO;
            default -> -1;
        };
    }
}
