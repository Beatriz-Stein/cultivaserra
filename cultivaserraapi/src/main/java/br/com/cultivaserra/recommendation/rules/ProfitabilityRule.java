package br.com.cultivaserra.recommendation.rules;

import br.com.cultivaserra.enums.TipoCenario;
import br.com.cultivaserra.recommendation.engine.RecommendationRule;
import br.com.cultivaserra.recommendation.model.RecommendationContext;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;
import br.com.cultivaserra.recommendation.scorer.ProfitabilityScorer;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ProfitabilityRule implements RecommendationRule {

    private final ProfitabilityScorer profitabilityScorer;

    @Override
    public void apply(RecommendationContext context, RecommendationScenario scenario) {
        BigDecimal score = profitabilityScorer.calculate(context.plantiosAnteriores());
        if (score.compareTo(BigDecimal.ZERO) > 0) {
            scenario.somarRentabilidade(score.min(BigDecimal.valueOf(40)));
            scenario.adicionarJustificativa("O histórico recente indica potencial econômico positivo.");
        }

        if (scenario.getTipoCenario() == TipoCenario.RENTAVEL) {
            scenario.somarRentabilidade(BigDecimal.valueOf(12));
            scenario.adicionarCultura("Tomate");
            scenario.adicionarCultura("Milho");
        }
    }
}
