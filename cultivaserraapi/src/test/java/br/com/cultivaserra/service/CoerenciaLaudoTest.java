package br.com.cultivaserra.service;

import static br.com.cultivaserra.service.MapeadorMedidasLaudo.Campo.*;
import static org.assertj.core.api.Assertions.assertThat;

import br.com.cultivaserra.service.MapeadorMedidasLaudo.Campo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Os números abaixo são os de um laudo real de Santa Leopoldina, com os índices que o laboratório calculou. */
class CoerenciaLaudoTest {

    private Map<Campo, BigDecimal> laudoCorreto() {
        Map<Campo, BigDecimal> v = new EnumMap<>(Campo.class);
        v.put(FOSFORO, new BigDecimal("1.74"));
        v.put(POTASSIO, new BigDecimal("21.95"));
        v.put(CALCIO, new BigDecimal("0.93"));
        v.put(MAGNESIO, new BigDecimal("0.27"));
        v.put(ALUMINIO, new BigDecimal("0.12"));
        v.put(H_AL, new BigDecimal("3.30"));
        v.put(SOMA_BASES, new BigDecimal("1.26"));
        v.put(CTC_POTENCIAL, new BigDecimal("4.56"));
        v.put(RELACAO_CA_MG, new BigDecimal("3.44"));
        v.put(RELACAO_CA_K, new BigDecimal("16.57"));
        v.put(RELACAO_MG_K, new BigDecimal("4.81"));
        v.put(PCT_CTC_CALCIO, new BigDecimal("20.39"));
        v.put(PCT_CTC_MAGNESIO, new BigDecimal("5.92"));
        v.put(PCT_CTC_POTASSIO, new BigDecimal("1.23"));
        v.put(PCT_CTC_ALUMINIO, new BigDecimal("2.63"));
        return v;
    }

    private List<String> conferir(Map<Campo, BigDecimal> valores) {
        List<String> avisos = new ArrayList<>();
        CoerenciaLaudo.conferir(valores, avisos);
        return avisos;
    }

    @Test
    void leituraCertaNaoGeraAviso() {
        assertThat(conferir(laudoCorreto())).isEmpty();
    }

    @Test
    void naoDeveAcusarOPotassioQuandoSoALinhaDaPorcentagemFoiLidaErrada() {
        // O caso da tela: a "% de K na CTC" foi lida com o 2,63 do alumínio. O potássio está certo:
        // a soma de bases, Ca/K e Mg/K fecham com ele.
        var v = laudoCorreto();
        v.put(PCT_CTC_POTASSIO, new BigDecimal("2.63"));
        v.put(PCT_CTC_ALUMINIO, new BigDecimal("1.23"));

        assertThat(conferir(v)).isEmpty();
    }

    @Test
    void deveApontarOPotassioQuandoEleFoiLidoNaLinhaDoFosforo() {
        // O erro visto antes: potássio recebeu o 1,74 do fósforo (e virou 680,34 mg/dm³).
        var v = laudoCorreto();
        v.put(POTASSIO, new BigDecimal("680.34"));
        v.put(FOSFORO, new BigDecimal("21.95"));

        var avisos = conferir(v);

        assertThat(avisos).singleElement().asString()
                .contains("Confira o potássio").contains("680,34").contains("a soma de bases").contains("a relação Ca/K");
    }

    @Test
    void deveApontarCalcioEMagnesioTrocadosSemAcusarOPotassio() {
        var v = laudoCorreto();
        v.put(CALCIO, new BigDecimal("0.27"));
        v.put(MAGNESIO, new BigDecimal("0.93"));

        var avisos = conferir(v);

        assertThat(avisos).anyMatch(a -> a.startsWith("Confira o cálcio"));
        assertThat(avisos).anyMatch(a -> a.startsWith("Confira o magnésio"));
        assertThat(avisos).noneMatch(a -> a.contains("potássio"));
    }

    @Test
    void deveApontarOHAlQuandoFoiLidoOValorDoHidrogenio() {
        // H + Al = 3,30; a linha de cima ("H", hidrogênio) vale 3,18 e daria CTC 4,44 em vez de 4,56.
        var v = laudoCorreto();
        v.put(H_AL, new BigDecimal("3.18"));

        assertThat(conferir(v)).singleElement().asString().contains("Confira o H + Al").contains("a CTC a pH 7");
    }

    @Test
    void naoDeveReclamarDeArredondamentoDeLaudoEmMmolc() {
        // Laudo em mmolc/dm³ com números inteiros: SB 21, H+Al 36, T 57 (em cmolc: 2,1 e 3,6 e 5,7).
        Map<Campo, BigDecimal> v = new EnumMap<>(Campo.class);
        v.put(CALCIO, new BigDecimal("1.4"));
        v.put(MAGNESIO, new BigDecimal("0.5"));
        v.put(POTASSIO, new BigDecimal("78.2"));
        v.put(H_AL, new BigDecimal("3.6"));
        v.put(SOMA_BASES, new BigDecimal("2.1"));
        v.put(CTC_POTENCIAL, new BigDecimal("5.7"));

        assertThat(conferir(v)).isEmpty();
    }

    @Test
    void semIndicesDoLaudoNaoHaNadaParaConferir() {
        Map<Campo, BigDecimal> v = new EnumMap<>(Campo.class);
        v.put(CALCIO, new BigDecimal("2.1"));
        v.put(MAGNESIO, new BigDecimal("0.7"));
        v.put(POTASSIO, new BigDecimal("121.2"));

        assertThat(conferir(v)).isEmpty();
    }
}
