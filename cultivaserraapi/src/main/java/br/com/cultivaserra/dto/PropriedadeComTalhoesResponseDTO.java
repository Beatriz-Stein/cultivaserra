package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.util.List;

public record PropriedadeComTalhoesResponseDTO(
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
        List<TalhaoResumoResponseDTO> talhoes
) {
}
