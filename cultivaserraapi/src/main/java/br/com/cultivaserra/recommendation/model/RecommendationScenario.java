package br.com.cultivaserra.recommendation.model;

import br.com.cultivaserra.enums.TipoCenario;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;

@Getter
public class RecommendationScenario {

    private final TipoCenario tipoCenario;
    private final List<String> culturasSugeridas = new ArrayList<>();
    private final List<String> justificativas = new ArrayList<>();
    private final List<String> alertas = new ArrayList<>();
    private BigDecimal pontuacaoSustentabilidade = BigDecimal.ZERO;
    private BigDecimal pontuacaoRentabilidade = BigDecimal.ZERO;
    private BigDecimal pontuacaoRisco = BigDecimal.ZERO;

    public RecommendationScenario(TipoCenario tipoCenario) {
        this.tipoCenario = tipoCenario;
    }

    public void adicionarCultura(String cultura) {
        if (!culturasSugeridas.contains(cultura)) {
            culturasSugeridas.add(cultura);
        }
    }

    public void adicionarJustificativa(String justificativa) {
        justificativas.add(justificativa);
    }

    public void adicionarAlerta(String alerta) {
        alertas.add(alerta);
    }

    public void somarSustentabilidade(BigDecimal valor) {
        pontuacaoSustentabilidade = pontuacaoSustentabilidade.add(valor);
    }

    public void somarRentabilidade(BigDecimal valor) {
        pontuacaoRentabilidade = pontuacaoRentabilidade.add(valor);
    }

    public void somarRisco(BigDecimal valor) {
        pontuacaoRisco = pontuacaoRisco.add(valor);
    }
}
