package br.com.cultivaserra.dto;

import br.com.cultivaserra.enums.TipoOcorrenciaPlantioEnum;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record PlantioOcorrenciaResponse(
        Long id,
        TipoOcorrenciaPlantioEnum tipo,
        String tipoDescricao,
        LocalDate dataOcorrencia,
        String descricao,
        LocalDateTime dataRegistro
) {
}
