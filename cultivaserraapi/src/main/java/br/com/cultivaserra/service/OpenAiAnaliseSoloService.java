package br.com.cultivaserra.service;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import br.com.cultivaserra.config.OpenAiProperties;
import br.com.cultivaserra.ia_prompt.AnaliseSoloPrompt;

import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.multipart.MultipartFile;

@Service
public class OpenAiAnaliseSoloService {

    private final RestClient restClient;
    private final OpenAiProperties properties;
    private final ObjectMapper objectMapper;

    public OpenAiAnaliseSoloService(OpenAiProperties properties, ObjectMapper objectMapper) {
        this.properties = properties;
        this.objectMapper = objectMapper;

        this.restClient = RestClient.builder()
                .baseUrl(properties.baseUrl())
                .defaultHeader("Authorization", "Bearer " + properties.apiKey())
                .build();
    }

    public String extrairJsonDoPdf(MultipartFile pdf) {
        try {
            String fileId = enviarArquivo(pdf);
            return enviarPrompt(fileId);
        } catch (Exception e) {
            throw new RuntimeException("Erro ao extrair dados da análise de solo com ChatGPT.", e);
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

    private String enviarPrompt(String fileId) throws Exception {
        String requestBody = """
        {
          "model": "%s",
          "input": [
            {
              "role": "user",
              "content": [
                {
                  "type": "input_text",
                  "text": %s
                },
                {
                  "type": "input_file",
                  "file_id": "%s"
                }
              ]
            }
          ],
          "temperature": 0
        }
        """.formatted(
                properties.model(),
                objectMapper.writeValueAsString(AnaliseSoloPrompt.gerarPrompt()),
                fileId
        );

        String response = restClient.post()
                .uri("/responses")
                .contentType(MediaType.APPLICATION_JSON)
                .body(requestBody)
                .retrieve()
                .body(String.class);

        return extrairTextoDaResposta(response);
    }

    private String extrairTextoDaResposta(String response) throws Exception {
        JsonNode root = objectMapper.readTree(response);

        JsonNode output = root.path("output");

        for (JsonNode item : output) {
            JsonNode content = item.path("content");

            for (JsonNode contentItem : content) {
                if ("output_text".equals(contentItem.path("type").asText())) {
                    return contentItem.path("text").asText();
                }
            }
        }

        throw new IllegalStateException("A resposta da OpenAI não retornou output_text.");
    }
}