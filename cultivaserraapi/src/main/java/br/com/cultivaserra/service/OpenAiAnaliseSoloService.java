package br.com.cultivaserra.service;

import br.com.cultivaserra.config.OpenAiProperties;
import br.com.cultivaserra.ia_prompt.AnaliseSoloPrompt;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.time.Duration;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

/** Lê o PDF do laudo com a OpenAI e devolve os valores no formato de {@link AnaliseSoloPrompt#esquemaResposta()}. */
@Slf4j
@Service
public class OpenAiAnaliseSoloService {

    private final RestClient restClient;
    private final OpenAiProperties properties;
    private final ObjectMapper objectMapper;

    public OpenAiAnaliseSoloService(OpenAiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;

        // Sem limite de tempo, uma demora da OpenAI deixava a tela do produtor carregando para sempre.
        SimpleClientHttpRequestFactory tempoLimite = new SimpleClientHttpRequestFactory();
        tempoLimite.setConnectTimeout(Duration.ofSeconds(15));
        tempoLimite.setReadTimeout(Duration.ofSeconds(120));

        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .requestFactory(tempoLimite)
                .defaultHeader("Authorization", "Bearer " + properties.apiKey())
                .build();
    }

    public String extrairJsonDoPdf(MultipartFile pdf, String nomeTalhao) {
        String fileId = null;
        try {
            fileId = enviarArquivo(pdf);
            return enviarPrompt(fileId, nomeTalhao);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao extrair dados da análise de solo com a OpenAI.", e);
        } finally {
            if (fileId != null) apagarArquivo(fileId);
        }
    }

    private String enviarArquivo(MultipartFile pdf) throws Exception {
        var body = new LinkedMultiValueMap<String, Object>();

        body.add("purpose", "user_data");
        body.add("file", new ByteArrayResource(pdf.getBytes()) {
            @Override
            public String getFilename() {
                return pdf.getOriginalFilename() != null
                        ? pdf.getOriginalFilename()
                        : "analise-solo.pdf";
            }
        });

        String response = restClient.post()
                .uri("/files")
                .contentType(MediaType.MULTIPART_FORM_DATA)
                .body(body)
                .retrieve()
                .body(String.class);

        JsonNode json = objectMapper.readTree(response);
        return json.get("id").asText();
    }

    String enviarPrompt(String fileId, String nomeTalhao) throws Exception {
        String response = restClient.post()
                .uri("/responses")
                .contentType(MediaType.APPLICATION_JSON)
                .body(objectMapper.writeValueAsString(montarRequisicao(fileId, nomeTalhao)))
                .retrieve()
                .body(String.class);

        return extrairTextoDaResposta(response);
    }

    /** Corpo da chamada à Responses API, com saída em JSON Schema estrito. */
    ObjectNode montarRequisicao(String fileId, String nomeTalhao) {
        ObjectNode requisicao = objectMapper.createObjectNode();
        requisicao.put("model", properties.model());
        requisicao.put("temperature", 0);

        ObjectNode mensagem = requisicao.putArray("input").addObject();
        mensagem.put("role", "user");
        var conteudo = mensagem.putArray("content");
        conteudo.addObject().put("type", "input_text").put("text", AnaliseSoloPrompt.gerarPrompt(nomeTalhao));
        conteudo.addObject().put("type", "input_file").put("file_id", fileId);

        ObjectNode formato = requisicao.putObject("text").putObject("format");
        formato.put("type", "json_schema");
        formato.put("name", "laudo_analise_solo");
        formato.put("strict", true);
        formato.set("schema", AnaliseSoloPrompt.esquemaResposta());
        return requisicao;
    }

    private String extrairTextoDaResposta(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);

        for (JsonNode item : root.path("output")) {
            for (JsonNode contentItem : item.path("content")) {
                String tipo = contentItem.path("type").asText();
                if ("output_text".equals(tipo)) {
                    return contentItem.path("text").asText();
                }
                if ("refusal".equals(tipo)) {
                    throw new IllegalStateException("A OpenAI se recusou a ler o arquivo: " + contentItem.path("refusal").asText());
                }
            }
        }

        throw new IllegalStateException("A resposta da OpenAI não retornou output_text.");
    }

    /** O laudo tem dados do produtor: não deixamos o PDF guardado na OpenAI depois da leitura. */
    private void apagarArquivo(String fileId) {
        try {
            restClient.delete().uri("/files/{id}", fileId).retrieve().toBodilessEntity();
        } catch (Exception e) {
            log.warn("Não foi possível apagar o arquivo {} da OpenAI: {}", fileId, e.getMessage());
        }
    }
}
