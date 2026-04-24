package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AnaliseSoloResponse(
        Long id,
        Long talhaoId,
        LocalDate dataAnalise,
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
