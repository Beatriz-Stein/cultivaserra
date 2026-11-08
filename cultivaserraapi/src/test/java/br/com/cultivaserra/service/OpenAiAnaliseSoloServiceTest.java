package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.cultivaserra.config.OpenAiProperties;
import br.com.cultivaserra.ia_prompt.AnaliseSoloPrompt;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.ByteArrayOutputStream;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

class OpenAiAnaliseSoloServiceTest {

    private final OpenAiAnaliseSoloService service = new OpenAiAnaliseSoloService(
            new OpenAiProperties("chave-de-teste", "gpt-4.1-mini", "http://localhost:1", "gpt-4.1"), new ObjectMapper());

    @Test
    void chaveColadaComQuebraDeLinhaOuEspacoFicaLimpa() {
        // No Render, valor colado de um bloco de notas chegou com quebra de linha e derrubou a conexão.
        assertThat(OpenAiAnaliseSoloService.chaveLimpa(" sk-proj-abc\ndef\r\n ")).isEqualTo("sk-proj-abcdef");
        assertThat(OpenAiAnaliseSoloService.chaveLimpa(null)).isEmpty();
    }

    @Test
    void deveExigirRespostaNoFormatoJsonSchemaEstrito() {
        JsonNode requisicao = service.montarRequisicao("file-123", List.of("data:image/jpeg;base64,/9j/"));

        JsonNode formato = requisicao.path("text").path("format");
        assertThat(formato.path("type").asText()).isEqualTo("json_schema");
        assertThat(formato.path("strict").asBoolean()).isTrue();
        JsonNode conteudo = requisicao.path("input").get(0).path("content");
        assertThat(conteudo.get(1).path("file_id").asText()).isEqualTo("file-123");
        // A página do PDF vai junto, como imagem em alta definição.
        assertThat(conteudo.get(2).path("type").asText()).isEqualTo("input_image");
        assertThat(conteudo.get(2).path("detail").asText()).isEqualTo("high");
        assertThat(requisicao.path("model").asText()).isEqualTo("gpt-4.1-mini");
        assertThat(requisicao.has("temperature")).isTrue();
    }

    @Test
    void deveTransformarCadaPaginaDoPdfEmImagem() throws Exception {
        byte[] pdf;
        try (PDDocument documento = new PDDocument()) {
            documento.addPage(new PDPage());
            documento.addPage(new PDPage());
            ByteArrayOutputStream saida = new ByteArrayOutputStream();
            documento.save(saida);
            pdf = saida.toByteArray();
        }

        List<String> paginas = OpenAiAnaliseSoloService.paginasComoImagem(pdf);

        assertThat(paginas).hasSize(2).allMatch(pagina -> pagina.startsWith("data:image/jpeg;base64,"));
    }

    @Test
    void pdfQueNaoAbreSegueSemImagens() {
        assertThat(OpenAiAnaliseSoloService.paginasComoImagem("isto não é um pdf".getBytes())).isEmpty();
    }

    @Test
    void modelosDeRaciocinioNaoRecebemTemperature() {
        assertThat(OpenAiAnaliseSoloService.aceitaTemperatura("gpt-4.1")).isTrue();
        assertThat(OpenAiAnaliseSoloService.aceitaTemperatura("gpt-5.4")).isFalse();
        assertThat(OpenAiAnaliseSoloService.aceitaTemperatura("o3")).isFalse();
    }

    @Test
    void deveEnviarFotoComoImagemEmAltaDefinicao() {
        JsonNode requisicao = service.montarRequisicaoComImagem("data:image/jpeg;base64,/9j/");

        JsonNode imagem = requisicao.path("input").get(0).path("content").get(1);
        assertThat(imagem.path("type").asText()).isEqualTo("input_image");
        assertThat(imagem.path("image_url").asText()).startsWith("data:image/jpeg;base64,");
        assertThat(imagem.path("detail").asText()).isEqualTo("high");
        assertThat(requisicao.path("model").asText()).isEqualTo("gpt-4.1");
        assertThat(requisicao.path("text").path("format").path("strict").asBoolean()).isTrue();
    }

    @Test
    void promptDevePedirSoTranscricaoLinhaPorLinhaDeTodasAsAmostras() {
        String prompt = AnaliseSoloPrompt.gerarPrompt();

        assertThat(prompt)
                .contains("Transcreva TODAS as amostras")
                .contains("NÃO interpreta e NÃO converte")
                .contains("DA MESMA LINHA")
                .contains("H e H + Al")
                .contains("não estiver legível")
                .doesNotContain("{TALHAO}")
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
            JsonNode tipo = campo.getValue();
            if ("object".equals(tipo.path("type").asText())) {
                verificarObjetoEstrito(tipo, caminho + "." + campo.getKey());
            } else if ("array".equals(tipo.path("type").asText()) && "object".equals(tipo.path("items").path("type").asText())) {
                verificarObjetoEstrito(tipo.path("items"), caminho + "." + campo.getKey() + "[]");
            }
        });
    }
}
