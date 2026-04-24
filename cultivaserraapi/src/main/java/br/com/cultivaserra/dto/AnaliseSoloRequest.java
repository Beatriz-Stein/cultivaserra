package br.com.cultivaserra.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AnaliseSoloRequest(
        @NotNull LocalDate dataAnalise,
        BigDecimal ph,
        BigDecimal materiaOrganica,
        BigDecimal nitrogenio,
        BigDecimal fosforo,
        BigDecimal potassio,
        BigDecimal calcio,
        BigDecimal magnesio,
        BigDecimal enxofre,
        BigDecimal aluminio,
        BigDecimal saturacaoBases,
        String textura,
        String observacoes,
        String arquivoLaudo
) {
}
