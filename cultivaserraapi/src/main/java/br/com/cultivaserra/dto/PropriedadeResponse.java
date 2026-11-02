package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PropriedadeResponse(
        Long id,
        Long usuarioId,
        Long municipioId,
        String municipioNome,
        Long regiaoAgricolaId,
        String regiaoAgricolaNome,
        String nome,
        String localizacao,
        BigDecimal areaTotal,
        BigDecimal areaCultivavel,
        BigDecimal altitude,
        BigDecimal declividade,
        String observacoes,
        String foto,
        LocalDateTime dataCriacao,
        LocalDateTime dataAtualizacao
) {
}
