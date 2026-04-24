package br.com.cultivaserra.recommendation.rules;

import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.recommendation.engine.RecommendationRule;
import br.com.cultivaserra.recommendation.model.RecommendationContext;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;
import java.math.BigDecimal;
import java.util.Objects;
import org.springframework.stereotype.Component;

@Component
public class RepeatedCultureRule implements RecommendationRule {

    @Override
    public void apply(RecommendationContext context, RecommendationScenario scenario) {
        if (context.plantiosAnteriores().size() < 2) {
            return;
        }

        Plantio ultimo = context.plantiosAnteriores().get(0);
        Plantio penultimo = context.plantiosAnteriores().get(1);
        String familiaUltima = ultimo.getCultura().getFamiliaBotanica();
        String familiaPenultima = penultimo.getCultura().getFamiliaBotanica();

        if (Objects.nonNull(familiaUltima) && familiaUltima.equalsIgnoreCase(familiaPenultima)) {
            scenario.somarRisco(BigDecimal.valueOf(12));
            scenario.somarSustentabilidade(BigDecimal.valueOf(-8));
            scenario.adicionarAlerta("Há repetição recente da mesma família botânica no histórico do talhão.");
        }
    }
}
