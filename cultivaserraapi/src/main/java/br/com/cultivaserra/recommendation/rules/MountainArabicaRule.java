package br.com.cultivaserra.recommendation.rules;

import br.com.cultivaserra.recommendation.engine.RecommendationRule;
import br.com.cultivaserra.recommendation.model.RecommendationContext;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class MountainArabicaRule implements RecommendationRule {

    @Override
    public void apply(RecommendationContext context, RecommendationScenario scenario) {
        if (context.talhao().getAltitude() == null) {
            return;
        }

        BigDecimal altitude = context.talhao().getAltitude();
        if (altitude.compareTo(BigDecimal.valueOf(600)) >= 0 && altitude.compareTo(BigDecimal.valueOf(1200)) <= 0) {
            scenario.adicionarCultura("Café arábica");
            scenario.adicionarCultura("Planta de cobertura / Adubação verde");
            scenario.adicionarJustificativa("A altitude favorece manejo compatível com café arábica de montanha.");
            scenario.somarSustentabilidade(BigDecimal.valueOf(14));
        }
    }
}
