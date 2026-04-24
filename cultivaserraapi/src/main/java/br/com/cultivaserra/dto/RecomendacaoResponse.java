package br.com.cultivaserra.dto;

import br.com.cultivaserra.enums.ObjetivoRecomendacao;
import java.time.LocalDateTime;
import java.util.List;

public record RecomendacaoResponse(
        Long talhaoId,
        String talhaoNome,
        ObjetivoRecomendacao objetivo,
        LocalDateTime dataGeracao,
        List<RecomendacaoCenarioResponse> cenarios
) {
}
