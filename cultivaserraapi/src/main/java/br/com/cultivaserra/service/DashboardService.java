package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.DashboardResponseDTO;
import br.com.cultivaserra.dto.DashboardResponseDTO.Alerta;
import br.com.cultivaserra.dto.DashboardResponseDTO.ProximaColheita;
import br.com.cultivaserra.dto.DashboardResponseDTO.SituacaoTalhao;
import br.com.cultivaserra.dto.DashboardResponseDTO.UltimaAnalise;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.enums.RiscoDeErosaoEnum;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import br.com.cultivaserra.repository.PropriedadeRepository;
import br.com.cultivaserra.repository.RecomendacaoRotacaoRepository;
import br.com.cultivaserra.repository.TalhaoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private static final BigDecimal PH_MINIMO = new BigDecimal("5.5");
    private static final BigDecimal SATURACAO_BASES_MINIMA = new BigDecimal("50");
    private static final BigDecimal SATURACAO_ALUMINIO_MAXIMA = new BigDecimal("20");
    private static final BigDecimal ALUMINIO_MAXIMO = new BigDecimal("0.5");
    private static final int MESES_VALIDADE_ANALISE = 24;
    private static final int DIAS_PROXIMA_COLHEITA = 30;

    private static final String SEVERIDADE_ALTA = "ALTA";
    private static final String SEVERIDADE_MEDIA = "MEDIA";

    private final UsuarioService usuarioService;
    private final PropriedadeRepository propriedadeRepository;
    private final TalhaoRepository talhaoRepository;
    private final AnaliseSoloRepository analiseSoloRepository;
    private final RecomendacaoRotacaoRepository recomendacaoRotacaoRepository;
    private final PlantioRepository plantioRepository;
    private final FertilidadeSoloService fertilidadeSoloService;

    @Transactional(readOnly = true)
    public DashboardResponseDTO obter() {
        Long usuarioId = usuarioService.getUsuarioAutenticado().getId();

        List<Propriedade> propriedades = propriedadeRepository.findByUsuarioId(usuarioId);
        List<Talhao> talhoes = propriedades.isEmpty()
                ? List.of()
                : talhaoRepository.findByPropriedadeIdIn(propriedades.stream().map(Propriedade::getId).toList());

        LocalDate hoje = LocalDate.now();
        List<Plantio> plantiosAtivos = plantioRepository.findByTalhaoPropriedadeUsuarioIdOrderByDataInicioDesc(usuarioId)
                .stream()
                .filter(plantio -> !PlantioService.statusAtual(plantio).isEncerrado())
                .toList();
        // Plantio mais recente em andamento de cada talhão
        Map<Long, Plantio> plantioPorTalhao = new HashMap<>();
        plantiosAtivos.forEach(plantio -> plantioPorTalhao.putIfAbsent(plantio.getTalhao().getId(), plantio));

        List<Alerta> alertas = new ArrayList<>();
        List<SituacaoTalhao> situacoes = new ArrayList<>();
        AnaliseSolo ultimaAnaliseGeral = null;
        long totalAnalises = 0;
        long talhoesSemAnalise = 0;

        for (Talhao talhao : talhoes) {
            List<AnaliseSolo> analises = analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(talhao.getId());
            totalAnalises += analises.size();

            if (analises.isEmpty()) {
                talhoesSemAnalise++;
                alertas.add(alerta("SEM_ANALISE", SEVERIDADE_MEDIA, "Falta a análise de solo",
                        "Sem ela não dá para saber como está a terra nem o que plantar.", talhao));
                situacoes.add(situacao(talhao, null, null, "SEM_ANALISE", plantioPorTalhao.get(talhao.getId()), hoje));
                adicionarAlertaErosao(talhao, alertas);
                continue;
            }

            AnaliseSolo ultima = analises.getFirst();
            if (ultimaAnaliseGeral == null || ultima.getDataAnalise().isAfter(ultimaAnaliseGeral.getDataAnalise())) {
                ultimaAnaliseGeral = ultima;
            }

            int quantidadeAntes = alertas.size();
            BigDecimal saturacaoBases = calcularSaturacaoBases(ultima);

            if (ultima.getDataAnalise().isBefore(LocalDate.now().minusMonths(MESES_VALIDADE_ANALISE))) {
                alertas.add(alerta("ANALISE_ANTIGA", SEVERIDADE_MEDIA, "Análise de solo antiga",
                        "A última análise tem mais de " + MESES_VALIDADE_ANALISE + " meses. Recomenda-se uma nova coleta.", talhao));
            }
            if (menorQue(ultima.getPh(), PH_MINIMO) || menorQue(saturacaoBases, SATURACAO_BASES_MINIMA)) {
                alertas.add(alerta("CALAGEM", SEVERIDADE_ALTA, "Terra ácida: precisa de calcário",
                        "Aplique calcário antes do próximo plantio para as plantas aproveitarem o adubo.", talhao));
            }
            if (maiorQue(ultima.getAluminio(), ALUMINIO_MAXIMO) || maiorQue(calcularSaturacaoAluminio(ultima), SATURACAO_ALUMINIO_MAXIMA)) {
                alertas.add(alerta("ALUMINIO", SEVERIDADE_ALTA, "Alumínio alto na terra",
                        "O alumínio queima as raízes. O calcário ajuda a corrigir.", talhao));
            }
            adicionarAlertaErosao(talhao, alertas);

            boolean temAtencao = alertas.size() > quantidadeAntes;
            situacoes.add(situacao(talhao, ultima, saturacaoBases, temAtencao ? "ATENCAO" : "OK", plantioPorTalhao.get(talhao.getId()), hoje));
        }

        List<ProximaColheita> proximasColheitas = new ArrayList<>();
        for (Plantio plantio : plantiosAtivos) {
            LocalDate previsao = plantio.getDataPrevisaoColheita();
            if (previsao == null) {
                continue;
            }
            long dias = ChronoUnit.DAYS.between(hoje, previsao);
            if (dias < 0) {
                alertas.add(new Alerta("COLHEITA_ATRASADA", SEVERIDADE_MEDIA,
                        "Colheita de " + plantio.getCultura().getNome() + " passou da data prevista",
                        "Se já colheu, registre a colheita para manter o histórico do talhão em dia.",
                        plantio.getTalhao().getId(), plantio.getTalhao().getNome(),
                        plantio.getTalhao().getPropriedade().getNome(), plantio.getId()));
            } else if (dias <= DIAS_PROXIMA_COLHEITA) {
                proximasColheitas.add(new ProximaColheita(plantio.getId(), plantio.getCultura().getNome(),
                        plantio.getTalhao().getNome(), plantio.getTalhao().getPropriedade().getNome(), previsao, dias));
            }
        }
        proximasColheitas.sort(Comparator.comparing(ProximaColheita::dataPrevisaoColheita));

        alertas.sort(Comparator.comparing((Alerta alerta) -> SEVERIDADE_ALTA.equals(alerta.severidade()) ? 0 : 1));

        var recomendacoes = recomendacaoRotacaoRepository.findByUsuarioIdOrderByDataGeracaoDesc(usuarioId);
        // Cada geração grava um registro por cenário; agrupa por talhão e minuto para contar gerações
        long totalRecomendacoes = recomendacoes.stream()
                .map(r -> r.getTalhao().getId() + "|" + r.getDataGeracao().truncatedTo(ChronoUnit.MINUTES))
                .distinct()
                .count();
        LocalDateTime ultimaRecomendacao = recomendacoes.isEmpty() ? null : recomendacoes.getFirst().getDataGeracao();

        BigDecimal areaTotal = talhoes.stream()
                .map(Talhao::getArea)
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new DashboardResponseDTO(
                propriedades.size(),
                talhoes.size(),
                areaTotal,
                totalAnalises,
                talhoesSemAnalise,
                totalRecomendacoes,
                plantiosAtivos.size(),
                ultimaAnaliseGeral == null ? null : new UltimaAnalise(
                        ultimaAnaliseGeral.getId(),
                        ultimaAnaliseGeral.getTalhao().getId(),
                        ultimaAnaliseGeral.getTalhao().getNome(),
                        ultimaAnaliseGeral.getTalhao().getPropriedade().getNome(),
                        ultimaAnaliseGeral.getDataAnalise()),
                ultimaRecomendacao,
                alertas,
                situacoes,
                proximasColheitas
        );
    }

    private void adicionarAlertaErosao(Talhao talhao, List<Alerta> alertas) {
        if (talhao.getRiscoErosao() == RiscoDeErosaoEnum.ALTO) {
            alertas.add(alerta("EROSAO", SEVERIDADE_MEDIA, "Terreno com risco de erosão",
                    "Mantenha a terra coberta com palhada e plante em nível.", talhao));
        }
    }

    private BigDecimal calcularSaturacaoBases(AnaliseSolo analise) {
        if (analise.getSaturacaoBases() != null) {
            return analise.getSaturacaoBases();
        }
        if (analise.getCalcio() == null || analise.getHAl() == null) {
            return null;
        }
        return percentual(fertilidadeSoloService.calcularSomaBases(analise), fertilidadeSoloService.calcularCtcTotal(analise));
    }

    private BigDecimal calcularSaturacaoAluminio(AnaliseSolo analise) {
        if (analise.getSaturacaoAluminio() != null) {
            return analise.getSaturacaoAluminio();
        }
        if (analise.getAluminio() == null || analise.getCalcio() == null) {
            return null;
        }
        return percentual(analise.getAluminio(), fertilidadeSoloService.calcularCtcEfetiva(analise));
    }

    private BigDecimal percentual(BigDecimal parte, BigDecimal total) {
        if (total == null || total.signum() == 0) {
            return null;
        }
        return parte.multiply(BigDecimal.valueOf(100)).divide(total, 1, RoundingMode.HALF_UP);
    }

    private Alerta alerta(String tipo, String severidade, String titulo, String mensagem, Talhao talhao) {
        return new Alerta(tipo, severidade, titulo, mensagem, talhao.getId(), talhao.getNome(), talhao.getPropriedade().getNome(), null);
    }

    private SituacaoTalhao situacao(Talhao talhao, AnaliseSolo ultima, BigDecimal saturacaoBases, String situacao,
                                    Plantio plantioAtual, LocalDate hoje) {
        LocalDate previsao = plantioAtual == null ? null : plantioAtual.getDataPrevisaoColheita();
        return new SituacaoTalhao(
                talhao.getId(),
                talhao.getNome(),
                talhao.getPropriedade().getId(),
                talhao.getPropriedade().getNome(),
                talhao.getArea(),
                ultima == null ? null : ultima.getId(),
                ultima == null ? null : ultima.getDataAnalise(),
                ultima == null ? null : ultima.getPh(),
                saturacaoBases,
                situacao,
                plantioAtual == null ? null : plantioAtual.getId(),
                plantioAtual == null ? null : plantioAtual.getCultura().getNome(),
                previsao == null ? null : ChronoUnit.DAYS.between(hoje, previsao)
        );
    }

    private boolean menorQue(BigDecimal valor, BigDecimal limite) {
        return valor != null && valor.compareTo(limite) < 0;
    }

    private boolean maiorQue(BigDecimal valor, BigDecimal limite) {
        return valor != null && valor.compareTo(limite) > 0;
    }
}
