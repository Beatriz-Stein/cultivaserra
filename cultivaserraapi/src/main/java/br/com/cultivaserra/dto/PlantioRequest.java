package br.com.cultivaserra.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PlantioRequest(
        @NotNull(message = "Informe a cultura.") Long culturaId,
        @NotNull(message = "Informe a data do plantio.") LocalDate dataInicio,
        LocalDate dataPrevisaoColheita,
        @Positive(message = "A área plantada deve ser maior que zero.") BigDecimal areaPlantada,
        String observacoes,
        /** Sacas/ha (café) ou t/ha (banana); opcional. */
        @Positive(message = "A produtividade esperada deve ser maior que zero.") BigDecimal produtividadeEsperada
) {
}
