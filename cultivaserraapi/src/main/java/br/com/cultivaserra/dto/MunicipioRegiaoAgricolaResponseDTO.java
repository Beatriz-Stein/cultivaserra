package br.com.cultivaserra.dto;

import java.time.LocalDateTime;

public record MunicipioRegiaoAgricolaResponseDTO(
        Long municipioId,
        String municipioNome,
        Long regiaoAgricolaId,
        String regiaoAgricolaNome,
        Boolean ativo,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
