package br.com.cultivaserra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record TalhaoRequest(
        @NotBlank @Size(max = 120) String nome,
        BigDecimal area,
        Long tipoSoloId,
        Long tipoIrrigacaoId,
        BigDecimal altitude,
        BigDecimal declividade,
        String exposicaoSolar,
        String riscoErosao,
        String observacoes
) {
}
