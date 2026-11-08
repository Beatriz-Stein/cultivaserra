package br.com.cultivaserra.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record SugestaoPlantioResponseDTO(
        Long talhaoId,
        String talhaoNome,
        String propriedadeNome,
        String municipioNome,
        BigDecimal declividade,
        String irrigacao,
        LocalDate dataAnalise,
        String situacaoSolo,
        String ultimaCultura,
        String culturaEmAndamento,
        List<String> preparoSolo,
        List<Sugestao> sugestoes,
        /** Uma lista por cultura em andamento no talhão (ex.: café e banana juntos); sem nada em andamento, o último plantio. */
        List<GrupoSugestao> porCultura
) {

    /** O que plantar depois de {@code culturaAnterior}, com a rotação calculada em relação a ela. */
    public record GrupoSugestao(String culturaAnterior, boolean emAndamento, List<Sugestao> sugestoes) {
    }

    public record Sugestao(
            Long culturaId,
            String culturaNome,
            Integer cicloDias,
            int pontuacao,
            String nivel,
            List<String> pontosPositivos,
            List<String> cuidados
    ) {
    }
}
