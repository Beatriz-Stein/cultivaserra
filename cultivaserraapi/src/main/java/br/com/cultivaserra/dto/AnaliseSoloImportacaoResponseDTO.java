package br.com.cultivaserra.dto;

import java.util.List;

public record AnaliseSoloImportacaoResponseDTO(
        String mensagem,
        Long analiseId,
        String arquivo,
        /** O que o produtor deve conferir: valores fora do normal, conversões de unidade, várias amostras. */
        List<String> avisos
) {
}
