package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.AnaliseSoloChatGptResponseDTO;
import br.com.cultivaserra.dto.AnaliseSoloImportacaoResponseDTO;
import br.com.cultivaserra.dto.AnaliseSoloTabelaAnaliseQuimicaDTO;
import br.com.cultivaserra.dto.AnaliseSoloTabelaIdentificacaoDTO;
import br.com.cultivaserra.dto.AnaliseSoloTabelaIndicesDTO;
import br.com.cultivaserra.dto.AnaliseSoloChatGptTabelasDTO;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.TalhaoRepository;
import br.com.cultivaserra.util.NomeArquivoUtils;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class AnaliseSoloImportacaoService {

    private static final String MENSAGEM_ERRO_IMPORTACAO = "Não foi possível importar a análise de solo.";

    private final TalhaoRepository talhaoRepository;
    private final AnaliseSoloRepository analiseSoloRepository;
    private final PropriedadeService propriedadeService;
    private final UsuarioService usuarioService;
    private final OpenAiAnaliseSoloService openAiAnaliseSoloService;
    private final ObjectMapper objectMapper;

    public AnaliseSoloImportacaoResponseDTO importar(Long propriedadeId, Long talhaoId, MultipartFile arquivo) {
        validarArquivoPdf(arquivo);

        Usuario usuario = usuarioService.getUsuarioAutenticado();
        Propriedade propriedade = propriedadeService.obterEntidadeDoUsuario(propriedadeId);
        Talhao talhao = talhaoRepository.findById(talhaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Talhão não encontrado."));

        if (!talhao.getPropriedade().getId().equals(propriedade.getId())) {
            throw new RegraNegocioException("O talhão informado não pertence à propriedade informada.");
        }

        String json = openAiAnaliseSoloService.extrairJsonDoPdf(arquivo, talhao.getNome());
        AnaliseSoloChatGptResponseDTO dadosExtraidos = converterJson(json);
        validarDataAnalise(dadosExtraidos.data());

        AnaliseSolo nova = criarAnalise(talhao, dadosExtraidos);
        List<String> avisos = new ArrayList<>(LeituraLaudoValidador.revisar(nova));
        if (dadosExtraidos.totalAmostras() != null && dadosExtraidos.totalAmostras() > 1) {
            String amostra = nova.getReferenciaCliente() == null ? "a primeira amostra" : "a amostra \"" + nova.getReferenciaCliente() + "\"";
            avisos.add(0, "O laudo tem " + dadosExtraidos.totalAmostras() + " amostras e usamos " + amostra
                    + ". Se não for a deste talhão, troque os números pelos da amostra certa.");
        }
        AnaliseSolo analise = analiseSoloRepository.saveAndFlush(nova);
        CaminhoArquivo caminhoArquivo = montarCaminhoArquivo(usuario, propriedade, talhao, dadosExtraidos.data());

        try {
            Files.createDirectories(caminhoArquivo.diretorioFinal());
            Files.copy(arquivo.getInputStream(), caminhoArquivo.caminhoAbsoluto());
        } catch (IOException ex) {
            throw new RegraNegocioException("Os dados foram extraídos, mas não foi possível salvar o PDF no disco: " + ex.getMessage());
        }

        analise.setArquivoPdfCaminho(caminhoArquivo.caminhoRelativo());
        analise.setArquivoPdfNomeOriginal(limitar(arquivo.getOriginalFilename(), 255));
        analise.setArquivoPdfNomeSalvo(caminhoArquivo.nomeArquivo());
        analise.setArquivoLaudo(caminhoArquivo.caminhoRelativo());
        analiseSoloRepository.save(analise);

        return new AnaliseSoloImportacaoResponseDTO(
                "Análise de solo importada com sucesso.",
                analise.getId(),
                caminhoArquivo.caminhoRelativo(),
                avisos
        );
    }

    private void validarArquivoPdf(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("Arquivo PDF não informado ou vazio.");
        }

        String nomeOriginal = arquivo.getOriginalFilename();
        if (nomeOriginal == null || !nomeOriginal.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new RegraNegocioException("A extensão do arquivo deve ser .pdf.");
        }

        String contentType = arquivo.getContentType();
        if (contentType == null || !(contentType.equalsIgnoreCase("application/pdf") || contentType.equalsIgnoreCase("application/x-pdf"))) {
            throw new RegraNegocioException("O content-type do arquivo deve ser application/pdf.");
        }
    }

    private AnaliseSoloChatGptResponseDTO converterJson(String json) {
        try {
            return objectMapper.readValue(json, AnaliseSoloChatGptResponseDTO.class);
        } catch (JsonProcessingException ex) {
            throw new RegraNegocioException("A leitura do laudo voltou em um formato inesperado. Tente de novo.");
        }
    }

    private void validarDataAnalise(LocalDate data) {
        if (data == null) {
            throw new RegraNegocioException("A data da análise não foi encontrada ou é inválida.");
        }
    }

    private AnaliseSolo criarAnalise(Talhao talhao, AnaliseSoloChatGptResponseDTO dados) {
        AnaliseSoloChatGptTabelasDTO tabelas = dados.tabelas();
        AnaliseSoloTabelaIdentificacaoDTO identificacao = tabelas != null ? tabelas.identificacao() : null;
        AnaliseSoloTabelaAnaliseQuimicaDTO quimica = tabelas != null ? tabelas.analiseQuimica() : null;
        AnaliseSoloTabelaIndicesDTO indices = tabelas != null ? tabelas.indices() : null;

        return AnaliseSolo.builder()
                .talhao(talhao)
                .dataAnalise(dados.data())
                .registro(dados.registro())
                .cliente(dados.cliente())
                .propriedade(dados.propriedade())
                .municipio(dados.municipio())
                .valor(dados.valor())
                .referenciaLaboratorio(identificacao != null ? identificacao.referenciaLaboratorio() : null)
                .referenciaCliente(identificacao != null ? identificacao.referenciaCliente() : null)
                .ph(quimica != null ? quimica.ph() : null)
                .fosforo(quimica != null ? quimica.fosforo() : null)
                .potassio(quimica != null ? quimica.potassio() : null)
                .sodio(quimica != null ? quimica.sodio() : null)
                .calcio(quimica != null ? quimica.calcio() : null)
                .magnesio(quimica != null ? quimica.magnesio() : null)
                .aluminio(quimica != null ? quimica.aluminio() : null)
                .hAl(quimica != null ? quimica.hidrogenioAluminio() : null)
                .materiaOrganica(quimica != null ? quimica.materiaOrganica() : null)
                .enxofre(quimica != null ? quimica.enxofre() : null)
                .pRem(quimica != null ? quimica.pRem() : null)
                .textura(dados.textura())
                .profundidade(dados.profundidade())
                .somaBases(indices != null ? indices.somaBases() : null)
                .ctcEfetiva(indices != null ? indices.ctcEfetiva() : null)
                .ctcTotal(indices != null ? indices.ctcPotencial() : null)
                .saturacaoBases(indices != null ? indices.saturacaoBases() : null)
                .saturacaoAluminio(indices != null ? indices.saturacaoAluminio() : null)
                .dataImportacao(LocalDateTime.now())
                .build();
    }

    private CaminhoArquivo montarCaminhoArquivo(Usuario usuario, Propriedade propriedade, Talhao talhao, LocalDate dataAnalise) {
        String pastaUsuario = usuario.getId() + "_" + NomeArquivoUtils.normalizar(usuario.getNome());
        String nomeArquivoBase = propriedade.getId()
                + "_" + NomeArquivoUtils.normalizar(propriedade.getNome())
                + "_" + talhao.getId()
                + "_" + NomeArquivoUtils.normalizar(talhao.getNome())
                + "_" + dataAnalise;
        String nomeArquivo = nomeArquivoBase + ".pdf";

        Path raizUpload = Path.of(System.getProperty("user.home"), "upload");
        Path diretorioFinal = raizUpload.resolve(String.valueOf(dataAnalise.getYear())).resolve(pastaUsuario).normalize();
        Path caminhoAbsoluto = diretorioFinal.resolve(nomeArquivo).normalize();

        if (!caminhoAbsoluto.startsWith(raizUpload.normalize())) {
            throw new RegraNegocioException("Caminho de arquivo inválido.");
        }

        caminhoAbsoluto = resolverNomeDisponivel(caminhoAbsoluto);
        nomeArquivo = caminhoAbsoluto.getFileName().toString();
        String caminhoRelativo = raizUpload.normalize().relativize(caminhoAbsoluto).toString().replace('\\', '/');

        return new CaminhoArquivo(diretorioFinal, caminhoAbsoluto, nomeArquivo, caminhoRelativo);
    }

    private Path resolverNomeDisponivel(Path caminho) {
        if (!Files.exists(caminho)) {
            return caminho;
        }

        String nomeArquivo = caminho.getFileName().toString();
        String base = nomeArquivo.substring(0, nomeArquivo.length() - 4);
        Path diretorio = caminho.getParent();

        for (int indice = 1; indice < 1000; indice++) {
            Path candidato = diretorio.resolve(base + "_" + indice + ".pdf");
            if (!Files.exists(candidato)) {
                return candidato;
            }
        }

        throw new RegraNegocioException("Não foi possível gerar um nome disponível para o PDF.");
    }

    private String limitar(String valor, int tamanhoMaximo) {
        if (valor == null || valor.length() <= tamanhoMaximo) {
            return valor;
        }
        return valor.substring(0, tamanhoMaximo);
    }

    public String mensagemErroImportacao() {
        return MENSAGEM_ERRO_IMPORTACAO;
    }

    private record CaminhoArquivo(
            Path diretorioFinal,
            Path caminhoAbsoluto,
            String nomeArquivo,
            String caminhoRelativo
    ) {
    }
}
