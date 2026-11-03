package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.dto.DashboardResponseDTO;
import br.com.cultivaserra.dto.DashboardResponseDTO.Alerta;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.enums.RiscoDeErosaoEnum;
import br.com.cultivaserra.enums.StatusPlantioEnum;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import br.com.cultivaserra.repository.PropriedadeRepository;
import br.com.cultivaserra.repository.RecomendacaoRotacaoRepository;
import br.com.cultivaserra.repository.TalhaoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DashboardServiceTest {

    @Mock
    private UsuarioService usuarioService;

    @Mock
    private PropriedadeRepository propriedadeRepository;

    @Mock
    private TalhaoRepository talhaoRepository;

    @Mock
    private AnaliseSoloRepository analiseSoloRepository;

    @Mock
    private RecomendacaoRotacaoRepository recomendacaoRotacaoRepository;

    @Mock
    private PlantioRepository plantioRepository;

    @Mock
    private TalhaoService talhaoService;

    private DashboardService service;

    private final Propriedade propriedade = Propriedade.builder().id(10L).nome("Sítio Boa Vista").build();

    @BeforeEach
    void setUp() {
        FertilidadeSoloService fertilidadeSoloService = new FertilidadeSoloService(analiseSoloRepository, talhaoService, plantioRepository);
        service = new DashboardService(
                usuarioService,
                propriedadeRepository,
                talhaoRepository,
                analiseSoloRepository,
                recomendacaoRotacaoRepository,
                plantioRepository,
                fertilidadeSoloService
        );
        when(usuarioService.getUsuarioAutenticado()).thenReturn(Usuario.builder().id(1L).build());
        when(recomendacaoRotacaoRepository.findByUsuarioIdOrderByDataGeracaoDesc(1L)).thenReturn(List.of());
        when(plantioRepository.findByTalhaoPropriedadeUsuarioIdOrderByDataInicioDesc(1L)).thenReturn(List.of());
    }

    @Test
    void deveRetornarDashboardVazioQuandoUsuarioNaoTemPropriedades() {
        when(propriedadeRepository.findByUsuarioId(1L)).thenReturn(List.of());

        DashboardResponseDTO dashboard = service.obter();

        assertThat(dashboard.totalPropriedades()).isZero();
        assertThat(dashboard.totalTalhoes()).isZero();
        assertThat(dashboard.alertas()).isEmpty();
        assertThat(dashboard.ultimaAnalise()).isNull();
    }

    @Test
    void deveAlertarTalhaoSemAnaliseDeSolo() {
        Talhao talhao = talhao(1L, "Talhão 1", RiscoDeErosaoEnum.BAIXO);
        prepararTalhoes(talhao);
        when(analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(1L)).thenReturn(List.of());

        DashboardResponseDTO dashboard = service.obter();

        assertThat(dashboard.talhoesSemAnalise()).isEqualTo(1);
        assertThat(dashboard.alertas()).extracting(Alerta::tipo).containsExactly("SEM_ANALISE");
        assertThat(dashboard.talhoes().getFirst().situacao()).isEqualTo("SEM_ANALISE");
    }

    @Test
    void deveAlertarCalagemComPrioridadeAltaQuandoSoloEstaAcido() {
        Talhao talhao = talhao(1L, "Talhão 2", RiscoDeErosaoEnum.ALTO);
        prepararTalhoes(talhao);
        AnaliseSolo analise = analise(talhao, "5.0", "1.5", "0.5", "0.8", "5.0");
        when(analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(1L)).thenReturn(List.of(analise));

        DashboardResponseDTO dashboard = service.obter();

        assertThat(dashboard.alertas()).extracting(Alerta::tipo).contains("CALAGEM", "ALUMINIO", "EROSAO");
        assertThat(dashboard.alertas().getFirst().severidade()).isEqualTo("ALTA");
        assertThat(dashboard.talhoes().getFirst().situacao()).isEqualTo("ATENCAO");
    }

    @Test
    void deveMarcarTalhaoComoEmDiaQuandoSoloEstaEquilibrado() {
        Talhao talhao = talhao(1L, "Talhão 3", RiscoDeErosaoEnum.BAIXO);
        prepararTalhoes(talhao);
        AnaliseSolo analise = analise(talhao, "6.2", "4.0", "1.5", "0.0", "2.0");
        when(analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(1L)).thenReturn(List.of(analise));

        DashboardResponseDTO dashboard = service.obter();

        assertThat(dashboard.alertas()).isEmpty();
        assertThat(dashboard.talhoes().getFirst().situacao()).isEqualTo("OK");
        assertThat(dashboard.ultimaAnalise().talhaoNome()).isEqualTo("Talhão 3");
    }

    @Test
    void deveListarProximasColheitasEAlertarColheitaAtrasada() {
        Talhao talhao = talhao(1L, "Talhão 1", RiscoDeErosaoEnum.BAIXO);
        prepararTalhoes(talhao);
        when(analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(1L))
                .thenReturn(List.of(analise(talhao, "6.2", "4.0", "1.5", "0.0", "2.0")));
        Plantio emBreve = plantio(1L, talhao, "Alface", LocalDate.now().minusDays(50), LocalDate.now().plusDays(10));
        Plantio atrasado = plantio(2L, talhao, "Tomate", LocalDate.now().minusDays(130), LocalDate.now().minusDays(5));
        when(plantioRepository.findByTalhaoPropriedadeUsuarioIdOrderByDataInicioDesc(1L)).thenReturn(List.of(emBreve, atrasado));

        DashboardResponseDTO dashboard = service.obter();

        assertThat(dashboard.totalPlantiosAtivos()).isEqualTo(2);
        assertThat(dashboard.proximasColheitas()).extracting(DashboardResponseDTO.ProximaColheita::culturaNome).containsExactly("Alface");
        assertThat(dashboard.alertas()).extracting(Alerta::tipo).containsExactly("COLHEITA_ATRASADA");
        assertThat(dashboard.alertas().getFirst().plantioId()).isEqualTo(2L);
    }

    private Plantio plantio(Long id, Talhao talhao, String cultura, LocalDate inicio, LocalDate previsao) {
        return Plantio.builder()
                .id(id)
                .talhao(talhao)
                .cultura(Cultura.builder().id(id).nome(cultura).build())
                .dataInicio(inicio)
                .dataPrevisaoColheita(previsao)
                .status(StatusPlantioEnum.EM_ANDAMENTO)
                .build();
    }

    private void prepararTalhoes(Talhao... talhoes) {
        when(propriedadeRepository.findByUsuarioId(1L)).thenReturn(List.of(propriedade));
        when(talhaoRepository.findByPropriedadeIdIn(anyCollection())).thenReturn(List.of(talhoes));
    }

    private Talhao talhao(Long id, String nome, RiscoDeErosaoEnum riscoErosao) {
        return Talhao.builder()
                .id(id)
                .nome(nome)
                .area(new BigDecimal("1.5"))
                .riscoErosao(riscoErosao)
                .propriedade(propriedade)
                .build();
    }

    private AnaliseSolo analise(Talhao talhao, String ph, String calcio, String magnesio, String aluminio, String hAl) {
        return AnaliseSolo.builder()
                .id(100L)
                .talhao(talhao)
                .dataAnalise(LocalDate.now().minusMonths(3))
                .ph(new BigDecimal(ph))
                .calcio(new BigDecimal(calcio))
                .magnesio(new BigDecimal(magnesio))
                .potassio(new BigDecimal("120"))
                .aluminio(new BigDecimal(aluminio))
                .hAl(new BigDecimal(hAl))
                .build();
    }
}
