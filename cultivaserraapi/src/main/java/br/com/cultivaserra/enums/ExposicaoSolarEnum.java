package br.com.cultivaserra.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum ExposicaoSolarEnum {
    SOLDAMANHA("Sol da manhã"),
    SOLDATARDE("Sol da tarde"),
    SOLPLENO("Sol pleno");

    private final String descricao;
}
