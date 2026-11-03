package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.math.BigDecimal;

/**
 * Uma linha do laudo copiada pela IA: o nome da determinação como está escrito, a unidade e o número da mesma linha.
 * A IA não decide a qual campo o número pertence nem converte nada; isso é feito pelo sistema.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record MedidaLaudoDTO(
        String rotulo,
        String unidade,
        BigDecimal valor
) {
}
