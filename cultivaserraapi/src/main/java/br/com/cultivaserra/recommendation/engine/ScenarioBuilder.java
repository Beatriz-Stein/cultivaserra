package br.com.cultivaserra.recommendation.engine;

import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.enums.TipoCenario;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ScenarioBuilder {

    public RecommendationScenario build(TipoCenario tipoCenario, List<Cultura> culturasBase) {
        RecommendationScenario scenario = new RecommendationScenario(tipoCenario);
        culturasBase.stream().limit(3).forEach(cultura -> scenario.adicionarCultura(cultura.getNome()));
        return scenario;
    }
}
