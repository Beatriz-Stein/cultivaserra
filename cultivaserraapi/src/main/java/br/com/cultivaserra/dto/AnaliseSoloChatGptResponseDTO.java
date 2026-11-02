package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
public record AnaliseSoloChatGptResponseDTO(
        /** Linha da tabela que a IA copiou antes de preencher os números (ajuda a não misturar amostras). */
        @JsonProperty("linha_da_amostra")
        String linhaDaAmostra,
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
