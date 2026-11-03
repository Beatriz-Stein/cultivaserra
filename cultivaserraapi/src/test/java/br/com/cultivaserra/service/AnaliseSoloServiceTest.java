package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.dto.AnaliseSoloRequest;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AnaliseSoloServiceTest {

    @TempDir
    Path tempDir;

    @Mock
    private AnaliseSoloRepository analiseSoloRepository;

    @Mock
    private TalhaoService talhaoService;

    private AnaliseSoloService service;
    private String userHomeOriginal;

    @BeforeEach
    void setUp() {
        userHomeOriginal = System.getProperty("user.home");
        System.setProperty("user.home", tempDir.toString());
        service = new AnaliseSoloService(analiseSoloRepository, talhaoService, new FertilidadeSoloService(analiseSoloRepository, talhaoService, org.mockito.Mockito.mock(br.com.cultivaserra.repository.PlantioRepository.class)));
    }

    @AfterEach
    void tearDown() {
        System.setProperty("user.home", userHomeOriginal);
    }

    @Test
    void deveApagarAnaliseEOPdfAoDescartarALeitura() throws Exception {
        Path pdf = tempDir.resolve("upload/2026/laudo.pdf");
        Files.createDirectories(pdf.getParent());
        Files.writeString(pdf, "pdf");
        AnaliseSolo analise = AnaliseSolo.builder().id(5L).talhao(Talhao.builder().id(2L).build()).arquivoPdfCaminho("2026/laudo.pdf").build();
        when(analiseSoloRepository.findById(5L)).thenReturn(Optional.of(analise));

        service.remover(5L);

        verify(analiseSoloRepository).delete(analise);
        assertThat(Files.exists(pdf)).isFalse();
    }

    @Test
    void deveRecalcularOsIndicesQuandoOProdutorCorrigeOsValores() {
        AnaliseSolo analise = AnaliseSolo.builder()
                .id(5L).talhao(Talhao.builder().id(2L).build()).dataAnalise(LocalDate.now())
                .somaBases(new BigDecimal("9")).saturacaoBases(new BigDecimal("80")).saturacaoAluminio(new BigDecimal("1"))
                .build();
        when(analiseSoloRepository.findById(5L)).thenReturn(Optional.of(analise));
        when(analiseSoloRepository.save(any(AnaliseSolo.class))).thenAnswer(invocation -> invocation.getArgument(0));
        AnaliseSoloRequest corrigida = new AnaliseSoloRequest(LocalDate.now(), new BigDecimal("5.0"), null, null, new BigDecimal("78"),
                new BigDecimal("1.0"), new BigDecimal("0.5"), null, new BigDecimal("0.8"), new BigDecimal("5.0"), null, null, null, null, null, null);

        service.atualizar(5L, corrigida);

        assertThat(analise.getSomaBases()).isEqualByComparingTo("1.70");
        assertThat(analise.getSaturacaoBases()).isNull();
        assertThat(analise.getSaturacaoAluminio()).isNull();
    }
}
