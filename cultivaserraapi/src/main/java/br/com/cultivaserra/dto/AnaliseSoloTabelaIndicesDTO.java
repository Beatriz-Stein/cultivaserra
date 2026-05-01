package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;

public record AnaliseSoloTabelaIndicesDTO(
        @JsonProperty("soma_bases")
        BigDecimal somaBases,

        @JsonProperty("ctc_efetiva")
        BigDecimal ctcEfetiva,

        @JsonProperty("ctc_potencial")
        BigDecimal ctcPotencial,

        @JsonProperty("saturacao_bases")
        BigDecimal saturacaoBases,

        @JsonProperty("saturacao_aluminio")
        BigDecimal saturacaoAluminio
) {
}
