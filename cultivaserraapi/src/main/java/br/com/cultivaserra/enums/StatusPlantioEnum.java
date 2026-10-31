package br.com.cultivaserra.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum StatusPlantioEnum {
    PLANEJADO("Planejado"),
    EM_ANDAMENTO("Em andamento"),
    COLHIDO("Colhido"),
    PERDIDO("Perdido");

    private final String descricao;

    public boolean isEncerrado() {
        return this == COLHIDO || this == PERDIDO;
    }
}
