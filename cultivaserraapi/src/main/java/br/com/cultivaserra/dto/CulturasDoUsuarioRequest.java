package br.com.cultivaserra.dto;

import java.util.List;

/** Lista completa das culturas que o produtor planta ou consegue plantar (substitui a anterior). */
public record CulturasDoUsuarioRequest(List<Long> culturaIds) {
}
