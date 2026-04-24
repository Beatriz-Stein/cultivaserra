package br.com.cultivaserra.recommendation.rules;

import br.com.cultivaserra.recommendation.engine.RecommendationRule;
import br.com.cultivaserra.recommendation.model.RecommendationContext;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Component;

@Component
public class SoilAnalysisRecencyRule implements RecommendationRule {

    @Override
    public void apply(RecommendationContext context, RecommendationScenario scenario) {
        if (context.analisesSolo().isEmpty()) {
            scenario.adicionarAlerta("Não há análise de solo cadastrada para o talhão.");
            scenario.somarRisco(BigDecimal.valueOf(15));
            return;
        }

        LocalDate ultimaAnalise = context.analisesSolo().getFirst().getDataAnalise();
        if (ultimaAnalise.isBefore(LocalDate.now().minusMonths(24))) {
            scenario.adicionarAlerta("A análise de solo está desatualizada há mais de 24 meses.");
            scenario.somarRisco(BigDecimal.valueOf(10));
        } else {
            scenario.adicionarJustificativa("Há análise de solo recente disponível para embasar o manejo.");
            scenario.somarSustentabilidade(BigDecimal.valueOf(20));
        }
    }
}
