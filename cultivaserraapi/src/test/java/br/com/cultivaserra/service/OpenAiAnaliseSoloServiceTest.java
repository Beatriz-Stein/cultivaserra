package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.cultivaserra.config.OpenAiProperties;
import br.com.cultivaserra.ia_prompt.AnaliseSoloPrompt;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class OpenAiAnaliseSoloServiceTest {

    private final OpenAiAnaliseSoloService service = new OpenAiAnaliseSoloService(
            new OpenAiProperties("chave-de-teste", "gpt-4.1-mini", "http://localhost:1"), new ObjectMapper());

    @Test
    void deveExigirRespostaNoFormatoJsonSchemaEstrito() {
        JsonNode requisicao = service.montarRequisicao("file-123", "Talhão do Café");

        JsonNode formato = requisicao.path("text").path("format");
        assertThat(formato.path("type").asText()).isEqualTo("json_schema");
        assertThat(formato.path("strict").asBoolean()).isTrue();
        assertThat(requisicao.path("input").get(0).path("content").get(1).path("file_id").asText()).isEqualTo("file-123");
    }

    @Test
    void promptDeveFixarUnidadesECitarOTalhao() {
        String prompt = AnaliseSoloPrompt.gerarPrompt("Talhão do \"Café\"\n");

        assertThat(prompt)
                .contains("Talhão do  Café")
                .contains("sodio: mg/dm³")
                .contains("multiplique por 391")
                .contains("divida por 10")
                .contains("até 15% Arenosa");
    }

    @Test
    void esquemaDeveSeguirAsRegrasDoModoEstrito() {
        verificarObjetoEstrito(AnaliseSoloPrompt.esquemaResposta(), "raiz");
    }

    /** No modo estrito, todo objeto precisa de additionalProperties=false e listar todos os campos em required. */
    private void verificarObjetoEstrito(JsonNode objeto, String caminho) {
        assertThat(objeto.path("additionalProperties").asBoolean(true)).as(caminho + " additionalProperties").isFalse();
        Set<String> campos = new HashSet<>();
        objeto.path("properties").fieldNames().forEachRemaining(campos::add);
        Set<String> obrigatorios = new HashSet<>();
        objeto.path("required").forEach(nome -> obrigatorios.add(nome.asText()));
        assertThat(obrigatorios).as(caminho + " required").isEqualTo(campos);
        objeto.path("properties").fields().forEachRemaining(campo -> {
            if ("object".equals(campo.getValue().path("type").asText())) {
                verificarObjetoEstrito(campo.getValue(), caminho + "." + campo.getKey());
            }
        });
    }
}
