package br.com.cultivaserra.dto;

import java.math.BigDecimal;

public record CulturaResponse(
        Long id,
        String nome,
        String nomeCientifico,
        Integer cicloDias,
        String exigenciaHidrica,
        String exigenciaNutricional,
        String impactoSolo,
        String familiaBotanica,
        BigDecimal rentabilidadeMedia,
        String descricao
) {
}
