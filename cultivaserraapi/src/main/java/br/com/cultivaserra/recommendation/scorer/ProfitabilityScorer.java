package br.com.cultivaserra.recommendation.scorer;

import br.com.cultivaserra.entity.Plantio;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class ProfitabilityScorer {

    public BigDecimal calculate(List<Plantio> plantios) {
        return plantios.stream()
                .filter(plantio -> plantio.getReceitaEstimada() != null && plantio.getCustoEstimado() != null)
                .map(plantio -> plantio.getReceitaEstimada().subtract(plantio.getCustoEstimado()))
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(Math.max(plantios.size(), 1)), 2, RoundingMode.HALF_UP);
    }
}
