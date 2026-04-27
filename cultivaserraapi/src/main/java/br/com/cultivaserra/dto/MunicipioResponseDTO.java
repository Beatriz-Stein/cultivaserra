package br.com.cultivaserra.dto;

import java.math.BigDecimal;

public record MunicipioResponseDTO(
        Long id,
        String nome,
        String estado,
        String codigoIbge,
        BigDecimal altitudeMedia,
        Long regiaoAgricolaId,
        String regiaoAgricolaNome,
        Boolean ativo
) {
}
