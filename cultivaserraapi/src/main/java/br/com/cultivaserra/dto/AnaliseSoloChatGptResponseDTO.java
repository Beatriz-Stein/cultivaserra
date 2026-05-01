package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AnaliseSoloChatGptResponseDTO(
        String registro,
        String cliente,
        String propriedade,
        String municipio,
        LocalDate data,
        BigDecimal valor,
        AnaliseSoloChatGptTabelasDTO tabelas
) {
}
