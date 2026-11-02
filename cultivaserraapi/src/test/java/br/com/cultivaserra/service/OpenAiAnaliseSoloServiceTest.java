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
            new OpenAiProperties("chave-de-teste", "gpt-4.1-mini", "http://localhost:1", "gpt-4.1"), new ObjectMapper());

    @Test
    void deveExigirRespostaNoFormatoJsonSchemaEstrito() {
        JsonNode requisicao = service.montarRequisicao("file-123", "Talhão do Café");

        JsonNode formato = requisicao.path("text").path("format");
        assertThat(formato.path("type").asText()).isEqualTo("json_schema");
        assertThat(formato.path("strict").asBoolean()).isTrue();
        assertThat(requisicao.path("input").get(0).path("content").get(1).path("file_id").asText()).isEqualTo("file-123");
    }

    @Test
    void deveEnviarFotoComoImagemEmAltaDefinicao() {
        JsonNode requisicao = service.montarRequisicaoComImagem("data:image/jpeg;base64,/9j/", "Horta");

        JsonNode imagem = requisicao.path("input").get(0).path("content").get(1);
        assertThat(imagem.path("type").asText()).isEqualTo("input_image");
        assertThat(imagem.path("image_url").asText()).startsWith("data:image/jpeg;base64,");
        assertThat(imagem.path("detail").asText()).isEqualTo("high");
        assertThat(requisicao.path("model").asText()).isEqualTo("gpt-4.1");
        assertThat(requisicao.path("text").path("format").path("strict").asBoolean()).isTrue();
    }

    @Test
    void promptDevePedirNumerosSemConversaoECitarOTalhao() {
        String prompt = AnaliseSoloPrompt.gerarPrompt("Talhão do \"Café\"\n");

        assertThat(prompt)
                .contains("Talhão do  Café")
                .contains("NÃO CONVERTA UNIDADES")
                .contains("mmolc/dm³")
                .contains("linha_da_amostra")
                .contains("até 15% Arenosa")
                .contains("ilegível")
                .doesNotContain("multiplique por 391");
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
