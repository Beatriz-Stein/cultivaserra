package br.com.cultivaserra.dto;

import jakarta.validation.constraints.NotBlank;
import java.math.BigDecimal;

public record CulturaRequest(
        @NotBlank String nome,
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
