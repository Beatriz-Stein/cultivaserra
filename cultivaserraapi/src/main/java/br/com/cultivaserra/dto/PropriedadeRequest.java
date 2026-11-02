package br.com.cultivaserra.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record PropriedadeRequest(
        @NotNull Long municipioId,
        @NotBlank @Size(max = 150) String nome,
        @Size(max = 255) String localizacao,
        BigDecimal areaTotal,
        BigDecimal areaCultivavel,
        BigDecimal altitude,
        BigDecimal declividade,
        String observacoes,
        @Size(max = 3_000_000, message = "A foto é grande demais. Escolha outra ou tire uma nova.") String foto
) {
}
