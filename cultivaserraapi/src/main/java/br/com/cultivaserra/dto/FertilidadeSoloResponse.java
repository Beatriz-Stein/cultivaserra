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
        String diagnosticoGeral,

        /** Cultura usada como referência (plantio do talhão); null quando o talhão não tem plantio. */
        String culturaReferencia,
        /** Frase que explica a cultura e a textura usadas para interpretar fósforo e potássio. */
        String baseInterpretacao,
        BigDecimal saturacaoBasesDesejada,
        /** Calcário PRNT 100% em t/ha para a camada de 0 a 20 cm; null quando a amostra é de 20 a 40 cm. */
        BigDecimal necessidadeCalagem,
        String referenciaFosforo,
        String referenciaPotassio,
        String fonte
) {
}
