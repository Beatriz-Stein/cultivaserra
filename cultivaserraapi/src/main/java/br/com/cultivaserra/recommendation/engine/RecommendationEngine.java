package br.com.cultivaserra.recommendation.engine;

import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.enums.TipoCenario;
import br.com.cultivaserra.recommendation.model.RecommendationContext;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class RecommendationEngine {

    private final ScenarioBuilder scenarioBuilder;
    private final List<RecommendationRule> rules;

    public RecommendationEngine(ScenarioBuilder scenarioBuilder, List<RecommendationRule> rules) {
        this.scenarioBuilder = scenarioBuilder;
        this.rules = rules;
    }

    public List<RecommendationScenario> generate(RecommendationContext context, List<Cultura> culturasBase) {
        List<RecommendationScenario> scenarios = new ArrayList<>();
        RecommendationScenario otimo = scenarioBuilder.build(TipoCenario.OTIMO, culturasBase);
        otimo.somarSustentabilidade(BigDecimal.valueOf(25));
        otimo.adicionarCultura("Feijão");
        otimo.adicionarCultura("Brássicas");
        runRules(context, otimo);
        scenarios.add(otimo);

        RecommendationScenario rentavel = scenarioBuilder.build(TipoCenario.RENTAVEL, culturasBase);
        rentavel.somarRentabilidade(BigDecimal.valueOf(25));
        rentavel.adicionarCultura("Tomate");
        rentavel.adicionarCultura("Alface");
        runRules(context, rentavel);
        scenarios.add(rentavel);

        return scenarios;
    }

    private void runRules(RecommendationContext context, RecommendationScenario scenario) {
        rules.forEach(rule -> rule.apply(context, scenario));
    }
}
