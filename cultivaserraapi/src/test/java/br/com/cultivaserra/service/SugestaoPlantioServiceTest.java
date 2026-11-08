package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.dto.SugestaoPlantioResponseDTO;
import br.com.cultivaserra.dto.SugestaoPlantioResponseDTO.Sugestao;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.Municipio;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.entity.TipoIrrigacao;
import br.com.cultivaserra.enums.StatusPlantioEnum;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.CulturaRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SugestaoPlantioServiceTest {

    @Mock
    private TalhaoService talhaoService;

    @Mock
    private CulturaRepository culturaRepository;

    @Mock
    private AnaliseSoloRepository analiseSoloRepository;

    @Mock
    private PlantioRepository plantioRepository;

    private SugestaoPlantioService service;

    private final Cultura cafe = cultura(1L, "Café arábica", "Rubiaceae");
    private final Cultura feijao = cultura(3L, "Feijão", "Fabaceae");
    private final Cultura tomate = cultura(4L, "Tomate", "Solanaceae");

    @BeforeEach
    void setUp() {
        FertilidadeSoloService fertilidade = new FertilidadeSoloService(analiseSoloRepository, talhaoService, plantioRepository);
        service = new SugestaoPlantioService(talhaoService, culturaRepository, analiseSoloRepository, plantioRepository, fertilidade);
        when(culturaRepository.findAll()).thenReturn(List.of(cafe, feijao, tomate));
    }

    @Test
    void rotacaoEvitaMesmaCulturaEMesmaFamiliaEValorizaGraminea() {
        Cultura milho = cultura(2L, "Milho", "Poaceae");
        Cultura pimentao = cultura(5L, "Pimentão", "Solanaceae");
        when(culturaRepository.findAll()).thenReturn(List.of(milho, feijao, tomate, pimentao));
        Talhao talhao = talhao(null, "Gotejamento");
        Plantio tomateAnterior = Plantio.builder()
                .id(9L).talhao(talhao).cultura(tomate)
                .dataInicio(LocalDate.now().minusDays(200)).dataFim(LocalDate.now().minusDays(60))
                .status(StatusPlantioEnum.COLHIDO).build();
        preparar(talhao, null, List.of(tomateAnterior));

        SugestaoPlantioResponseDTO resposta = service.sugerir(1L);

        assertThat(resposta.situacaoSolo()).isEqualTo("Sem análise de solo");
        assertThat(sugestao(resposta, "Tomate").cuidados()).anyMatch(texto -> texto.contains("Repetir"));
        assertThat(sugestao(resposta, "Pimentão").cuidados()).anyMatch(texto -> texto.contains("mesma família"));
        assertThat(sugestao(resposta, "Milho").pontosPositivos()).anyMatch(texto -> texto.contains("Embrapa"));
        assertThat(resposta.sugestoes()).extracting(Sugestao::culturaNome).containsExactly("Milho", "Feijão", "Pimentão", "Tomate");
        assertThat(resposta.ultimaCultura()).isEqualTo("Tomate");
    }

    @Test
    void talhaoComCafeEBananaJuntosTemUmaListaParaCadaCultura() {
        Cultura milho = cultura(2L, "Milho", "Poaceae");
        Cultura nanica = cultura(9L, "Banana-nanica", "Musaceae");
        Cultura prata = cultura(8L, "Banana-prata", "Musaceae");
        when(culturaRepository.findAll()).thenReturn(List.of(milho, feijao, prata));
        Talhao talhao = talhao(null, "Sequeiro");
        Plantio cafeAtual = Plantio.builder().id(20L).talhao(talhao).cultura(cafe)
                .dataInicio(LocalDate.now().minusDays(100)).status(StatusPlantioEnum.EM_ANDAMENTO).build();
        Plantio bananaAtual = Plantio.builder().id(21L).talhao(talhao).cultura(nanica)
                .dataInicio(LocalDate.now().minusDays(200)).status(StatusPlantioEnum.EM_ANDAMENTO).build();
        preparar(talhao, null, List.of(cafeAtual, bananaAtual));

        SugestaoPlantioResponseDTO resposta = service.sugerir(1L);

        assertThat(resposta.porCultura()).extracting(SugestaoPlantioResponseDTO.GrupoSugestao::culturaAnterior)
                .containsExactly("Café arábica", "Banana-nanica");
        assertThat(resposta.culturaEmAndamento()).isEqualTo("Café arábica e Banana-nanica");
        // Banana-prata é perene: não entra na rotação; o milho sobe nas duas listas por ser gramínea.
        assertThat(resposta.porCultura()).allMatch(grupo -> grupo.sugestoes().getFirst().culturaNome().equals("Milho"));
        assertThat(resposta.porCultura().get(1).sugestoes().stream().filter(s -> s.culturaNome().equals("Feijão")).findFirst().orElseThrow()
                .pontosPositivos()).anyMatch(texto -> texto.contains("Banana-nanica"));
    }

    @Test
    void soloAcidoFavoreceQuemPedeMenosSaturacaoPorBasesDoManual() {
        Talhao talhao = talhao(new BigDecimal("30"), "Sequeiro");
        AnaliseSolo acido = AnaliseSolo.builder()
                .id(5L).talhao(talhao).dataAnalise(LocalDate.now().minusMonths(2))
                .ph(new BigDecimal("4.8")).calcio(new BigDecimal("1.0")).magnesio(new BigDecimal("0.3"))
                .potassio(new BigDecimal("40")).hAl(new BigDecimal("6.0")).aluminio(new BigDecimal("1.2"))
                .materiaOrganica(new BigDecimal("1.0")).fosforo(new BigDecimal("4")).build();
        preparar(talhao, acido, List.of());

        SugestaoPlantioResponseDTO resposta = service.sugerir(1L);

        assertThat(resposta.situacaoSolo()).contains("ácido");
        assertThat(resposta.preparoSolo()).anyMatch(texto -> texto.contains("calcário"))
                .anyMatch(texto -> texto.contains("alumínio")).anyMatch(texto -> texto.contains("matéria orgânica"));
        // Café pede V de 60% e tomate 70% (Manual): no solo ácido o café fica à frente.
        assertThat(sugestao(resposta, "Café arábica").pontuacao()).isGreaterThan(sugestao(resposta, "Tomate").pontuacao());
        assertThat(sugestao(resposta, "Tomate").cuidados()).anyMatch(texto -> texto.contains("70%"));
    }

    @Test
    void bananaDepoisDeBananaAvisaMesmaFamiliaESemRegrasSemReferencia() {
        Cultura prata = cultura(8L, "Banana-prata", "Musaceae");
        Cultura nanica = cultura(9L, "Banana-nanica", "Musaceae");
        when(culturaRepository.findAll()).thenReturn(List.of(nanica));
        Talhao talhao = talhao(new BigDecimal("40"), "Sequeiro");
        Plantio prataAnterior = Plantio.builder()
                .id(9L).talhao(talhao).cultura(prata)
                .dataInicio(LocalDate.now().minusDays(500)).dataFim(LocalDate.now().minusDays(30))
                .status(StatusPlantioEnum.COLHIDO).build();
        preparar(talhao, null, List.of(prataAnterior));

        Sugestao nanicaSugerida = sugestao(service.sugerir(1L), "Banana-nanica");

        assertThat(nanicaSugerida.cuidados()).anyMatch(texto -> texto.contains("mesma família")).noneMatch(texto -> texto.contains("inclinado"));
        assertThat(nanicaSugerida.nivel()).isEqualTo("Possível com cuidados");
        assertThat(nanicaSugerida.pontosPositivos()).isEmpty();
    }

    private void preparar(Talhao talhao, AnaliseSolo analise, List<Plantio> plantios) {
        when(talhaoService.obterEntidadeDoUsuario(1L)).thenReturn(talhao);
        when(analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(1L)).thenReturn(analise == null ? List.of() : List.of(analise));
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(1L)).thenReturn(plantios);
    }

    private Talhao talhao(BigDecimal declividade, String irrigacao) {
        Propriedade propriedade = Propriedade.builder()
                .id(10L).nome("Sítio Boa Vista")
                .municipio(Municipio.builder().id(3L).nome("Venda Nova do Imigrante").build())
                .build();
        return Talhao.builder()
                .id(1L).nome("Talhão 1").propriedade(propriedade)
                .declividade(declividade)
                .tipoIrrigacao(TipoIrrigacao.builder().id(1L).nome(irrigacao).build())
                .build();
    }

    private static Cultura cultura(Long id, String nome, String familia) {
        return Cultura.builder().id(id).nome(nome).familiaBotanica(familia).cicloDias(100).build();
    }

    private static Sugestao sugestao(SugestaoPlantioResponseDTO resposta, String nome) {
        return resposta.sugestoes().stream().filter(s -> s.culturaNome().equals(nome)).findFirst().orElseThrow();
    }
}
