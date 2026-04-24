package br.com.cultivaserra.dto;

public record LoginResponse(
        String token,
        UsuarioResponse usuario
) {
}
