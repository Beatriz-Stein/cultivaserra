package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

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
        String fonte,

        /** Classes do Quadro 5 do Manual (p. 16), só para informação técnica. */
        String classificacaoAcidezPotencial,
        String classificacaoSomaBases,
        String classificacaoCtcTotal,
        String classificacaoCtcEfetiva,
        String classificacaoEnxofre,
        /** "dolomítico" ou "calcítico" pela relação Ca:Mg (Manual, p. 46); null sem Ca e Mg. */
        String tipoCalcario,
        /** Dose máxima de calcário por aplicação, em t/ha (Manual, p. 46; 2 t/ha/ano para perenes, p. 223). */
        BigDecimal doseMaximaCalcarioPorAplicacao,
        /** Adubação do capítulo 6 do Manual para a cultura do talhão; null sem cultura ou sem tabela no Manual. */
        Adubacao adubacao
) {
    /** Linhas prontas para a tela, com a página do Manual em "fonte". */
    public record Adubacao(List<String> plantio, List<String> cobertura, List<String> producao, List<String> observacoes, String fonte) {
    }
}
