package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record TalhaoResponse(
        Long id,
        Long propriedadeId,
        String nome,
        BigDecimal area,
        Long tipoSoloId,
        String tipoSoloNome,
        Long tipoIrrigacaoId,
        String tipoIrrigacaoNome,
        BigDecimal altitude,
        BigDecimal declividade,
        String exposicaoSolar,
        String riscoErosao,
        String observacoes,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
