package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.util.List;

public record TalhaoResumoResponseDTO(
        Long id,
        String nome,
        BigDecimal area,
        Long tipoSoloId,
        String tipoSoloNome,
        Long tipoIrrigacaoId,
        String tipoIrrigacaoNome,
        String culturaAtual,
        /** Todos os plantios em andamento ou planejados (um talhão pode ter café e banana juntos). */
        List<PlantioAtual> plantiosAtuais,
        String observacoes
) {

    public record PlantioAtual(Long id, String culturaNome) {
    }
}
