package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.GerarRecomendacaoRequest;
import br.com.cultivaserra.dto.RecomendacaoCenarioResponse;
import br.com.cultivaserra.dto.RecomendacaoResponse;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.RecomendacaoRotacao;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.recommendation.engine.RecommendationEngine;
import br.com.cultivaserra.recommendation.model.RecommendationContext;
import br.com.cultivaserra.recommendation.model.RecommendationScenario;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.CulturaRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import br.com.cultivaserra.repository.RecomendacaoRotacaoRepository;
import jakarta.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class RecomendacaoService {

    private final TalhaoService talhaoService;
    private final UsuarioService usuarioService;
    private final AnaliseSoloRepository analiseSoloRepository;
    private final PlantioRepository plantioRepository;
    private final CulturaRepository culturaRepository;
    private final RecomendacaoRotacaoRepository recomendacaoRotacaoRepository;
    private final RecommendationEngine recommendationEngine;

    @Transactional
    public RecomendacaoResponse gerar(GerarRecomendacaoRequest request) {
        Talhao talhao = talhaoService.obterEntidadeDoUsuario(request.talhaoId());
        Usuario usuario = usuarioService.getUsuarioAutenticado();
        RecommendationContext context = RecommendationContext.builder()
                .talhao(talhao)
                .propriedade(talhao.getPropriedade())
                .analisesSolo(analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(talhao.getId()))
                .plantiosAnteriores(plantioRepository.findByTalhaoIdOrderByDataInicioDesc(talhao.getId()))
                .objetivo(request.objetivoRecomendacao())
                .build();

        List<Cultura> culturasBase = culturaRepository.findAll();
        List<RecommendationScenario> scenarios = recommendationEngine.generate(context, culturasBase);

        scenarios.forEach(scenario -> recomendacaoRotacaoRepository.save(RecomendacaoRotacao.builder()
                .talhao(talhao)
                .usuario(usuario)
                .dataGeracao(LocalDateTime.now())
                .tipoCenario(scenario.getTipoCenario().name())
                .pontuacaoSustentabilidade(scenario.getPontuacaoSustentabilidade())
                .pontuacaoRentabilidade(scenario.getPontuacaoRentabilidade())
                .pontuacaoRisco(scenario.getPontuacaoRisco())
                .resumo(String.join(" | ", scenario.getCulturasSugeridas()))
                .justificativa(String.join(" | ", scenario.getJustificativas()))
                .build()));

        log.info("Recomendação gerada para o talhão {}", talhao.getId());
        return new RecomendacaoResponse(
                talhao.getId(),
                talhao.getNome(),
                request.objetivoRecomendacao(),
                LocalDateTime.now(),
                scenarios.stream().map(this::toResponse).toList()
        );
    }

    public List<RecomendacaoResponse> listar() {
        Usuario usuario = usuarioService.getUsuarioAutenticado();
        return recomendacaoRotacaoRepository.findByUsuarioIdOrderByDataGeracaoDesc(usuario.getId())
                .stream()
                .map(recomendacao -> new RecomendacaoResponse(
                        recomendacao.getTalhao().getId(),
                        recomendacao.getTalhao().getNome(),
                        null,
                        recomendacao.getDataGeracao(),
                        List.of(new RecomendacaoCenarioResponse(
                                br.com.cultivaserra.enums.TipoCenario.valueOf(recomendacao.getTipoCenario()),
                                List.of(recomendacao.getResumo()),
                                recomendacao.getPontuacaoSustentabilidade(),
                                recomendacao.getPontuacaoRentabilidade(),
                                recomendacao.getPontuacaoRisco(),
                                List.of(recomendacao.getJustificativa()),
                                List.of()
                        ))))
                .toList();
    }

    private RecomendacaoCenarioResponse toResponse(RecommendationScenario scenario) {
        return new RecomendacaoCenarioResponse(
                scenario.getTipoCenario(),
                scenario.getCulturasSugeridas(),
                scenario.getPontuacaoSustentabilidade(),
                scenario.getPontuacaoRentabilidade(),
                scenario.getPontuacaoRisco(),
                scenario.getJustificativas(),
                scenario.getAlertas()
        );
    }
}
