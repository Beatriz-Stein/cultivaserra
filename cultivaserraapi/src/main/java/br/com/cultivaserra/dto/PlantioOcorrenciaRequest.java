package br.com.cultivaserra.dto;

import br.com.cultivaserra.enums.TipoOcorrenciaPlantioEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

public record PlantioOcorrenciaRequest(
        @NotNull(message = "Informe o tipo de ocorrência.") TipoOcorrenciaPlantioEnum tipo,
        @NotNull(message = "Informe a data da ocorrência.") LocalDate dataOcorrencia,
        @NotBlank(message = "Descreva o que aconteceu.") @Size(max = 2000) String descricao
) {
}
