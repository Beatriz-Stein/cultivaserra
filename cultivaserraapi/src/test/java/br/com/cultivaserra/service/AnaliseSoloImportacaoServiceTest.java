package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.enums.PerfilUsuario;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.TalhaoRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockMultipartFile;

@ExtendWith(MockitoExtension.class)
class AnaliseSoloImportacaoServiceTest {

    @TempDir
    Path tempDir;

    @Mock
    private TalhaoRepository talhaoRepository;

    @Mock
    private AnaliseSoloRepository analiseSoloRepository;

    @Mock
    private PropriedadeService propriedadeService;

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private OpenAiAnaliseSoloService openAiAnaliseSoloService;

    private AnaliseSoloImportacaoService service;
    private String userHomeOriginal;

    @BeforeEach
    void setUp() {
        userHomeOriginal = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());
        ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());
        service = new AnaliseSoloImportacaoService(
                talhaoRepository,
                analiseSoloRepository,
                propriedadeService,
                usuarioService,
                openAiAnaliseSoloService,
                objectMapper
        );
    }

    @AfterEach
    void tearDown() {
        System.setProperty("user.home", userHomeOriginal);
    }

    @Test
    void deveImportarPdfValidoSalvarAnaliseEPdfNoCaminhoCorreto() throws Exception {
        Usuario usuario = usuario();
        Propriedade propriedade = propriedade(usuario);
        Talhao talhao = talhao(propriedade);
        MockMultipartFile arquivo = pdfValido();

        when(usuarioService.getUsuarioAutenticado()).thenReturn(usuario);
        when(propriedadeService.obterEntidadeDoUsuario(1L)).thenReturn(propriedade);
        when(talhaoRepository.findById(3L)).thenReturn(Optional.of(talhao));
        when(openAiAnaliseSoloService.extrairJsonDoLaudo(eq(arquivo), anyString())).thenReturn(jsonValido());
        when(analiseSoloRepository.saveAndFlush(any(AnaliseSolo.class))).thenAnswer(invocation -> {
            AnaliseSolo analise = invocation.getArgument(0);
            analise.setId(10L);
            return analise;
        });
        when(analiseSoloRepository.save(any(AnaliseSolo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.importar(1L, 3L, arquivo);

        assertThat(response.analiseId()).isEqualTo(10L);
        assertThat(response.arquivo()).isEqualTo("2026/2_JOAO_ANTONIO_MULLER/1_SITIO_BOA_VISTA_3_TALHAO_CAFE_01_2026-04-20.pdf");
        assertThat(Files.exists(tempDir.resolve("upload").resolve(response.arquivo()))).isTrue();

        ArgumentCaptor<AnaliseSolo> captor = ArgumentCaptor.forClass(AnaliseSolo.class);
        verify(analiseSoloRepository).saveAndFlush(captor.capture());
        assertThat(captor.getValue().getDataAnalise()).hasToString("2026-04-20");
        assertThat(captor.getValue().getRegistro()).isEqualTo("3698");
        assertThat(captor.getValue().getPh()).isEqualByComparingTo("5.1");
    }

    @Test
    void deveAvisarQuandoOLaudoTemVariasAmostrasEDeixarEmBrancoValorImpossivel() throws Exception {
        prepararEntidades();
        MockMultipartFile arquivo = pdfValido();
        String json = jsonValido()
                .replace("\"amostras_no_laudo\": [\"Área 1\"]", "\"amostras_no_laudo\": [\"Área 1\", \"Área 2\", \"Área 3\"]")
                .replace("\"textura\": null", "\"textura\": \"Argilosa\"")
                .replace("\"profundidade\": null", "\"profundidade\": \"0 a 20 cm\"")
                .replace("\"unidade\":null,\"valor\":5.1", "\"unidade\":null,\"valor\":51")
                .replace("\"valor\":1.9}", "\"valor\":1.9}, "
                        + "{\"rotulo\":\"S - Enxofre\",\"unidade\":\"mg/dm³\",\"valor\":7}, "
                        + "{\"rotulo\":\"P-rem - Fósforo remanescente\",\"unidade\":\"mg/L\",\"valor\":28}");
        when(openAiAnaliseSoloService.extrairJsonDoLaudo(eq(arquivo), eq("Talhão Café 01"))).thenReturn(json);
        when(analiseSoloRepository.saveAndFlush(any(AnaliseSolo.class))).thenAnswer(invocation -> {
            AnaliseSolo analise = invocation.getArgument(0);
            analise.setId(11L);
            return analise;
        });
        when(analiseSoloRepository.save(any(AnaliseSolo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.importar(1L, 3L, arquivo);

        assertThat(response.avisos().getFirst()).contains("3 amostras").contains("Área 1");
        assertThat(response.avisos()).anyMatch(aviso -> aviso.startsWith("pH"));
        ArgumentCaptor<AnaliseSolo> captor = ArgumentCaptor.forClass(AnaliseSolo.class);
        verify(analiseSoloRepository).saveAndFlush(captor.capture());
        AnaliseSolo salva = captor.getValue();
        assertThat(salva.getPh()).isNull();
        assertThat(salva.getEnxofre()).isEqualByComparingTo("7");
        assertThat(salva.getPRem()).isEqualByComparingTo("28");
        assertThat(salva.getTextura()).isEqualTo("Argilosa");
        assertThat(salva.getProfundidade()).isEqualTo("0-20");
    }

    @Test
    void deveAvisarQuandoAsContasDoLaudoNaoFecham() throws Exception {
        prepararEntidades();
        MockMultipartFile arquivo = pdfValido();
        // Potássio no lugar do fósforo: o laudo informa soma de bases 2, mas Ca + Mg + K lidos somam bem mais.
        String json = jsonValido().replace("\"unidade\":\"mg/dm³\",\"valor\":73", "\"unidade\":\"mg/dm³\",\"valor\":680");
        when(openAiAnaliseSoloService.extrairJsonDoLaudo(eq(arquivo), anyString())).thenReturn(json);
        when(analiseSoloRepository.saveAndFlush(any(AnaliseSolo.class))).thenAnswer(invocation -> {
            AnaliseSolo analise = invocation.getArgument(0);
            analise.setId(13L);
            return analise;
        });
        when(analiseSoloRepository.save(any(AnaliseSolo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.importar(1L, 3L, arquivo);

        assertThat(response.avisos()).anyMatch(aviso -> aviso.startsWith("Confira o potássio") && aviso.contains("a soma de bases"));
    }

    @Test
    void deveAceitarFotoDoLaudoESalvarComExtensaoDeImagem() throws Exception {
        prepararEntidades();
        MockMultipartFile foto = new MockMultipartFile("arquivo", "laudo.jpg", "image/jpeg", new byte[] {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF});
        when(openAiAnaliseSoloService.extrairJsonDoLaudo(eq(foto), anyString())).thenReturn(jsonValido());
        when(analiseSoloRepository.saveAndFlush(any(AnaliseSolo.class))).thenAnswer(invocation -> {
            AnaliseSolo analise = invocation.getArgument(0);
            analise.setId(12L);
            return analise;
        });
        when(analiseSoloRepository.save(any(AnaliseSolo.class))).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.importar(1L, 3L, foto);

        assertThat(response.arquivo()).endsWith(".jpg");
        assertThat(Files.exists(tempDir.resolve("upload").resolve(response.arquivo()))).isTrue();
    }

    @Test
    void devePadronizarAProfundidadeLidaDoLaudo() {
        assertThat(AnaliseSoloImportacaoService.normalizarProfundidade("0 a 20 cm")).isEqualTo("0-20");
        assertThat(AnaliseSoloImportacaoService.normalizarProfundidade("20 - 40")).isEqualTo("20-40");
        assertThat(AnaliseSoloImportacaoService.normalizarProfundidade("0-20")).isEqualTo("0-20");
        assertThat(AnaliseSoloImportacaoService.normalizarProfundidade(null)).isNull();
    }

    @Test
    void deveRecusarArquivoVazio() {
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "analise.pdf", "application/pdf", new byte[0]);

        assertThatThrownBy(() -> service.importar(1L, 3L, arquivo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("vazio");
        verify(openAiAnaliseSoloService, never()).extrairJsonDoLaudo(any(), any());
    }

    @Test
    void deveRecusarArquivoNaoPdfPorExtensao() {
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "analise.txt", "application/pdf", "x".getBytes());

        assertThatThrownBy(() -> service.importar(1L, 3L, arquivo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage(AnaliseSoloImportacaoService.MENSAGEM_TIPO_INVALIDO);
    }

    @Test
    void deveRecusarArquivoNaoPdfPorContentType() {
        MockMultipartFile arquivo = new MockMultipartFile("arquivo", "analise.pdf", "text/plain", "x".getBytes());

        assertThatThrownBy(() -> service.importar(1L, 3L, arquivo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessage(AnaliseSoloImportacaoService.MENSAGEM_TIPO_INVALIDO);
    }

    @Test
    void deveRecusarJsonSemDataENaoSalvarArquivo() {
        prepararEntidades();
        MockMultipartFile arquivo = pdfValido();
        when(openAiAnaliseSoloService.extrairJsonDoLaudo(eq(arquivo), anyString())).thenReturn(jsonSemData());

        assertThatThrownBy(() -> service.importar(1L, 3L, arquivo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("data");

        verify(analiseSoloRepository, never()).saveAndFlush(any());
    }

    @Test
    void deveRecusarJsonInvalido() {
        prepararEntidades();
        MockMultipartFile arquivo = pdfValido();
        when(openAiAnaliseSoloService.extrairJsonDoLaudo(eq(arquivo), anyString())).thenReturn("{json invalido");

        assertThatThrownBy(() -> service.importar(1L, 3L, arquivo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("formato inesperado");
    }

    @Test
    void deveRecusarTalhaoInexistente() {
        Usuario usuario = usuario();
        Propriedade propriedade = propriedade(usuario);
        MockMultipartFile arquivo = pdfValido();

        when(usuarioService.getUsuarioAutenticado()).thenReturn(usuario);
        when(propriedadeService.obterEntidadeDoUsuario(1L)).thenReturn(propriedade);
        when(talhaoRepository.findById(3L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.importar(1L, 3L, arquivo))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Talhão");
    }

    @Test
    void deveRecusarPropriedadeInexistenteOuDeOutroUsuario() {
        MockMultipartFile arquivo = pdfValido();
        when(usuarioService.getUsuarioAutenticado()).thenReturn(usuario());
        when(propriedadeService.obterEntidadeDoUsuario(1L))
                .thenThrow(new RecursoNaoEncontradoException("Propriedade não encontrada."));

        assertThatThrownBy(() -> service.importar(1L, 3L, arquivo))
                .isInstanceOf(RecursoNaoEncontradoException.class)
                .hasMessageContaining("Propriedade");
    }

    @Test
    void deveRecusarTalhaoQueNaoPertenceAPropriedade() {
        Usuario usuario = usuario();
        Propriedade propriedade = propriedade(usuario);
        Propriedade outraPropriedade = Propriedade.builder().id(99L).usuario(usuario).nome("Outra").build();
        Talhao talhao = Talhao.builder().id(3L).propriedade(outraPropriedade).nome("Talhão Café 01").build();
        MockMultipartFile arquivo = pdfValido();

        when(usuarioService.getUsuarioAutenticado()).thenReturn(usuario);
        when(propriedadeService.obterEntidadeDoUsuario(1L)).thenReturn(propriedade);
        when(talhaoRepository.findById(3L)).thenReturn(Optional.of(talhao));

        assertThatThrownBy(() -> service.importar(1L, 3L, arquivo))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("não pertence");
    }

    private void prepararEntidades() {
        Usuario usuario = usuario();
        Propriedade propriedade = propriedade(usuario);
        Talhao talhao = talhao(propriedade);
        when(usuarioService.getUsuarioAutenticado()).thenReturn(usuario);
        when(propriedadeService.obterEntidadeDoUsuario(1L)).thenReturn(propriedade);
        when(talhaoRepository.findById(3L)).thenReturn(Optional.of(talhao));
    }

    private MockMultipartFile pdfValido() {
        return new MockMultipartFile("arquivo", "analise.pdf", "application/pdf", "%PDF-1.4".getBytes());
    }

    private Usuario usuario() {
        return Usuario.builder()
                .id(2L)
                .nome("João Antônio Müller")
                .email("joao@example.com")
                .perfil(PerfilUsuario.AGRICULTOR)
                .ativo(true)
                .build();
    }

    private Propriedade propriedade(Usuario usuario) {
        return Propriedade.builder()
                .id(1L)
                .usuario(usuario)
                .nome("Sítio Boa Vista")
                .build();
    }

    private Talhao talhao(Propriedade propriedade) {
        return Talhao.builder()
                .id(3L)
                .propriedade(propriedade)
                .nome("Talhão Café 01")
                .build();
    }

    private String jsonValido() {
        return """
        {
          "registro": "3698",
          "cliente": "Antonio Pedro Teixeira",
          "propriedade": "Rio Fundo",
          "municipio": "Guarapari",
          "data": "2026-04-20",
          "valor": 31.56,
          "amostra_usada": "Área 1",
          "amostras_no_laudo": ["Área 1"],
          "profundidade": null,
          "textura": null,
          "medidas": [
            {"rotulo":"pH em água","unidade":null,"valor":5.1},
            {"rotulo":"P - Fósforo - Extrator Mehlich-1","unidade":"mg/dm³","valor":8},
            {"rotulo":"K - Potássio - Extrator Mehlich-1","unidade":"mg/dm³","valor":73},
            {"rotulo":"Na - Sódio - Extrator Mehlich-1","unidade":"mg/dm³","valor":15},
            {"rotulo":"Ca - Cálcio - Extrator KCL - mol/L","unidade":"cmolc/dm³","valor":1.2},
            {"rotulo":"Mg - Magnésio - Extrator KCL - mol/L","unidade":"cmolc/dm³","valor":0.6},
            {"rotulo":"Al - Alumínio - Extrator KCL - mol/L","unidade":"cmolc/dm³","valor":1.1},
            {"rotulo":"H + Al - SMP","unidade":"cmolc/dm³","valor":5.1},
            {"rotulo":"MO - Matéria Orgânica","unidade":"dag/kg","valor":1.9},
            {"rotulo":"SB - Soma de bases trocáveis","unidade":"cmolc/dm³","valor":2},
            {"rotulo":"t - Capacidade de troca catiônica efetiva","unidade":"cmolc/dm³","valor":3},
            {"rotulo":"T - Capacidade de troca catiônica a pH 7 (C.T.C.)","unidade":"cmolc/dm³","valor":7.1},
            {"rotulo":"V - Índice de saturação em bases","unidade":"%","valor":28},
            {"rotulo":"m - Índice de saturação em alumínio","unidade":"%","valor":36}
          ]
        }
        """;
    }

    private String jsonSemData() {
        return """
        {
          "registro": "3698",
          "data": null,
          "amostra_usada": null,
          "amostras_no_laudo": [],
          "medidas": []
        }
        """;
    }
}
