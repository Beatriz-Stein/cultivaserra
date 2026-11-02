package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public record DashboardResponseDTO(
        long totalPropriedades,
        long totalTalhoes,
        BigDecimal areaTotalTalhoes,
        long totalAnalises,
        long talhoesSemAnalise,
        long totalRecomendacoes,
        long totalPlantiosAtivos,
        UltimaAnalise ultimaAnalise,
        LocalDateTime ultimaRecomendacao,
        List<Alerta> alertas,
        List<SituacaoTalhao> talhoes,
        List<ProximaColheita> proximasColheitas
) {

    public record ProximaColheita(
            Long plantioId,
            String culturaNome,
            String talhaoNome,
            String propriedadeNome,
            LocalDate dataPrevisaoColheita,
            long diasParaColheita
    ) {
    }

    public record UltimaAnalise(
            Long analiseId,
            Long talhaoId,
            String talhaoNome,
            String propriedadeNome,
            LocalDate dataAnalise
    ) {
    }

    public record Alerta(
            String tipo,
            String severidade,
            String titulo,
            String mensagem,
            Long talhaoId,
            String talhaoNome,
            String propriedadeNome,
            Long plantioId
    ) {
    }

    public record SituacaoTalhao(
            Long talhaoId,
            String talhaoNome,
            Long propriedadeId,
            String propriedadeNome,
            BigDecimal area,
            Long ultimaAnaliseId,
            LocalDate ultimaAnaliseData,
            BigDecimal ph,
            BigDecimal saturacaoBases,
            String situacao,
            Long plantioAtualId,
            String culturaAtual,
            Long diasParaColheita
    ) {
    }
}
