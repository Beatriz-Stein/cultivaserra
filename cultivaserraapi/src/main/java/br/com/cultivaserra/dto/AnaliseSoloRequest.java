package br.com.cultivaserra.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * DTO de requisição para cadastro de Análise de Solo
 *
 * Autor: Vito Rodrigues Franzosi
 * Data: 2026-04-25
 */
public record AnaliseSoloRequest(

        @NotNull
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

        // ===== CLASSIFICAÇÃO =====
        String textura,
        String profundidade, // Ex: "0-20", "20-40"

        // ===== METADADOS =====
        String observacoes,
        String arquivoLaudo
) {
}