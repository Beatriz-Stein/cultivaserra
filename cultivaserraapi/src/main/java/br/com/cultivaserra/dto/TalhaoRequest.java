package br.com.cultivaserra.dto;

import br.com.cultivaserra.enums.ExposicaoSolarEnum;
import br.com.cultivaserra.enums.RiscoDeErosaoEnum;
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
        ExposicaoSolarEnum exposicaoSolar,
        RiscoDeErosaoEnum riscoErosao,
        String observacoes
) {
}
