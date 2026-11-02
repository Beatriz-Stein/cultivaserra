package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.dto.FertilidadeSoloResponse;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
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

    private FertilidadeSoloService service;

    @BeforeEach
    void setUp() {
        service = new FertilidadeSoloService(analiseSoloRepository, talhaoService);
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
