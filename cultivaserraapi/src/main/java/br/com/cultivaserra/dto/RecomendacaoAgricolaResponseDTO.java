package br.com.cultivaserra.dto;

import java.util.List;

public record RecomendacaoAgricolaResponseDTO(
        Long regiaoAgricolaId,
        String regiaoAgricolaNome,
        List<String> culturasRecomendadas,
        List<String> culturasComAtencao,
        List<String> culturasNaoRecomendadas,
        String justificativaTecnica,
        List<String> observacoesFertilidade,
        Boolean necessidadeCalagem,
        Boolean atencaoAluminio,
        String recomendacaoTextual
) {
}
