package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record AnaliseSoloTabelaAnaliseQuimicaDTO(
        BigDecimal ph,
        BigDecimal fosforo,
        BigDecimal potassio,
        BigDecimal sodio,
        BigDecimal calcio,
        BigDecimal magnesio,
        BigDecimal aluminio,

        @JsonProperty("hidrogenio_aluminio")
        BigDecimal hidrogenioAluminio,

        @JsonProperty("materia_organica")
        BigDecimal materiaOrganica,
        BigDecimal enxofre,
        @JsonProperty("p_rem")
        BigDecimal pRem
) {
}
