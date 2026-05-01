package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record AnaliseSoloTabelaIdentificacaoDTO(
        @JsonProperty("referencia_laboratorio")
        String referenciaLaboratorio,

        @JsonProperty("referencia_cliente")
        String referenciaCliente
) {
}
