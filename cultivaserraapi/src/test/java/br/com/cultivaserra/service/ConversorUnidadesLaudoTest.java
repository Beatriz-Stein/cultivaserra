package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.cultivaserra.dto.AnaliseSoloUnidadesDTO;
import br.com.cultivaserra.entity.AnaliseSolo;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ConversorUnidadesLaudoTest {

    @Test
    void deveConverterLaudoEmMmolcEGramasPorQuilo() {
        // Valores da amostra em que a IA, convertendo sozinha, usou o fator de cmolc e multiplicou o potássio por 10.
        AnaliseSolo analise = AnaliseSolo.builder()
                .potassio(new BigDecimal("4.5")).sodio(new BigDecimal("0.3"))
                .calcio(new BigDecimal("32")).magnesio(new BigDecimal("11")).aluminio(new BigDecimal("1")).hAl(new BigDecimal("36"))
                .materiaOrganica(new BigDecimal("31"))
                .build();
        AnaliseSoloUnidadesDTO unidades = new AnaliseSoloUnidadesDTO("mmolc/dm³", "mmolc/dm³", "mmolc/dm³", "mmolc/dm³",
                "mmolc/dm³", "mmolc/dm³", "g/kg", null, null, null);
        List<String> avisos = new ArrayList<>();

        ConversorUnidadesLaudo.converter(analise, unidades, avisos);

        assertThat(analise.getPotassio()).isEqualByComparingTo("175.95");
        assertThat(analise.getSodio()).isEqualByComparingTo("6.90");
        assertThat(analise.getCalcio()).isEqualByComparingTo("3.2");
        assertThat(analise.getMagnesio()).isEqualByComparingTo("1.1");
        assertThat(analise.getAluminio()).isEqualByComparingTo("0.1");
        assertThat(analise.getHAl()).isEqualByComparingTo("3.6");
        assertThat(analise.getMateriaOrganica()).isEqualByComparingTo("3.10");
        assertThat(avisos).isEmpty();
    }

    @Test
    void deveManterLaudoDoIncaperQueJaEstaNasUnidadesDoSistema() {
        AnaliseSolo analise = AnaliseSolo.builder()
                .potassio(new BigDecimal("73")).sodio(new BigDecimal("15")).calcio(new BigDecimal("1.2")).materiaOrganica(new BigDecimal("1.9"))
                .build();
        AnaliseSoloUnidadesDTO unidades = new AnaliseSoloUnidadesDTO("mg/dm³", "mg/dm³", "cmolc/dm³", null, null, null, "dag/kg", null, null, null);

        ConversorUnidadesLaudo.converter(analise, unidades, new ArrayList<>());

        assertThat(analise.getPotassio()).isEqualByComparingTo("73");
        assertThat(analise.getSodio()).isEqualByComparingTo("15");
        assertThat(analise.getCalcio()).isEqualByComparingTo("1.2");
        assertThat(analise.getMateriaOrganica()).isEqualByComparingTo("1.9");
    }

    @Test
    void deveConverterCmolcECarbonoOrganico() {
        AnaliseSolo analise = AnaliseSolo.builder().potassio(new BigDecimal("0.25")).materiaOrganica(new BigDecimal("18")).build();
        AnaliseSoloUnidadesDTO unidades = new AnaliseSoloUnidadesDTO("cmolc/dm³", null, null, null, null, null, "C.O. g/kg", null, null, null);

        ConversorUnidadesLaudo.converter(analise, unidades, new ArrayList<>());

        assertThat(analise.getPotassio()).isEqualByComparingTo("97.75");
        assertThat(analise.getMateriaOrganica()).isEqualByComparingTo("3.10");
    }

    @Test
    void deveDeixarEmBrancoEAvisarQuandoAUnidadeEDesconhecida() {
        AnaliseSolo analise = AnaliseSolo.builder().calcio(new BigDecimal("400")).build();
        AnaliseSoloUnidadesDTO unidades = new AnaliseSoloUnidadesDTO(null, null, "mg/dm³", null, null, null, null, null, null, null);
        List<String> avisos = new ArrayList<>();

        ConversorUnidadesLaudo.converter(analise, unidades, avisos);

        assertThat(analise.getCalcio()).isNull();
        assertThat(avisos).singleElement().asString().contains("Cálcio").contains("mg/dm³");
    }
}
