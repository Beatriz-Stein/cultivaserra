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
import br.com.cultivaserra.entity.TipoIrrigacao;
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

    // ---- Valores que faltam no laudo não podem virar zero ----

    @Test
    void semHMaisAlNaoDispensaOCalcario() {
        // Antes: H + Al em branco virava 0, a CTC total ficava igual à SB, a V% dava 100% e a NC dava 0
        // ("não há necessidade de calagem") num solo ácido.
        AnaliseSolo analise = analisePadrao().ph(new BigDecimal("4.8")).hAl(null).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.saturacaoBases()).isNull();
        assertThat(response.ctcTotal()).isNull();
        assertThat(response.necessidadeCalagem()).isNull();
        assertThat(response.classificacaoSaturacaoBases()).isEqualTo("Não informado");
        assertThat(response.recomendacaoCalagem()).contains("Não dá para calcular").contains("H + Al");
        assertThat(response.baseInterpretacao()).contains("Sem valor no laudo").contains("saturação por bases");
    }

    @Test
    void semHMaisAlUsaAVDoLaudoQuandoALeituraNaoFoiEditada() {
        AnaliseSolo analise = analisePadrao().hAl(null).saturacaoBases(new BigDecimal("28")).ctcTotal(new BigDecimal("7.1")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.saturacaoBases()).isEqualByComparingTo("28");
        // (60 - 28) x 7,1 / 100 = 2,27 t/ha
        assertThat(response.necessidadeCalagem()).isEqualByComparingTo("2.27");
    }

    @Test
    void itemSemValorFicaForaDaNotaEmVezDeContarComoZeroOuComoOtimo() {
        // Antes: alumínio em branco virava "Ausente" (nota máxima) e fósforo em branco virava "Baixo".
        AnaliseSolo completa = analisePadrao().build();
        AnaliseSolo semAluminioEFosforo = analisePadrao().aluminio(null).fosforo(null).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(semAluminioEFosforo));

        FertilidadeSoloResponse response = service.calcular(1L);

        assertThat(response.classificacaoAluminio()).isEqualTo("Não informado");
        assertThat(response.classificacaoFosforo()).isEqualTo("Não informado");
        assertThat(response.saturacaoAluminio()).isNull();
        assertThat(response.recomendacaoFosforo()).contains("não traz o fósforo");

        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(completa));
        // Na completa, o fósforo baixo (8, anual, textura média) puxa a nota para baixo; sem ele, a nota sobe.
        assertThat(response.indiceFertilidade()).isGreaterThan(service.calcular(1L).indiceFertilidade());
    }

    @Test
    void gessoNaoEIndicadoPorCalcioEmBranco() {
        // Antes: cálcio em branco virava 0, "cálcio baixo" e indicação de gesso. Sem Ca não há m% nem critério.
        AnaliseSolo analise = analisePadrao().profundidade("20-40").calcio(null).aluminio(new BigDecimal("0.2")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        assertThat(service.calcular(1L).recomendacaoGessagem()).startsWith("Não dá para avaliar o gesso");
    }

    // ---- Regras do Manual (Prezotti et al., 2007) e do Guia (2013) ----

    @Test
    void gessoPelaSaturacaoPorAluminioDoManual() {
        // Manual, p. 47: m acima de 40% na camada de 20 a 40 cm indica gesso, mesmo com Ca acima de 0,5.
        // Ca 0,6 + Mg 0,2 + K 39,1 mg (0,1) = SB 0,9; Al 0,9 -> t 1,8 e m = 50%.
        AnaliseSolo analise = analisePadrao().profundidade("20-40").calcio(new BigDecimal("0.6")).magnesio(new BigDecimal("0.2"))
                .potassio(new BigDecimal("39.1")).aluminio(new BigDecimal("0.9")).hAl(new BigDecimal("5.0")).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analise));

        assertThat(service.calcular(1L).recomendacaoGessagem()).startsWith("Há indicação de gesso (saturação por alumínio acima de 40%");
    }

    @Test
    void vDesejadaDoManualMudaComIrrigacao() {
        // Milho: 60% sem irrigação e 70% irrigado (Manual, p. 250).
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Milho")));
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analisePadrao().build()));
        assertThat(service.calcular(1L).saturacaoBasesDesejada()).isEqualByComparingTo("60");

        Talhao irrigado = Talhao.builder().id(10L).tipoIrrigacao(TipoIrrigacao.builder().nome("Gotejamento").build()).build();
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analisePadrao().talhao(irrigado).build()));
        assertThat(service.calcular(1L).saturacaoBasesDesejada()).isEqualByComparingTo("70");
    }

    @Test
    void adubacaoDePlantioDaAlfacePelaTabelaDoManual() {
        // Manual, p. 172: P baixo e K médio -> 40 - 300 - 80 kg/ha de N - P2O5 - K2O.
        // Hortaliça, textura média: P 8 < 60 é baixo; K 100 entre 80 e 200 é médio.
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Alface")));
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analisePadrao().build()));

        FertilidadeSoloResponse.Adubacao adubacao = service.calcular(1L).adubacao();

        assertThat(adubacao.plantio()).containsExactly("N 40 kg/ha", "P₂O₅: 300 kg/ha (fósforo baixo)", "K₂O: 80 kg/ha (potássio médio)");
        assertThat(adubacao.fonte()).contains("p. 172");
    }

    @Test
    void cafeUsaAsClassesDeFosforoPropriasPeloPRem() {
        // Manual, p. 114: P-rem 20 a 40, P = 25 é médio (20 a 50) -> 30 g de P2O5 por cova de 40 x 40 x 40.
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Café arábica")));
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analisePadrao().fosforo(new BigDecimal("25")).pRem(new BigDecimal("30")).build()));

        assertThat(service.calcular(1L).adubacao().plantio().getFirst()).startsWith("P₂O₅ na cova de 40 x 40 x 40 cm: 30 g/cova");
    }

    @Test
    void producaoDoCafeArabicaPelaProdutividadeEsperada() {
        // Manual, p. 115: 40 sc/ha está na linha 31–50 -> N 320; K 100 mg/dm³ (60–120) -> K2O 220;
        // P-rem 30 (20 a 40) e P 8 (5–10) é baixo -> P2O5 70 kg/ha.
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Café arábica", "40")));
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analisePadrao().pRem(new BigDecimal("30")).build()));

        assertThat(service.calcular(1L).adubacao().producao())
                .contains("N: 320 kg/ha", "P₂O₅: 70 kg/ha (fósforo baixo para o café)", "K₂O: 220 kg/ha");
    }

    @Test
    void producaoDoCafeConilonTemLinhasAteMaisDe170Sacas() {
        // Manual, p. 116: 150 sc/ha está na linha 131–170 -> N 560; K 100 -> K2O 460; P 25 com P-rem 30 é alto -> 40.
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Café conilon", "150")));
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analisePadrao().fosforo(new BigDecimal("25")).pRem(new BigDecimal("30")).build()));

        assertThat(service.calcular(1L).adubacao().producao())
                .contains("N: 560 kg/ha", "P₂O₅: 40 kg/ha (fósforo alto para o café)", "K₂O: 460 kg/ha");
    }

    @Test
    void producaoDaBananaSemIrrigacao() {
        // Manual, p. 136: 18 t/ha está na coluna 16–20 -> N 150; perene, textura média: P 8 baixo -> 80; K 100 médio -> 200.
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Banana-prata", "18")));
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analisePadrao().build()));

        assertThat(service.calcular(1L).adubacao().producao())
                .contains("N: 150 kg/ha", "P₂O₅: 80 kg/ha (fósforo baixo)", "K₂O: 200 kg/ha (potássio médio)");
    }

    @Test
    void semProdutividadeEsperadaPedeParaInformar() {
        when(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(10L)).thenReturn(List.of(plantio("Café arábica")));
        when(analiseSoloRepository.findById(1L)).thenReturn(Optional.of(analisePadrao().build()));

        assertThat(service.calcular(1L).adubacao().producao()).singleElement().asString().contains("sacas por hectare");
    }

    @Test
    void phAcimaDe6e5SaiDaFaixaAdequada() {
        // Manual, Figura 1 (p. 44), e Guia, p. 17: faixa adequada de 6,0 a 6,5.
        assertThat(FertilidadeSoloService.classificarPh(new BigDecimal("6.5"))).isEqualTo("Adequado");
        assertThat(FertilidadeSoloService.classificarPh(new BigDecimal("6.8"))).isEqualTo("Acima do ideal");
    }

    @Test
    void tipoDeCalcarioPelaRelacaoCaMg() {
        // Manual, p. 46: Ca:Mg de 3:1 a 4:1; relação alta pede dolomítico, baixa pede calcítico.
        assertThat(FertilidadeSoloService.tipoCalcario(analisePadrao().calcio(new BigDecimal("3.0")).magnesio(new BigDecimal("0.5")).build()))
                .isEqualTo("dolomítico");
        assertThat(FertilidadeSoloService.tipoCalcario(analisePadrao().calcio(new BigDecimal("1.0")).magnesio(new BigDecimal("0.8")).build()))
                .isEqualTo("calcítico");
    }

    private Plantio plantio(String cultura) {
        return plantio(cultura, null);
    }

    private Plantio plantio(String cultura, String produtividadeEsperada) {
        return Plantio.builder()
                .id(5L)
                .cultura(Cultura.builder().id(1L).nome(cultura).build())
                .dataInicio(LocalDate.of(2026, 1, 10))
                .status(StatusPlantioEnum.EM_ANDAMENTO)
                .produtividadeEsperada(produtividadeEsperada == null ? null : new BigDecimal(produtividadeEsperada))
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
