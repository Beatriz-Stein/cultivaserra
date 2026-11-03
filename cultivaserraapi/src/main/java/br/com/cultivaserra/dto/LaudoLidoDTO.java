package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** O que a IA transcreveu do laudo (PDF ou foto): dados do cabeçalho e as linhas da tabela, sem interpretação. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record LaudoLidoDTO(
        String registro,
        String cliente,
        String propriedade,
        String municipio,
        LocalDate data,
        BigDecimal valor,
        @JsonProperty("amostra_usada")
        String amostraUsada,
        @JsonProperty("amostras_no_laudo")
        List<String> amostrasNoLaudo,
        String profundidade,
        String textura,
        List<MedidaLaudoDTO> medidas
) {
}
