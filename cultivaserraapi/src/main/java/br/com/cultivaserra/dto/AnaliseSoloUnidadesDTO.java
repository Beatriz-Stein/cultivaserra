package br.com.cultivaserra.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/** Unidade escrita no cabeçalho de cada coluna do laudo, copiada pela IA sem conversão. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AnaliseSoloUnidadesDTO(
        String potassio,
        String sodio,
        String calcio,
        String magnesio,
        String aluminio,
        @JsonProperty("hidrogenio_aluminio")
        String hidrogenioAluminio,
        @JsonProperty("materia_organica")
        String materiaOrganica,
        @JsonProperty("soma_bases")
        String somaBases,
        @JsonProperty("ctc_efetiva")
        String ctcEfetiva,
        @JsonProperty("ctc_potencial")
        String ctcPotencial
) {
}
