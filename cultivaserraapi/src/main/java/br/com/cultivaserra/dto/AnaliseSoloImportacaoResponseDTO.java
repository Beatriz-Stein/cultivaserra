package br.com.cultivaserra.dto;

public record AnaliseSoloImportacaoResponseDTO(
        String mensagem,
        Long analiseId,
        String arquivo
) {
}
