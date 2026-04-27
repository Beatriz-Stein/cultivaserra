package br.com.cultivaserra.dto;

import java.time.LocalDateTime;

public record RegiaoAgricolaResponseDTO(
        Long id,
        String nome,
        String estado,
        String descricao,
        String caracteristicas,
        String culturasRecomendadas,
        Boolean ativo,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
