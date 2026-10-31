package br.com.cultivaserra.dto;

import br.com.cultivaserra.enums.StatusPlantioEnum;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import java.math.BigDecimal;
import java.time.LocalDate;

public record PlantioEncerramentoRequest(
        @NotNull(message = "Informe se o plantio foi colhido ou perdido.") StatusPlantioEnum status,
        @NotNull(message = "Informe a data de encerramento.") LocalDate dataFim,
        @PositiveOrZero(message = "A produtividade não pode ser negativa.") BigDecimal produtividade,
        String observacoes
) {
}
