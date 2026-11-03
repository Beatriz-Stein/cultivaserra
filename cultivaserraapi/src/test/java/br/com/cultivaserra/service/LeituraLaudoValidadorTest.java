package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.cultivaserra.entity.AnaliseSolo;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class LeituraLaudoValidadorTest {

    private AnaliseSolo.AnaliseSoloBuilder analiseNormal() {
        return AnaliseSolo.builder()
                .dataAnalise(LocalDate.now().minusDays(10))
                .ph(new BigDecimal("5.6"))
                .fosforo(new BigDecimal("12"))
                .potassio(new BigDecimal("90"))
                .calcio(new BigDecimal("2.5"))
                .magnesio(new BigDecimal("0.8"))
                .aluminio(new BigDecimal("0.2"))
                .hAl(new BigDecimal("3.5"))
                .materiaOrganica(new BigDecimal("2.5"));
    }

    @Test
    void naoDeveAvisarNadaQuandoOsValoresSaoNormais() {
        assertThat(LeituraLaudoValidador.revisar(analiseNormal().build())).isEmpty();
    }

    @Test
    void deveDeixarEmBrancoValorImpossivelEAvisar() {
        AnaliseSolo analise = analiseNormal().ph(new BigDecimal("56")).build();

        List<String> avisos = LeituraLaudoValidador.revisar(analise);

        assertThat(analise.getPh()).isNull();
        assertThat(avisos).singleElement().asString().contains("pH").contains("56");
    }

    @Test
    void deveApenasAvisarPotassioMuitoBaixoSemConverter() {
        AnaliseSolo analise = analiseNormal().potassio(new BigDecimal("0.23")).build();

        List<String> avisos = LeituraLaudoValidador.revisar(analise);

        assertThat(analise.getPotassio()).isEqualByComparingTo("0.23");
        assertThat(avisos).singleElement().asString().contains("cmolc/dm³").contains("0,23");
    }

    @Test
    void naoDeveDisfarcarMateriaOrganicaImpossivelDividindoPorDez() {
        // Antes, 20,39 (que era o % de cálcio na CTC, de outra linha) virava matéria orgânica de 2,04 sem ninguém notar.
        AnaliseSolo analise = analiseNormal().materiaOrganica(new BigDecimal("20.39")).build();

        List<String> avisos = LeituraLaudoValidador.revisar(analise);

        assertThat(analise.getMateriaOrganica()).isNull();
        assertThat(avisos).singleElement().asString().contains("Matéria orgânica").contains("20,39");
    }

    @Test
    void deveAvisarQuandoNaoEncontraOsValoresPrincipais() {
        AnaliseSolo analise = AnaliseSolo.builder().dataAnalise(LocalDate.now()).build();

        assertThat(LeituraLaudoValidador.revisar(analise)).anyMatch(aviso -> aviso.contains("valores principais"));
    }
}
