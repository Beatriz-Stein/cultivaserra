package br.com.cultivaserra.recommendation.rules;

import br.com.cultivaserra.recommendation.engine.RecommendationRule;
import br.com.cultivaserra.recommendation.model.RecommendationContext;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class SlopeProtectionRule implements RecommendationRule {

    @Override
    public void apply(RecommendationContext context, RecommendationScenario scenario) {
        if (context.talhao().getDeclividade() != null && context.talhao().getDeclividade().compareTo(BigDecimal.valueOf(20)) >= 0) {
            scenario.somarRisco(BigDecimal.valueOf(18));
            scenario.adicionarAlerta("Talhão com declividade elevada. Priorizar cobertura do solo e práticas conservacionistas.");
            scenario.adicionarCultura("Planta de cobertura / Adubação verde");
        }
    }
}
