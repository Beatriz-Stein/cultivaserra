package br.com.cultivaserra.dto;

import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public record RecomendacaoAgricolaRequestDTO(
        Long municipioId,
        Long regiaoAgricolaId,
        String tipoSolo,
        BigDecimal ph,
        BigDecimal aluminio,
        BigDecimal calcio,
        BigDecimal magnesio,
        BigDecimal potassio,
        BigDecimal fosforo,
        BigDecimal materiaOrganica,
        BigDecimal saturacaoBases,
        BigDecimal saturacaoAluminio,
        BigDecimal ctc,
        BigDecimal altitude,
        String culturaPretendida,
        @Positive Long analiseSoloId
) {
}
