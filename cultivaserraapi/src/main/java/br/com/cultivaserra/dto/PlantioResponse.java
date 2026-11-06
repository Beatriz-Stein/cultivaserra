package br.com.cultivaserra.dto;

import br.com.cultivaserra.enums.StatusPlantioEnum;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PlantioResponse(
        Long id,
        Long talhaoId,
        String talhaoNome,
        Long propriedadeId,
        String propriedadeNome,
        Long culturaId,
        String culturaNome,
        LocalDate dataInicio,
        LocalDate dataPrevisaoColheita,
        LocalDate dataFim,
        BigDecimal areaPlantada,
        BigDecimal produtividade,
        BigDecimal produtividadeEsperada,
        StatusPlantioEnum status,
        String statusDescricao,
        String observacoes,
        Integer diasDesdePlantio,
        Integer diasParaColheita,
        Integer progresso,
        boolean colheitaAtrasada,
        long totalOcorrencias,
        PlantioOcorrenciaResponse ultimaOcorrencia,
        List<PlantioOcorrenciaResponse> ocorrencias
) {
}
