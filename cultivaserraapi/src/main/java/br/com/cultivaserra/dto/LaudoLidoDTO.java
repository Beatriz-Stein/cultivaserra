package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * O que a IA transcreveu do laudo (PDF ou foto): dados do cabeçalho e as linhas da tabela de cada amostra, sem
 * interpretação. Quem escolhe a amostra do talhão é o sistema (EscolhaAmostraLaudo), não a IA.
 *
 * {@code amostraUsada}, {@code amostrasNoLaudo} e {@code medidas} são do formato antigo (a IA escolhia a amostra);
 * continuam aceitos para leituras salvas nesse formato.
 */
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
        List<MedidaLaudoDTO> medidas,
        List<AmostraLida> amostras
) {

    /** Uma amostra do laudo: a identificação escrita pelo laboratório e as linhas da tabela dela. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record AmostraLida(String identificacao, List<MedidaLaudoDTO> medidas) {
    }
}
