package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.dto.FertilidadeSoloResponse;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.enums.StatusPlantioEnum;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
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
class FertilidadeSoloServiceTest {

    @Mock
    private AnaliseSoloRepository analiseSoloRepository;

    @Mock
    private TalhaoService talhaoService;

    @Mock
    private PlantioRepository plantioRepository;

    private FertilidadeSoloService service;

    @BeforeEach
    void setUp() {
        service = new FertilidadeSoloService(analiseSoloRepository, talhaoService, plantioRepository);
    }

    @Test
    void deveCalcularIndicadoresQuimicos() {
        AnaliseSolo analise = analisePadrao()
                .calcio(new BigDecimal("2.00"))
                .magnesio(new BigDecimal("1.00"))
                .potassio(new BigDecimal("391.00"))
                .sodio(new BigDecimal("115.00")) // mg/dm³ = 0,5 cmolc/dm³
                .hAl(new BigDecimal("4.50"))
                .aluminio(new BigDecimal("0.50"))
                .build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.somaBases()).isEqualByComparingTo("4.50");
        assertThat(response.ctcTotal()).isEqualByComparingTo("9.00");
        assertThat(response.ctcEfetiva()).isEqualByComparingTo("5.00");
        assertThat(response.saturacaoBases()).isEqualByComparingTo("50.00");
        assertThat(response.saturacaoAluminio()).isEqualByComparingTo("10.00");
        verify(talhaoService).obterEntidadeDoUsuario(10L);
    }

    @Test
    void deveCalcularVComoNoLaudoDoIncaperComSodioEmMgPorDm3() {
        // Valores de um laudo real do Incaper, que informa V = 28%. Antes da correção, o sódio (15 mg/dm³)
        // entrava como se fosse cmolc/dm³ e o sistema calculava V perto de 77%, dispensando o calcário.
        AnaliseSolo analise = analisePadrao()
                .calcio(new BigDecimal("1.2"))
                .magnesio(new BigDecimal("0.6"))
                .potassio(new BigDecimal("73"))
                .sodio(new BigDecimal("15"))
                .hAl(new BigDecimal("5.1"))
                .aluminio(new BigDecimal("1.1"))
                .build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.somaBases()).isEqualByComparingTo("2.05");
        assertThat(response.saturacaoBases()).isBetween(new BigDecimal("27"), new BigDecimal("30"));
    }

    @Test
    void deveClassificarIfsBaixo() {
        AnaliseSolo analise = analisePadrao()
                .ph(new BigDecimal("4.50"))
                .materiaOrganica(new BigDecimal("1.00"))
                .fosforo(new BigDecimal("2.00"))
                .potassio(new BigDecimal("30.00"))
                .calcio(new BigDecimal("0.20"))
                .magnesio(new BigDecimal("0.10"))
                .aluminio(new BigDecimal("2.00"))
                .hAl(new BigDecimal("10.00"))
                .build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.classificacaoIndiceFertilidade()).isEqualTo("Baixa fertilidade");
    }

    @Test
    void deveClassificarIfsMedio() {
        AnaliseSolo analise = analisePadrao()
                .ph(new BigDecimal("5.20"))
                .materiaOrganica(new BigDecimal("2.00"))
                .fosforo(new BigDecimal("8.00"))
                .potassio(new BigDecimal("100.00"))
                .calcio(new BigDecimal("2.00"))
                .magnesio(new BigDecimal("1.00"))
                .aluminio(new BigDecimal("0.80"))
                .hAl(new BigDecimal("2.50"))
                .build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.classificacaoIndiceFertilidade()).isEqualTo("Fertilidade média");
    }

    @Test
    void deveClassificarIfsAlto() {
        AnaliseSolo analise = analisePadrao()
                .ph(new BigDecimal("6.00"))
                .materiaOrganica(new BigDecimal("3.50"))
                .fosforo(new BigDecimal("20.00"))
                .potassio(new BigDecimal("180.00"))
                .calcio(new BigDecimal("4.50"))
                .magnesio(new BigDecimal("1.80"))
                .aluminio(BigDecimal.ZERO)
                .hAl(new BigDecimal("1.00"))
                .build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.classificacaoIndiceFertilidade()).isEqualTo("Boa fertilidade");
    }


    // ---- Classes do Incaper (Prezotti et al., 2007; Guia de interpretação, 2013) ----

    @Test
    void saturacaoPorAluminioSegueOExemploDoGuia() {
        // Guia, p. 28: Al 1,1 e t 3,1 dá m = 36% (médio); com t 6,0 dá 18% (baixo).
        AnaliseSolo medio = analisePadrao().calcio(new BigDecimal("1.2")).magnesio(new BigDecimal("0.6"))
                .potassio(new BigDecimal("78.2")).aluminio(new BigDecimal("1.1")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(medio));
        FertilidadeSoloResponse r1 = service.calcular(1L);
        assertThat(r1.saturacaoAluminio()).isBetween(new BigDecimal("35"), new BigDecimal("37"));
        assertThat(r1.classificacaoSaturacaoAluminio()).isEqualTo("Média");
        assertThat(r1.classificacaoAluminio()).isEqualTo("Alto");

        AnaliseSolo baixo = analisePadrao().calcio(new BigDecimal("4.0")).magnesio(new BigDecimal("0.7"))
                .potassio(new BigDecimal("78.2")).aluminio(new BigDecimal("1.1")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(baixo));
        assertThat(service.calcular(1L).classificacaoSaturacaoAluminio()).isEqualTo("Baixa");
    }

    @Test
    void saturacaoPorAluminioComAsClassesDoManual() {
        // Quadro 5 do Manual (p. 16): baixa < 20%, média 20 a 40%, alta > 40%.
        assertThat(FertilidadeSoloService.classificarSaturacaoAluminio(new BigDecimal("19.9"))).isEqualTo("Baixa");
        assertThat(FertilidadeSoloService.classificarSaturacaoAluminio(new BigDecimal("25"))).isEqualTo("Média");
        assertThat(FertilidadeSoloService.classificarSaturacaoAluminio(new BigDecimal("40"))).isEqualTo("Média");
        assertThat(FertilidadeSoloService.classificarSaturacaoAluminio(new BigDecimal("41"))).isEqualTo("Alta");
    }

    @Test
    void necessidadeDeCalagemComoNoExemploDoGuia() {
        // Guia, p. 44: V = 28%, T = 7,1 e cultura que pede 70% dá NC = 2,98 t/ha.
        assertThat(FertilidadeSoloService.necessidadeCalagem(new BigDecimal("70"), new BigDecimal("28"), new BigDecimal("7.1")))
                .isEqualByComparingTo("2.98");
        assertThat(FertilidadeSoloService.necessidadeCalagem(new BigDecimal("60"), new BigDecimal("75"), new BigDecimal("7.1")))
                .isEqualByComparingTo("0");
    }

    @Test
    void calagemUsaAVDesejadaDaCulturaPlantadaNoTalhao() {
        // Laudo real de Santa Leopoldina com café: V 27,6% e T 4,56 -> (60 - 27,6) x 4,56 / 100 = 1,48 t/ha.
        AnaliseSolo analise = analisePadrao().calcio(new BigDecimal("0.93")).magnesio(new BigDecimal("0.27"))
                .potassio(new BigDecimal("21.95")).hAl(new BigDecimal("3.30")).aluminio(new BigDecimal("0.12")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Café arábica")));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.saturacaoBasesDesejada()).isEqualByComparingTo("60");
        assertThat(response.necessidadeCalagem()).isBetween(new BigDecimal("1.45"), new BigDecimal("1.50"));
        assertThat(response.recomendacaoCalagem()).contains("Café arábica").contains("t/ha").contains("g por metro quadrado");
        assertThat(response.culturaReferencia()).isEqualTo("Café arábica");
    }

    @Test
    void fosforoDependeDaCulturaEDoPRem() {
        // Tabela 13: P = 12 com P-rem 15 (argiloso) é alto para perene (> 10) e baixo para hortaliça (< 30).
        AnaliseSolo analise = analisePadrao().fosforo(new BigDecimal("12")).pRem(new BigDecimal("15")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Café arábica")));
        FertilidadeSoloResponse cafe = service.calcular(1L);
        assertThat(cafe.classificacaoFosforo()).isEqualTo("Alto");
        assertThat(cafe.referenciaFosforo()).isEqualTo("acima de 10 mg/dm³");

        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Tomate")));
        FertilidadeSoloResponse tomate = service.calcular(1L);
        assertThat(tomate.classificacaoFosforo()).isEqualTo("Baixo");
        assertThat(tomate.referenciaPotassio()).isEqualTo("acima de 200 mg/dm³");
    }

    @Test
    void semPRemUsaATexturaDoLaudo() {
        AnaliseSolo analise = analisePadrao().fosforo(new BigDecimal("25")).textura("Arenosa").build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Café arábica")));

        FertilidadeSoloResponse response = service.calcular(1L);

        // Perene em solo arenoso: médio de 20 a 30.
        assertThat(response.classificacaoFosforo()).isEqualTo("Médio");
        assertThat(response.baseInterpretacao()).contains("arenosa");
    }

    @Test
    void classesDoManualParaMagnesioAluminioEPh() {
        AnaliseSolo analise = analisePadrao().magnesio(new BigDecimal("1.2")).aluminio(new BigDecimal("0.4"))
                .ph(new BigDecimal("5.6")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.classificacaoMagnesio()).isEqualTo("Alto");   // > 1,0
        assertThat(response.classificacaoAluminio()).isEqualTo("Médio");  // 0,3 a 1,0
        assertThat(response.classificacaoPh()).isEqualTo("Ácido");        // acidez média: 5,0 a 5,9
    }

    @Test
    void gessoSoComAnaliseDe20a40ComAluminioAltoOuCalcioBaixo() {
        AnaliseSolo analise = analisePadrao().profundidade("20-40").aluminio(new BigDecimal("1.4"))
                .calcio(new BigDecimal("0.3")).magnesio(new BigDecimal("0.2")).hAl(new BigDecimal("4.5")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.recomendacaoGessagem()).contains("Há indicação de gesso").contains("t/ha");
        assertThat(response.necessidadeCalagem()).isNull();
    }

    private Plantio plantio(String cultura) {
        return Plantio.builder()
                .id(5L)
                .cultura(Cultura.builder().id(1L).nome(cultura).build())
                .dataInicio(LocalDate.of(2026, 1, 10))
                .status(StatusPlantioEnum.EM_ANDAMENTO)
                .build();
    }

    private AnaliseSolo.AnaliseSoloBuilder analisePadrao() {
        Talhao talhao = Talhao.builder().id(10L).build();
        return AnaliseSolo.builder()
                .id(1L)
                .talhao(talhao)
                .dataAnalise(LocalDate.of(2026, 4, 25))
                .ph(new BigDecimal("6.00"))
                .materiaOrganica(new BigDecimal("2.00"))
                .fosforo(new BigDecimal("8.00"))
                .potassio(new BigDecimal("100.00"))
                .calcio(new BigDecimal("2.00"))
                .magnesio(new BigDecimal("1.00"))
                .aluminio(BigDecimal.ZERO)
                .hAl(new BigDecimal("2.00"))
                .sodio(BigDecimal.ZERO);
    }
}
