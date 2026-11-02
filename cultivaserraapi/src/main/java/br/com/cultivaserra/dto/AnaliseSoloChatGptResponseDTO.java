package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

public record AnaliseSoloChatGptResponseDTO(
        String registro,
        String cliente,
        String propriedade,
        String municipio,
        LocalDate data,
        BigDecimal valor,
        @JsonProperty("total_amostras")
        Integer totalAmostras,
        String textura,
        String profundidade,
        AnaliseSoloChatGptTabelasDTO tabelas
) {
}
