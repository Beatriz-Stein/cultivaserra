package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AnaliseSoloChatGptTabelasDTO(
        AnaliseSoloTabelaIdentificacaoDTO identificacao,

        @JsonProperty("analise_quimica")
        AnaliseSoloTabelaAnaliseQuimicaDTO analiseQuimica,

        AnaliseSoloTabelaIndicesDTO indices,
        AnaliseSoloUnidadesDTO unidades
) {
}
