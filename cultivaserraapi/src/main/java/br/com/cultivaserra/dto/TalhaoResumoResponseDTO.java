package br.com.cultivaserra.dto;

import java.math.BigDecimal;

public record TalhaoResumoResponseDTO(
        Long id,
        String nome,
        BigDecimal area,
        Long tipoSoloId,
        String tipoSoloNome,
        Long tipoIrrigacaoId,
        String tipoIrrigacaoNome,
        String culturaAtual,
        String observacoes
) {
}
