package br.com.cultivaserra.service;

import br.com.cultivaserra.config.OpenAiProperties;
import br.com.cultivaserra.ia_prompt.AnaliseSoloPrompt;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.multipart.MultipartFile;

/** Lê o laudo (PDF ou foto) com a OpenAI e devolve os valores no formato de {@link AnaliseSoloPrompt#esquemaResposta()}. */
@Slf4j
@Service
public class OpenAiAnaliseSoloService {

    private static final int MAXIMO_PAGINAS = 3;
    private static final float DPI_PAGINA = 200;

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
                .defaultHeader("Authorization", "Bearer " + chaveLimpa(properties.apiKey()))
                .build();
    }

    /**
     * Chave colada no painel da hospedagem pode vir com espaço ou quebra de linha (aconteceu com a senha do banco no
     * Render); com isso o cabeçalho fica inválido e toda leitura de laudo falha. Uma chave nunca tem espaços.
     */
    static String chaveLimpa(String chave) {
        return chave == null ? "" : chave.replaceAll("\\s", "");
    }

    /**
     * Antes o motivo da falha era descartado e só aparecia "Erro ao extrair dados": não dava para saber se era chave
     * inválida, falta de crédito ou modelo indisponível. Agora o motivo vai para o log e para a mensagem.
     */
    private RuntimeException falhaOpenAi(Exception e) {
        Throwable causa = e;
        while (causa != null && !(causa instanceof RestClientResponseException)) {
            causa = causa.getCause();
        }
        if (causa instanceof RestClientResponseException resposta) {
            int status = resposta.getStatusCode().value();
            String corpo = resposta.getResponseBodyAsString();
            log.error("A OpenAI recusou a leitura do laudo (HTTP {}): {}", status, corpo.length() > 500 ? corpo.substring(0, 500) : corpo);
            String motivo = switch (status) {
                case 401 -> "A chave da OpenAI configurada no servidor é inválida ou foi revogada.";
                case 429 -> "A conta da OpenAI está sem créditos ou passou do limite de uso.";
                case 403, 404 -> "O modelo de IA configurado não está disponível para esta chave da OpenAI.";
                default -> "A OpenAI não conseguiu ler o laudo (erro " + status + "). Tente de novo em instantes.";
            };
            return new RuntimeException(motivo, e);
        }
        log.error("Falha ao ler o laudo com a OpenAI", e);
        return new RuntimeException("Erro ao extrair dados da análise de solo com a OpenAI.", e);
    }

    public String extrairJsonDoLaudo(MultipartFile laudo) {
        String contentType = String.valueOf(laudo.getContentType());
        if (contentType.startsWith("image/")) {
            // Foto do laudo de papel: vai direto na mensagem, sem ficar guardada na OpenAI.
            try {
                String dataUrl = "data:" + contentType + ";base64," + Base64.getEncoder().encodeToString(laudo.getBytes());
                return enviarRequisicao(montarRequisicaoComImagem(dataUrl));
            } catch (Exception e) {
                throw falhaOpenAi(e);
            }
        }

        String fileId = null;
        try {
            List<String> paginas = paginasComoImagem(laudo.getBytes());
            fileId = enviarArquivo(laudo);
            return enviarRequisicao(montarRequisicao(fileId, paginas));
        } catch (Exception e) {
            throw falhaOpenAi(e);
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

    private String enviarRequisicao(ObjectNode requisicao) throws Exception {
        String response = restClient.post()
                .uri("/responses")
                .contentType(MediaType.APPLICATION_JSON)
                .body(objectMapper.writeValueAsString(requisicao))
                .retrieve()
                .body(String.class);

        return extrairTextoDaResposta(response);
    }

    /**
     * Corpo da chamada à Responses API para um PDF já enviado, com saída em JSON Schema estrito.
     * Vai o arquivo (a IA aproveita o texto de um PDF digital) e cada página como imagem nítida: com só o
     * arquivo, um PDF escaneado (foto dentro do PDF) chegava à IA em resolução baixa e ela errava de linha.
     */
    ObjectNode montarRequisicao(String fileId, List<String> paginas) {
        ObjectNode requisicao = requisicaoBase(properties.model());
        ArrayNode conteudo = (ArrayNode) requisicao.path("input").get(0).path("content");
        conteudo.addObject().put("type", "input_file").put("file_id", fileId);
        for (String pagina : paginas) {
            conteudo.addObject().put("type", "input_image").put("image_url", pagina).put("detail", "high");
        }
        return requisicao;
    }

    /** Páginas do PDF (até 3) em JPEG a 200 dpi. Se não der para desenhar o PDF, segue só com o arquivo. */
    static List<String> paginasComoImagem(byte[] pdf) {
        List<String> imagens = new ArrayList<>();
        try (PDDocument documento = Loader.loadPDF(pdf)) {
            PDFRenderer desenhista = new PDFRenderer(documento);
            int total = Math.min(documento.getNumberOfPages(), MAXIMO_PAGINAS);
            for (int pagina = 0; pagina < total; pagina++) {
                BufferedImage imagem = desenhista.renderImageWithDPI(pagina, DPI_PAGINA, ImageType.RGB);
                imagens.add("data:image/jpeg;base64," + Base64.getEncoder().encodeToString(emJpeg(imagem)));
            }
        } catch (Exception e) {
            log.warn("Não foi possível transformar o PDF do laudo em imagem; a leitura segue só com o arquivo: {}", e.getMessage());
            imagens.clear();
        }
        return imagens;
    }

    private static byte[] emJpeg(BufferedImage imagem) throws Exception {
        ImageWriter escritor = ImageIO.getImageWritersByFormatName("jpeg").next();
        ImageWriteParam parametros = escritor.getDefaultWriteParam();
        parametros.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
        parametros.setCompressionQuality(0.85f);
        ByteArrayOutputStream saida = new ByteArrayOutputStream();
        try (ImageOutputStream destino = ImageIO.createImageOutputStream(saida)) {
            escritor.setOutput(destino);
            escritor.write(null, new IIOImage(imagem, null, null), parametros);
        } finally {
            escritor.dispose();
        }
        return saida.toByteArray();
    }

    /** Mesma chamada para uma foto do laudo; "high" para a IA enxergar os números pequenos da tabela. */
    ObjectNode montarRequisicaoComImagem(String dataUrl) {
        ObjectNode requisicao = requisicaoBase(properties.modelImagem());
        ((ArrayNode) requisicao.path("input").get(0).path("content"))
                .addObject().put("type", "input_image").put("image_url", dataUrl).put("detail", "high");
        return requisicao;
    }

    private ObjectNode requisicaoBase(String modelo) {
        ObjectNode requisicao = objectMapper.createObjectNode();
        requisicao.put("model", modelo);
        if (aceitaTemperatura(modelo)) requisicao.put("temperature", 0);

        ObjectNode mensagem = requisicao.putArray("input").addObject();
        mensagem.put("role", "user");
        var conteudo = mensagem.putArray("content");
        conteudo.addObject().put("type", "input_text").put("text", AnaliseSoloPrompt.gerarPrompt());

        ObjectNode formato = requisicao.putObject("text").putObject("format");
        formato.put("type", "json_schema");
        formato.put("name", "laudo_analise_solo");
        formato.put("strict", true);
        formato.set("schema", AnaliseSoloPrompt.esquemaResposta());
        return requisicao;
    }

    /** Os modelos de raciocínio (família gpt-5, o3, o4) recusam o parâmetro temperature. */
    static boolean aceitaTemperatura(String modelo) {
        return modelo != null && !modelo.startsWith("gpt-5") && !modelo.matches("o\\d.*");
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
