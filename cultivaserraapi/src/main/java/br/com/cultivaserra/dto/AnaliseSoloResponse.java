package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de resposta para Análise de Solo
 *
 * Autor: Vito Rodrigues Franzosi
 * Data: 2026-04-25
 */
public record AnaliseSoloResponse(
        Long id,
        Long talhaoId,
        LocalDate dataAnalise,

        // ===== QUÍMICA BÁSICA =====
        BigDecimal ph,
        BigDecimal materiaOrganica,

        // ===== MACRONUTRIENTES =====
        BigDecimal fosforo,
        BigDecimal potassio,
        BigDecimal calcio,
        BigDecimal magnesio,
        BigDecimal enxofre,

        // ===== ACIDEZ =====
        BigDecimal aluminio,
        BigDecimal hAl,

        // ===== BASES ADICIONAIS =====
        BigDecimal sodio,

        // ===== AUXILIARES IMPORTANTES =====
        BigDecimal pRem,
        BigDecimal ctcTotal,
        BigDecimal ctcEfetiva,

        // ===== CLASSIFICAÇÃO =====
        String textura,
        String profundidade,

        // ===== METADADOS =====
        String observacoes,
        String arquivoLaudo
) {
}