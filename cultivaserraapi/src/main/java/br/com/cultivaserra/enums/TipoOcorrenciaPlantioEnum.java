package br.com.cultivaserra.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoOcorrenciaPlantioEnum {
    ADUBACAO("Adubação"),
    IRRIGACAO("Irrigação"),
    PRAGA_DOENCA("Praga ou doença"),
    TRATO_CULTURAL("Trato cultural"),
    CLIMA("Clima"),
    OBSERVACAO("Observação");

    private final String descricao;
}
