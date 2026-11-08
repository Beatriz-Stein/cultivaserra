package br.com.cultivaserra.service;

import static br.com.cultivaserra.service.MapeadorMedidasLaudo.Campo.*;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.cultivaserra.dto.MedidaLaudoDTO;
import br.com.cultivaserra.service.MapeadorMedidasLaudo.Campo;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class MapeadorMedidasLaudoTest {

    private static MedidaLaudoDTO m(String rotulo, String unidade, String valor) {
        return new MedidaLaudoDTO(rotulo, unidade, new BigDecimal(valor));
    }

    /** As linhas de um laudo real de Santa Leopoldina (determinações em linhas, uma amostra em coluna), na ordem do papel. */
    private static List<MedidaLaudoDTO> laudoComDeterminacoesEmLinhas() {
        return List.of(
                m("pH em água - Relação 1:2,5", "H2O", "5.58"),
                m("pH em (CaCl2)", null, "4.65"),
                m("P - Fósforo - Extrator Mehlich-1", "mg/dm³", "1.74"),
                m("K - Potássio - Extrator Mehlich-1", "mg/dm³", "21.95"),
                m("Ca - Cálcio - Extrator KCL - mol/L", "cmolc/dm³", "0.93"),
                m("Mg - Magnésio - Extrator KCL - mol/L", "cmolc/dm³", "0.27"),
                m("Al - Alumínio - Extrator KCL - mol/L", "cmolc/dm³", "0.12"),
                m("H Hidrogênio", "cmolc/dm³", "3.18"),
                m("H + Al H + Al - SMP", "cmolc/dm³", "3.30"),
                m("S.B SB - Soma de bases trocáveis", "cmolc/dm³", "1.26"),
                m("t - Capacidade de troca catiônica efetiva", "cmolc/dm³", "1.38"),
                m("T - Capacidade de troca catiônica a pH 7 (C.T.C.)", "cmolc/dm³", "4.56"),
                m("V - Índice de saturação em bases", "%", "27.63"),
                m("m - Índice de saturação em alumínio", "%", "8.70"),
                m("%K CTC % de K C.T.C", null, "1.23"),
                m("%Ca CTC % de Ca C.T.C.", null, "20.39"),
                m("%Mg CTC % de Mg C.T.C.", null, "5.92"),
                m("%Al CTC % de Al C.T.C.", null, "2.63"),
                m("%H CTC % de H C.T.C.", null, "69.74"),
                m("Ca/Mg", null, "3.44"),
                m("Ca/K", null, "16.57"),
                m("Mg/K", null, "4.81"),
                m("MO - Matéria Orgânica (Colorimetria)", "dag/Kg", "1.98"),
                m("P-rem - Fósforo remanescente ou de equilíbrio", "mg/L", "26.46"),
                m("S - Enxofre - Extrator monocálcico em ác. acético", "mg/dm³", "31.86"),
                m("B - Boro - Extrator água quente", "mg/dm³", "0.28"),
                m("Fe - Ferro - Extrator Mehlich-1", "mg/dm³", "45.75"),
                m("Cu - Cobre - Extrator Mehlich-1", "mg/dm³", "0.69"),
                m("Mn - Manganês - Extrator Mehlich-1", "mg/dm³", "7.32"),
                m("Zn - Zinco - Extrator Mehlich-1", "mg/dm³", "1.37"));
    }

    @Test
    void cadaLinhaDoLaudoVaiParaOSeuProprioCampo() {
        var resultado = MapeadorMedidasLaudo.mapear(laudoComDeterminacoesEmLinhas());
        var v = resultado.valores();

        assertThat(v.get(PH)).isEqualByComparingTo("5.58");         // água, não CaCl2
        assertThat(v.get(FOSFORO)).isEqualByComparingTo("1.74");    // P, não P-rem nem K
        assertThat(v.get(POTASSIO)).isEqualByComparingTo("21.95");
        assertThat(v.get(CALCIO)).isEqualByComparingTo("0.93");     // Ca, não Mg
        assertThat(v.get(MAGNESIO)).isEqualByComparingTo("0.27");
        assertThat(v.get(ALUMINIO)).isEqualByComparingTo("0.12");
        assertThat(v.get(H_AL)).isEqualByComparingTo("3.30");       // H + Al, não H (hidrogênio)
        assertThat(v.get(MATERIA_ORGANICA)).isEqualByComparingTo("1.98");
        assertThat(v.get(ENXOFRE)).isEqualByComparingTo("31.86");   // S, não Boro
        assertThat(v.get(P_REM)).isEqualByComparingTo("26.46");
        assertThat(v.get(SOMA_BASES)).isEqualByComparingTo("1.26");
        assertThat(v.get(CTC_EFETIVA)).isEqualByComparingTo("1.38");
        assertThat(v.get(CTC_POTENCIAL)).isEqualByComparingTo("4.56");
        assertThat(v.get(SAT_BASES)).isEqualByComparingTo("27.63");
        assertThat(v.get(SAT_ALUMINIO)).isEqualByComparingTo("8.70");
        assertThat(v.get(RELACAO_CA_MG)).isEqualByComparingTo("3.44");
        assertThat(v.get(PCT_CTC_CALCIO)).isEqualByComparingTo("20.39");
        assertThat(v.get(PCT_CTC_MAGNESIO)).isEqualByComparingTo("5.92");
        assertThat(v.get(PCT_CTC_POTASSIO)).isEqualByComparingTo("1.23");
        assertThat(v.get(PCT_CTC_ALUMINIO)).isEqualByComparingTo("2.63");
        assertThat(resultado.avisos()).isEmpty();
    }

    @Test
    void laudoDeOutroLaboratorioComOutrosNomesEOutraOrdem() {
        // Laudo Fullin (Linhares): saturações abreviadas como "Sat." e índice de sódio em %, que não é o teor de sódio.
        var resultado = MapeadorMedidasLaudo.mapear(List.of(
                m("Fósforo Mehlich-1", "mg/dm3", "42"),
                m("Potássio", "mg/dm3", "77"),
                m("Enxofre", "mg/dm3", "12"),
                m("Cálcio", "cmol c/dm3", "2.48"),
                m("Magnésio", "cmol c/dm3", "0.48"),
                m("Alumínio (Acidez Trocável)", "cmol c/dm3", "0.3"),
                m("H+Al (Acidez Potencial)", "cmol c/dm3", "3.1"),
                m("Hidrogênio Extraível (H+)", "cmol c/cm3", "2.8"),
                m("pH em H2O (Acidez Ativa)", null, "5.40"),
                m("pH SMP", null, "6.30"),
                m("Matéria Orgânica", "dag/dm3", "2.53"),
                m("Relação Ca/Mg", null, "5.17"),
                m("Relação Ca/K", null, "12.56"),
                m("Relação Mg/K", null, "2.43"),
                m("Sat. Ca na CTC (T)", "%", "39.68"),
                m("Sat. Mg na CTC (T)", "%", "7.68"),
                m("Sat. H+ na CTC (T)", "%", "44.80"),
                m("Sat. K na CTC (T)", "%", "3.16"),
                m("Índice Sat. Sódio (INa) ou PST", "%", "0.28"),
                m("Soma de Bases (SB)", "cmolc/dm3", "3.17"),
                m("CTC efetiva (t)", "cmolc/dm3", "3.47"),
                m("CTC a pH 7,0 (T)", "cmolc/dm3", "6.25"),
                m("Sat. Alumínio (m)", "%", "8.65"),
                m("Saturação de bases (V)", "%", "50.72")));
        var v = resultado.valores();

        assertThat(v.get(PH)).isEqualByComparingTo("5.40");             // água, não SMP
        assertThat(v.get(FOSFORO)).isEqualByComparingTo("42");
        assertThat(v.get(POTASSIO)).isEqualByComparingTo("77");
        assertThat(v.get(CALCIO)).isEqualByComparingTo("2.48");
        assertThat(v.get(MAGNESIO)).isEqualByComparingTo("0.48");
        assertThat(v.get(ALUMINIO)).isEqualByComparingTo("0.3");
        assertThat(v.get(H_AL)).isEqualByComparingTo("3.1");            // não o H+ extraível
        assertThat(v.get(MATERIA_ORGANICA)).isEqualByComparingTo("2.53");
        assertThat(v.get(ENXOFRE)).isEqualByComparingTo("12");
        assertThat(v).doesNotContainKey(SODIO);                          // PST é %, não o teor de sódio
        assertThat(v.get(SAT_ALUMINIO)).isEqualByComparingTo("8.65");
        assertThat(v.get(SAT_BASES)).isEqualByComparingTo("50.72");
        assertThat(v.get(PCT_CTC_CALCIO)).isEqualByComparingTo("39.68");
        assertThat(v.get(PCT_CTC_POTASSIO)).isEqualByComparingTo("3.16");
        assertThat(v.get(CTC_POTENCIAL)).isEqualByComparingTo("6.25");
        assertThat(resultado.avisos()).isEmpty();

        var avisosDaConferencia = new java.util.ArrayList<String>();
        CoerenciaLaudo.conferir(v, avisosDaConferencia);
        assertThat(avisosDaConferencia).isEmpty();
    }

    @Test
    void unidadeComErroDeLeituraDaFotoAindaEReconhecida() {
        // Visto em produção: a IA leu "comolc/dm3" numa foto, e cálcio, magnésio, alumínio e H+Al ficavam em branco.
        var resultado = MapeadorMedidasLaudo.mapear(List.of(
                m("Cálcio", "comolc/dm3", "2.1"),
                m("Magnésio", "cmol c/dm³", "0.7"),
                m("Alumínio", "cmo1c/dm3", "0.3"),
                m("H + Al", "mmolc/dm3", "42"),
                m("Potássio", "comolc/dm3", "0.25")));
        var v = resultado.valores();

        assertThat(v.get(CALCIO)).isEqualByComparingTo("2.1");
        assertThat(v.get(MAGNESIO)).isEqualByComparingTo("0.7");
        assertThat(v.get(ALUMINIO)).isEqualByComparingTo("0.3");
        assertThat(v.get(H_AL)).isEqualByComparingTo("4.2");       // mmolc ÷ 10
        assertThat(v.get(POTASSIO)).isEqualByComparingTo("97.75"); // cmolc × 391
        assertThat(resultado.avisos()).isEmpty();
    }

    @Test
    void aOrdemDasLinhasNaoImporta() {
        var embaralhado = new java.util.ArrayList<>(laudoComDeterminacoesEmLinhas());
        java.util.Collections.reverse(embaralhado);

        var v = MapeadorMedidasLaudo.mapear(embaralhado).valores();

        assertThat(v.get(FOSFORO)).isEqualByComparingTo("1.74");
        assertThat(v.get(POTASSIO)).isEqualByComparingTo("21.95");
        assertThat(v.get(CALCIO)).isEqualByComparingTo("0.93");
        assertThat(v.get(MAGNESIO)).isEqualByComparingTo("0.27");
        assertThat(v.get(H_AL)).isEqualByComparingTo("3.30");
    }

    @Test
    void naoDeveConfundirLinhasParecidas() {
        assertThat(MapeadorMedidasLaudo.classificar("P - Fósforo - Extrator Mehlich-1", "mg/dm³")).isEqualTo(FOSFORO);
        assertThat(MapeadorMedidasLaudo.classificar("P-rem - Fósforo remanescente ou de equilíbrio", "mg/L")).isEqualTo(P_REM);
        assertThat(MapeadorMedidasLaudo.classificar("H Hidrogênio", "cmolc/dm³")).isNull();
        assertThat(MapeadorMedidasLaudo.classificar("H + Al", "cmolc/dm³")).isEqualTo(H_AL);
        assertThat(MapeadorMedidasLaudo.classificar("t - Capacidade de troca catiônica efetiva", null)).isEqualTo(CTC_EFETIVA);
        assertThat(MapeadorMedidasLaudo.classificar("T - Capacidade de troca catiônica a pH 7 (C.T.C.)", null)).isEqualTo(CTC_POTENCIAL);
        assertThat(MapeadorMedidasLaudo.classificar("%Ca CTC % de Ca C.T.C.", null)).isEqualTo(PCT_CTC_CALCIO);
        assertThat(MapeadorMedidasLaudo.classificar("Ca/K", null)).isEqualTo(RELACAO_CA_K);
        assertThat(MapeadorMedidasLaudo.classificar("Mg/K", null)).isEqualTo(RELACAO_MG_K);
        assertThat(MapeadorMedidasLaudo.classificar("Zn - Zinco - Extrator Mehlich-1", "mg/dm³")).isNull();
        assertThat(MapeadorMedidasLaudo.classificar("Cu - Cobre", "mg/dm³")).isNull();
        assertThat(MapeadorMedidasLaudo.classificar("Mn - Manganês", "mg/dm³")).isNull();
        // O extrator do enxofre aparece como "monocálcio" ou "monocálcico": não pode virar cálcio.
        assertThat(MapeadorMedidasLaudo.classificar("S - Enxofre - Extrator monocálcio em ác. acético", "mg/dm³")).isEqualTo(ENXOFRE);
        assertThat(MapeadorMedidasLaudo.classificar("S - Enxofre - Extrator monocálcico em ác. acético", "mg/dm³")).isEqualTo(ENXOFRE);
        assertThat(MapeadorMedidasLaudo.classificar("Cálcio", "cmolc/dm³")).isEqualTo(CALCIO);
        assertThat(MapeadorMedidasLaudo.classificar("M.O. (%)", "%")).isEqualTo(MATERIA_ORGANICA);
        assertThat(MapeadorMedidasLaudo.classificar("V%", null)).isEqualTo(SAT_BASES);
        assertThat(MapeadorMedidasLaudo.classificar("m%", null)).isEqualTo(SAT_ALUMINIO);
    }

    @Test
    void deveConverterLaudoComColunasEmMmolcEGramasPorQuilo() {
        // Laudo com as determinações em colunas, unidades diferentes das do Incaper.
        var v = MapeadorMedidasLaudo.mapear(List.of(
                m("K", "mmolc/dm³", "4.5"), m("Na", "mmolc/dm³", "0.3"),
                m("Ca", "mmolc/dm³", "32"), m("Mg", "mmolc/dm³", "11"), m("Al", "mmolc/dm³", "1"), m("H+Al", "mmolc/dm³", "36"),
                m("M.O.", "g/kg", "31"), m("Argila", "%", "46"))).valores();

        assertThat(v.get(POTASSIO)).isEqualByComparingTo("175.95");
        assertThat(v.get(SODIO)).isEqualByComparingTo("6.90");
        assertThat(v.get(CALCIO)).isEqualByComparingTo("3.2");
        assertThat(v.get(MAGNESIO)).isEqualByComparingTo("1.1");
        assertThat(v.get(ALUMINIO)).isEqualByComparingTo("0.1");
        assertThat(v.get(H_AL)).isEqualByComparingTo("3.6");
        assertThat(v.get(MATERIA_ORGANICA)).isEqualByComparingTo("3.10");
        assertThat(v.get(ARGILA)).isEqualByComparingTo("46");
    }

    @Test
    void deveConverterCmolcECarbonoOrganico() {
        var v = MapeadorMedidasLaudo.mapear(List.of(
                m("Potássio", "cmolc/dm³", "0.25"), m("Carbono orgânico", "g/kg", "18"))).valores();

        assertThat(v.get(POTASSIO)).isEqualByComparingTo("97.75");
        assertThat(v.get(MATERIA_ORGANICA)).isEqualByComparingTo("3.10");
    }

    @Test
    void deveDeixarEmBrancoEAvisarQuandoAUnidadeEDesconhecida() {
        var resultado = MapeadorMedidasLaudo.mapear(List.of(m("Ca - Cálcio", "mg/dm³", "400")));

        assertThat(resultado.valores()).doesNotContainKey(Campo.CALCIO);
        assertThat(resultado.avisos()).singleElement().asString().contains("Cálcio").contains("mg/dm³");
    }

    @Test
    void deveAvisarQuandoSoTemPhEmCaCl2() {
        var resultado = MapeadorMedidasLaudo.mapear(List.of(m("pH em CaCl2", null, "4.8")));

        assertThat(resultado.valores()).doesNotContainKey(PH);
        assertThat(resultado.avisos()).singleElement().asString().contains("CaCl2").contains("4,8");
    }

    @Test
    void deveIgnorarLinhasSemNumeroOuSemNome() {
        var resultado = MapeadorMedidasLaudo.mapear(java.util.Arrays.asList(
                null, new MedidaLaudoDTO("K", "mg/dm³", null), new MedidaLaudoDTO(null, "mg/dm³", BigDecimal.ONE)));

        assertThat(resultado.valores()).isEmpty();
        assertThat(MapeadorMedidasLaudo.mapear(null).valores()).isEmpty();
    }
}
