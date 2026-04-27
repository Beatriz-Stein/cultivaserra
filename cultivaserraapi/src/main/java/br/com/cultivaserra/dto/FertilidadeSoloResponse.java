package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FertilidadeSoloResponse(
        Long analiseSoloId,
        Long talhaoId,
        LocalDate dataAnalise,

        BigDecimal somaBases,
        BigDecimal ctcTotal,
        BigDecimal ctcEfetiva,
        BigDecimal saturacaoBases,
        BigDecimal saturacaoAluminio,
        BigDecimal indiceFertilidade,

        String classificacaoPh,
        String classificacaoMateriaOrganica,
        String classificacaoFosforo,
        String classificacaoPotassio,
        String classificacaoCalcio,
        String classificacaoMagnesio,
        String classificacaoAluminio,
        String classificacaoSaturacaoBases,
        String classificacaoSaturacaoAluminio,
        String classificacaoIndiceFertilidade,

        String recomendacaoCalagem,
        String recomendacaoGessagem,
        String recomendacaoFosforo,
        String recomendacaoPotassio,
        String recomendacaoMateriaOrganica,
        String diagnosticoGeral
) {
}
