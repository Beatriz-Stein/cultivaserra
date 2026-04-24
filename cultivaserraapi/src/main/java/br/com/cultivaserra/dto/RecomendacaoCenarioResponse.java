package br.com.cultivaserra.dto;

import br.com.cultivaserra.enums.TipoCenario;
import java.math.BigDecimal;
import java.util.List;

public record RecomendacaoCenarioResponse(
        TipoCenario tipoCenario,
        List<String> culturasSugeridas,
        BigDecimal pontuacaoSustentabilidade,
        BigDecimal pontuacaoRentabilidade,
        BigDecimal pontuacaoRisco,
        List<String> justificativas,
        List<String> alertas
) {
}
