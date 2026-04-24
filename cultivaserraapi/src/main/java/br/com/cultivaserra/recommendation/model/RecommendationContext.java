package br.com.cultivaserra.recommendation.model;

import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.enums.ObjetivoRecomendacao;
import java.util.List;
import lombok.Builder;

@Builder
public record RecommendationContext(
        Talhao talhao,
        Propriedade propriedade,
        List<AnaliseSolo> analisesSolo,
        List<Plantio> plantiosAnteriores,
        ObjetivoRecomendacao objetivo
) {
}
