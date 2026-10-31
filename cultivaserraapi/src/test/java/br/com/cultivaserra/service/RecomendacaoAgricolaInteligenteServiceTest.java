package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.dto.RecomendacaoAgricolaRequestDTO;
import br.com.cultivaserra.dto.RecomendacaoAgricolaResponseDTO;
import br.com.cultivaserra.entity.RegiaoAgricola;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.MunicipioRepository;
import br.com.cultivaserra.repository.RegiaoAgricolaRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RecomendacaoAgricolaInteligenteServiceTest {

    @Mock
    private RegiaoAgricolaRepository regiaoAgricolaRepository;

    @Mock
    private MunicipioRepository municipioRepository;

    @Mock
    private AnaliseSoloRepository analiseSoloRepository;

    @Mock
    private MunicipioRegiaoAgricolaService municipioRegiaoAgricolaService;

    @Mock
    private TalhaoService talhaoService;

    private RecomendacaoAgricolaInteligenteService service;

    @BeforeEach
    void setUp() {
        service = new RecomendacaoAgricolaInteligenteService(
                regiaoAgricolaRepository,
                municipioRepository,
                analiseSoloRepository,
                municipioRegiaoAgricolaService,
                talhaoService
        );
    }

    @Test
    void deveRecomendarCulturasDoCaparaoEAlertarFertilidade() {
        when(regiaoAgricolaRepository.findById(1L)).thenReturn(Optional.of(regiao("CAPARAO")));

        RecomendacaoAgricolaResponseDTO response = service.gerar(request(1L));

        assertThat(response.culturasRecomendadas()).contains("Café arábica", "Cafés especiais");
        assertThat(response.necessidadeCalagem()).isTrue();
        assertThat(response.atencaoAluminio()).isTrue();
        assertThat(response.observacoesFertilidade()).hasSizeGreaterThanOrEqualTo(5);
    }

    @Test
    void deveRecomendarPerfilSerranaCentral() {
        when(regiaoAgricolaRepository.findById(2L)).thenReturn(Optional.of(regiao("SERRANA_CENTRAL")));

        RecomendacaoAgricolaResponseDTO response = service.gerar(request(2L));

        assertThat(response.culturasRecomendadas()).contains("Hortaliças", "Café arábica", "Flores");
        assertThat(response.justificativaTecnica()).contains("agricultura familiar");
    }

    @Test
    void deveRecomendarPerfilSerranaNorte() {
        when(regiaoAgricolaRepository.findById(3L)).thenReturn(Optional.of(regiao("SERRANA_NORTE")));

        RecomendacaoAgricolaResponseDTO response = service.gerar(request(3L));

        assertThat(response.culturasRecomendadas()).contains("Café arábica em áreas altas", "Café conilon em áreas mais quentes");
        assertThat(response.justificativaTecnica()).contains("transição climática");
    }

    @Test
    void deveRecomendarPerfilSerranaSul() {
        when(regiaoAgricolaRepository.findById(4L)).thenReturn(Optional.of(regiao("SERRANA_SUL")));

        RecomendacaoAgricolaResponseDTO response = service.gerar(request(4L));

        assertThat(response.culturasRecomendadas()).contains("Café", "Pecuária leiteira", "Cana-de-açúcar");
        assertThat(response.justificativaTecnica()).contains("transição");
    }

    private RecomendacaoAgricolaRequestDTO request(Long regiaoAgricolaId) {
        return new RecomendacaoAgricolaRequestDTO(
                null,
                regiaoAgricolaId,
                "Latossolo",
                new BigDecimal("5.2"),
                new BigDecimal("0.8"),
                new BigDecimal("1.0"),
                new BigDecimal("0.4"),
                new BigDecimal("40"),
                new BigDecimal("5"),
                new BigDecimal("1.0"),
                new BigDecimal("45"),
                new BigDecimal("25"),
                new BigDecimal("7"),
                new BigDecimal("700"),
                "Tomate",
                null
        );
    }

    private RegiaoAgricola regiao(String nome) {
        return RegiaoAgricola.builder()
                .id(1L)
                .nome(nome)
                .estado("ES")
                .ativo(true)
                .build();
    }
}
