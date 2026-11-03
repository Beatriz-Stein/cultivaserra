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
    private final Cultura cobertura = cultura(7L, "Adubação verde", "Diversas");

    @BeforeEach
    void setUp() {
        FertilidadeSoloService fertilidade = new FertilidadeSoloService(analiseSoloRepository, talhaoService, plantioRepository);
        service = new SugestaoPlantioService(talhaoService, culturaRepository, analiseSoloRepository, plantioRepository, fertilidade);
        when(culturaRepository.findAll()).thenReturn(List.of(cafe, feijao, tomate, cobertura));
    }

    @Test
    void deveIndicarCafeArabicaEmAltitudeElevada() {
        preparar(talhao("900", null, "Gotejamento"), null, List.of());

        Sugestao sugestaoCafe = sugestao(service.sugerir(1L), "Café arábica");

        assertThat(sugestaoCafe.pontosPositivos()).anyMatch(texto -> texto.contains("ótima para café arábica"));
        assertThat(sugestaoCafe.nivel()).isIn("Muito indicada", "Indicada");
    }

    @Test
    void naoDeveIndicarCafeArabicaEmBaixaAltitude() {
        preparar(talhao("300", null, "Gotejamento"), null, List.of());

        Sugestao sugestaoCafe = sugestao(service.sugerir(1L), "Café arábica");

        assertThat(sugestaoCafe.cuidados()).anyMatch(texto -> texto.contains("conilon"));
        assertThat(sugestaoCafe.pontuacao()).isLessThan(40);
    }

    @Test
    void devePenalizarRepeticaoEValorizarRotacaoComFeijao() {
        Talhao talhao = talhao("800", null, "Gotejamento");
        Plantio tomateAnterior = Plantio.builder()
                .id(9L).talhao(talhao).cultura(tomate)
                .dataInicio(LocalDate.now().minusDays(200)).dataFim(LocalDate.now().minusDays(60))
                .status(StatusPlantioEnum.COLHIDO).build();
        preparar(talhao, null, List.of(tomateAnterior));

        SugestaoPlantioResponseDTO resposta = service.sugerir(1L);

        assertThat(sugestao(resposta, "Tomate").cuidados()).anyMatch(texto -> texto.contains("favorece pragas"));
        assertThat(sugestao(resposta, "Feijão").pontosPositivos()).anyMatch(texto -> texto.contains("devolve nitrogênio"));
        assertThat(sugestao(resposta, "Feijão").pontuacao()).isGreaterThan(sugestao(resposta, "Tomate").pontuacao());
        assertThat(resposta.ultimaCultura()).isEqualTo("Tomate");
    }

    @Test
    void deveOrientarCalagemEPriorizarCoberturaEmSoloPobreEInclinado() {
        Talhao talhao = talhao("800", new BigDecimal("30"), "Sequeiro");
        AnaliseSolo acido = AnaliseSolo.builder()
                .id(5L).talhao(talhao).dataAnalise(LocalDate.now().minusMonths(2))
                .ph(new BigDecimal("4.8")).calcio(new BigDecimal("1.0")).magnesio(new BigDecimal("0.3"))
                .potassio(new BigDecimal("40")).hAl(new BigDecimal("6.0")).aluminio(new BigDecimal("1.0"))
                .materiaOrganica(new BigDecimal("1.0")).fosforo(new BigDecimal("4")).build();
        preparar(talhao, acido, List.of());

        SugestaoPlantioResponseDTO resposta = service.sugerir(1L);

        assertThat(resposta.situacaoSolo()).contains("ácido");
        assertThat(resposta.preparoSolo()).anyMatch(texto -> texto.contains("calcário"));
        assertThat(resposta.sugestoes().getFirst().culturaNome()).isEqualTo("Adubação verde");
        assertThat(sugestao(resposta, "Tomate").cuidados()).anyMatch(texto -> texto.contains("irrigação"));
    }

    @Test
    void deveConsiderarAltitudeParaBananaEPimentaDoReino() {
        Cultura banana = cultura(8L, "Banana-prata", "Musaceae");
        Cultura pimenta = cultura(13L, "Pimenta-do-reino", "Piperaceae");
        when(culturaRepository.findAll()).thenReturn(List.of(banana, pimenta));

        preparar(talhao("1100", null, "Sequeiro"), null, List.of());
        SugestaoPlantioResponseDTO serraAlta = service.sugerir(1L);

        assertThat(sugestao(serraAlta, "Banana-prata").cuidados()).anyMatch(texto -> texto.contains("geada"));
        assertThat(sugestao(serraAlta, "Pimenta-do-reino").cuidados()).anyMatch(texto -> texto.contains("precisa de calor"));

        preparar(talhao("300", null, "Sequeiro"), null, List.of());
        SugestaoPlantioResponseDTO baixada = service.sugerir(1L);

        assertThat(sugestao(baixada, "Banana-prata").pontuacao()).isGreaterThan(sugestao(serraAlta, "Banana-prata").pontuacao());
        assertThat(sugestao(baixada, "Pimenta-do-reino").pontosPositivos()).anyMatch(texto -> texto.contains("calor"));
    }

    @Test
    void deveEvitarRepetirBananaDeOutraVariedadeNoMesmoTalhao() {
        Cultura prata = cultura(8L, "Banana-prata", "Musaceae");
        Cultura nanica = cultura(9L, "Banana-nanica", "Musaceae");
        Cultura gengibre = cultura(12L, "Gengibre", "Zingiberaceae");
        when(culturaRepository.findAll()).thenReturn(List.of(nanica, gengibre));
        Talhao talhao = talhao("600", null, "Sequeiro");
        Plantio prataAnterior = Plantio.builder()
                .id(9L).talhao(talhao).cultura(prata)
                .dataInicio(LocalDate.now().minusDays(500)).dataFim(LocalDate.now().minusDays(30))
                .status(StatusPlantioEnum.COLHIDO).build();
        preparar(talhao, null, List.of(prataAnterior));

        SugestaoPlantioResponseDTO resposta = service.sugerir(1L);

        assertThat(sugestao(resposta, "Banana-nanica").cuidados()).anyMatch(texto -> texto.contains("mesma família"));
        assertThat(sugestao(resposta, "Gengibre").pontosPositivos()).anyMatch(texto -> texto.contains("região serrana"));
    }

    private void preparar(Talhao talhao, AnaliseSolo analise, List<Plantio> plantios) {
        when(talhaoService.obterEntidadeDoUsuario(1L)).thenReturn(talhao);
        when(analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(1L)).thenReturn(analise == null ? List.of() : List.of(analise));
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(1L)).thenReturn(plantios);
    }

    private Talhao talhao(String altitude, BigDecimal declividade, String irrigacao) {
        Propriedade propriedade = Propriedade.builder()
                .id(10L).nome("Sítio Boa Vista")
                .municipio(Municipio.builder().id(3L).nome("Venda Nova do Imigrante").build())
                .build();
        return Talhao.builder()
                .id(1L).nome("Talhão 1").propriedade(propriedade)
                .altitude(new BigDecimal(altitude)).declividade(declividade)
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
