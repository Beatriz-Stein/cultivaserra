package br.com.cultivaserra.dto;

import br.com.cultivaserra.enums.ObjetivoRecomendacao;
import jakarta.validation.constraints.NotNull;

public record GerarRecomendacaoRequest(
        @NotNull Long talhaoId,
        @NotNull ObjetivoRecomendacao objetivoRecomendacao
) {
}
