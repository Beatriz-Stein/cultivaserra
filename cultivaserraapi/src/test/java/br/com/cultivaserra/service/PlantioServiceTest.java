package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.dto.PlantioEncerramentoRequest;
import br.com.cultivaserra.dto.PlantioOcorrenciaRequest;
import br.com.cultivaserra.dto.PlantioRequest;
import br.com.cultivaserra.dto.PlantioResponse;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.PlantioOcorrencia;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.enums.StatusPlantioEnum;
import br.com.cultivaserra.enums.TipoOcorrenciaPlantioEnum;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.repository.CulturaRepository;
import br.com.cultivaserra.repository.PlantioOcorrenciaRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class PlantioServiceTest {

    @Mock
    private PlantioRepository plantioRepository;

    @Mock
    private PlantioOcorrenciaRepository ocorrenciaRepository;

    @Mock
    private CulturaRepository culturaRepository;

    @Mock
    private TalhaoService talhaoService;

    @Mock
    private UsuarioService usuarioService;

    private PlantioService service;

    private final Talhao talhao = Talhao.builder()
            .id(1L)
            .nome("Talhão 1")
            .area(new BigDecimal("2.0"))
            .propriedade(Propriedade.builder().id(10L).nome("Sítio Boa Vista").build())
            .build();

    private final Cultura feijao = Cultura.builder().id(3L).nome("Feijão").cicloDias(95).build();

    @BeforeEach
    void setUp() {
        service = new PlantioService(plantioRepository, ocorrenciaRepository, culturaRepository, talhaoService, usuarioService);
    }

    @Test
    void deveCalcularPrevisaoDeColheitaPeloCicloDaCultura() {
        LocalDate inicio = LocalDate.now().minusDays(10);
        prepararCriacao();

        PlantioResponse resposta = service.criar(1L, new PlantioRequest(3L, inicio, null, new BigDecimal("1.5"), null, null));

        assertThat(resposta.dataPrevisaoColheita()).isEqualTo(inicio.plusDays(95));
        assertThat(resposta.status()).isEqualTo(StatusPlantioEnum.EM_ANDAMENTO);
        assertThat(resposta.diasDesdePlantio()).isEqualTo(10);
        assertThat(resposta.progresso()).isEqualTo(10);
    }

    @Test
    void deveCriarComoPlanejadoQuandoDataDePlantioEstaNoFuturo() {
        prepararCriacao();

        PlantioResponse resposta = service.criar(1L, new PlantioRequest(3L, LocalDate.now().plusDays(7), null, null, null, null));

        assertThat(resposta.status()).isEqualTo(StatusPlantioEnum.PLANEJADO);
        assertThat(resposta.progresso()).isZero();
    }

    @Test
    void naoDevePermitirAreaPlantadaMaiorQueOTalhao() {
        when(talhaoService.obterEntidadeDoUsuario(1L)).thenReturn(talhao);
        when(culturaRepository.findById(3L)).thenReturn(Optional.of(feijao));

        assertThatThrownBy(() -> service.criar(1L, new PlantioRequest(3L, LocalDate.now(), null, new BigDecimal("5"), null, null)))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("área plantada");
    }

    @Test
    void naoDevePermitirColheitaAntesDoPlantio() {
        Plantio plantio = plantioEmAndamento();
        when(plantioRepository.findById(5L)).thenReturn(Optional.of(plantio));

        PlantioEncerramentoRequest request = new PlantioEncerramentoRequest(
                StatusPlantioEnum.COLHIDO, plantio.getDataInicio().minusDays(1), null, null);

        assertThatThrownBy(() -> service.encerrar(5L, request))
                .isInstanceOf(RegraNegocioException.class)
                .hasMessageContaining("anterior à data do plantio");
    }

    @Test
    void deveRegistrarColheitaEEncerrarPlantio() {
        Plantio plantio = plantioEmAndamento();
        when(plantioRepository.findById(5L)).thenReturn(Optional.of(plantio));
        when(plantioRepository.save(any(Plantio.class))).thenAnswer(invocacao -> invocacao.getArgument(0));
        when(ocorrenciaRepository.findByPlantioIdOrderByDataOcorrenciaDescIdDesc(5L)).thenReturn(List.of());

        PlantioResponse resposta = service.encerrar(5L, new PlantioEncerramentoRequest(
                StatusPlantioEnum.COLHIDO, LocalDate.now(), new BigDecimal("1800"), null));

        assertThat(resposta.status()).isEqualTo(StatusPlantioEnum.COLHIDO);
        assertThat(resposta.progresso()).isEqualTo(100);
        assertThat(resposta.diasParaColheita()).isNull();
        assertThat(resposta.colheitaAtrasada()).isFalse();
    }

    @Test
    void naoDevePermitirOcorrenciaComDataFutura() {
        when(plantioRepository.findById(5L)).thenReturn(Optional.of(plantioEmAndamento()));

        PlantioOcorrenciaRequest request = new PlantioOcorrenciaRequest(
                TipoOcorrenciaPlantioEnum.IRRIGACAO, LocalDate.now().plusDays(1), "Irrigação por gotejamento");

        assertThatThrownBy(() -> service.registrarOcorrencia(5L, request))
                .isInstanceOf(RegraNegocioException.class);
    }

    @Test
    void deveRegistrarOcorrencia() {
        when(plantioRepository.findById(5L)).thenReturn(Optional.of(plantioEmAndamento()));
        when(ocorrenciaRepository.save(any(PlantioOcorrencia.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        var resposta = service.registrarOcorrencia(5L, new PlantioOcorrenciaRequest(
                TipoOcorrenciaPlantioEnum.PRAGA_DOENCA, LocalDate.now(), "  Lagarta nas folhas  "));

        assertThat(resposta.tipoDescricao()).isEqualTo("Praga ou doença");
        assertThat(resposta.descricao()).isEqualTo("Lagarta nas folhas");
    }

    private void prepararCriacao() {
        when(talhaoService.obterEntidadeDoUsuario(1L)).thenReturn(talhao);
        when(culturaRepository.findById(3L)).thenReturn(Optional.of(feijao));
        when(plantioRepository.save(any(Plantio.class))).thenAnswer(invocacao -> {
            Plantio plantio = invocacao.getArgument(0);
            plantio.setId(5L);
            return plantio;
        });
        when(ocorrenciaRepository.findByPlantioIdOrderByDataOcorrenciaDescIdDesc(5L)).thenReturn(List.of());
    }

    private Plantio plantioEmAndamento() {
        return Plantio.builder()
                .id(5L)
                .talhao(talhao)
                .cultura(feijao)
                .dataInicio(LocalDate.now().minusDays(40))
                .dataPrevisaoColheita(LocalDate.now().plusDays(55))
                .status(StatusPlantioEnum.EM_ANDAMENTO)
                .build();
    }
}
