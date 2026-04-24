package br.com.cultivaserra.recommendation.engine;

import br.com.cultivaserra.recommendation.model.RecommendationContext;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;

public interface RecommendationRule {

    void apply(RecommendationContext context, RecommendationScenario scenario);
}
