package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.RecomendacaoAgricolaRequestDTO;
import br.com.cultivaserra.dto.RecomendacaoAgricolaResponseDTO;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Municipio;
import br.com.cultivaserra.entity.RegiaoAgricola;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.MunicipioRepository;
import br.com.cultivaserra.repository.RegiaoAgricolaRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RecomendacaoAgricolaInteligenteService {

    private final RegiaoAgricolaRepository regiaoAgricolaRepository;
    private final MunicipioRepository municipioRepository;
    private final AnaliseSoloRepository analiseSoloRepository;
    private final MunicipioRegiaoAgricolaService municipioRegiaoAgricolaService;
    private final TalhaoService talhaoService;

    public RecomendacaoAgricolaResponseDTO gerar(RecomendacaoAgricolaRequestDTO request) {
        RecomendacaoInput input = montarInput(request);
        PerfilRegional perfil = perfilRegional(input.regiaoAgricola().getNome());
        List<String> observacoesFertilidade = observacoesFertilidade(input);
        boolean necessidadeCalagem = menorQue(input.ph(), "5.5") || menorQue(input.saturacaoBases(), "50");
        boolean atencaoAluminio = maiorQue(input.saturacaoAluminio(), "20") || maiorQue(input.aluminio(), "0.5");

        List<String> atencao = new ArrayList<>(perfil.culturasComAtencao());
        List<String> naoRecomendadas = new ArrayList<>();
        if (input.culturaPretendida() != null && !input.culturaPretendida().isBlank()
                && !contemIgnorandoCaixa(perfil.culturasRecomendadas(), input.culturaPretendida())) {
            atencao.add(input.culturaPretendida() + " exige validação local antes de implantação nesta região.");
        }
        if (menorQue(input.ph(), "5.0") || maiorQue(input.saturacaoAluminio(), "30")) {
            naoRecomendadas.add("Culturas sensíveis à acidez sem correção prévia do solo");
        }

        return new RecomendacaoAgricolaResponseDTO(
                input.regiaoAgricola().getId(),
                input.regiaoAgricola().getNome(),
                perfil.culturasRecomendadas(),
                atencao,
                naoRecomendadas,
                perfil.justificativaTecnica(),
                observacoesFertilidade,
                necessidadeCalagem,
                atencaoAluminio,
                montarTextoAgricultor(input, perfil, necessidadeCalagem, atencaoAluminio)
        );
    }

    private RecomendacaoInput montarInput(RecomendacaoAgricolaRequestDTO request) {
        AnaliseSolo analise = null;
        if (request.analiseSoloId() != null) {
            analise = analiseSoloRepository.findById(request.analiseSoloId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Análise de solo não encontrada."));

            talhaoService.obterEntidadeDoUsuario(analise.getTalhao().getId());
        }

        Municipio municipio = null;
        if (request.municipioId() != null) {
            municipio = municipioRepository.findById(request.municipioId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Município não encontrado."));
        } else if (analise != null) {
            municipio = analise.getTalhao().getPropriedade().getMunicipio();
        }

        RegiaoAgricola regiaoAgricola;
        if (request.regiaoAgricolaId() != null) {
            regiaoAgricola = regiaoAgricolaRepository.findById(request.regiaoAgricolaId())
                    .orElseThrow(() -> new RecursoNaoEncontradoException("Região agrícola não encontrada."));
        } else if (municipio != null) {
            regiaoAgricola = municipioRegiaoAgricolaService.obterRegiaoAtivaDoMunicipio(municipio.getId());
        } else {
            throw new RecursoNaoEncontradoException("Informe município ou região agrícola para gerar a recomendação.");
        }

        return new RecomendacaoInput(
                municipio,
                regiaoAgricola,
                primeiro(request.tipoSolo(), analise != null && analise.getTalhao().getTipoSolo() != null ? analise.getTalhao().getTipoSolo().getNome() : null),
                primeiro(request.ph(), analise != null ? analise.getPh() : null),
                primeiro(request.aluminio(), analise != null ? analise.getAluminio() : null),
                primeiro(request.calcio(), analise != null ? analise.getCalcio() : null),
                primeiro(request.magnesio(), analise != null ? analise.getMagnesio() : null),
                primeiro(request.potassio(), analise != null ? analise.getPotassio() : null),
                primeiro(request.fosforo(), analise != null ? analise.getFosforo() : null),
                primeiro(request.materiaOrganica(), analise != null ? analise.getMateriaOrganica() : null),
                request.saturacaoBases(),
                request.saturacaoAluminio(),
                primeiro(request.ctc(), analise != null ? analise.getCtcTotal() : null),
                primeiro(request.altitude(), analise != null ? analise.getTalhao().getAltitude() : municipio != null ? municipio.getAltitudeMedia() : null),
                request.culturaPretendida()
        );
    }

    private PerfilRegional perfilRegional(String nome) {
        String chave = nome == null ? "" : nome.toUpperCase();
        if (chave.contains("CAPARAO") || chave.contains("CAPARAÓ")) {
            return new PerfilRegional(
                    List.of("Café arábica", "Cafés especiais", "Fruticultura de clima frio", "Pecuária leiteira"),
                    List.of("Hortaliças em áreas com declividade elevada", "Culturas sensíveis ao alumínio"),
                    "Região de altitude elevada e clima mais frio, favorável a café arábica, cafés especiais e sistemas de clima frio."
            );
        }
        if (chave.contains("SERRANA_CENTRAL")) {
            return new PerfilRegional(
                    List.of("Hortaliças", "Café arábica", "Flores", "Fruticultura", "Avicultura", "Agroturismo"),
                    List.of("Hortaliças sem boa correção de solo", "Cultivos intensivos em áreas sem conservação"),
                    "Região de agricultura familiar forte, clima ameno e alta diversidade produtiva."
            );
        }
        if (chave.contains("SERRANA_NORTE")) {
            return new PerfilRegional(
                    List.of("Café arábica em áreas altas", "Café conilon em áreas mais quentes", "Fruticultura", "Pecuária"),
                    List.of("Café arábica em baixa altitude", "Conilon em áreas frias"),
                    "Região de transição climática, exigindo escolha da cultura conforme altitude, temperatura e disponibilidade de água."
            );
        }
        if (chave.contains("SERRANA_SUL")) {
            return new PerfilRegional(
                    List.of("Café", "Pecuária leiteira", "Cana-de-açúcar", "Culturas adaptadas à transição climática"),
                    List.of("Cultivos sensíveis a variações de altitude", "Culturas em encostas sem controle de erosão"),
                    "Região de transição para clima mais quente, com sistemas produtivos diversificados."
            );
        }
        return new PerfilRegional(
                List.of("Café", "Fruticultura", "Hortaliças", "Pecuária"),
                List.of("Culturas sem validação local de solo e altitude"),
                "Região agrícola sem perfil detalhado; a recomendação usa regras gerais de solo e adaptação regional."
        );
    }

    private List<String> observacoesFertilidade(RecomendacaoInput input) {
        List<String> observacoes = new ArrayList<>();
        if (menorQue(input.ph(), "5.5")) observacoes.add("pH abaixo de 5,5 indica acidez elevada e possível necessidade de calagem.");
        if (menorQue(input.saturacaoBases(), "50")) observacoes.add("V% abaixo de 50 indica baixa saturação por bases.");
        if (maiorQue(input.saturacaoAluminio(), "20")) observacoes.add("m% acima de 20 indica risco por alumínio.");
        if (menorQue(input.materiaOrganica(), "1.5")) observacoes.add("Matéria orgânica baixa; recomenda-se cobertura vegetal, compostagem e manejo conservacionista.");
        if (menorQue(input.fosforo(), "8")) observacoes.add("Fósforo baixo; avaliar fosfatagem conforme cultura e laudo técnico.");
        if (menorQue(input.potassio(), "60")) observacoes.add("Potássio baixo; avaliar adubação potássica conforme cultura e produtividade esperada.");
        if (observacoes.isEmpty()) observacoes.add("Indicadores informados não apontam restrição crítica geral, mas devem ser avaliados por responsável técnico.");
        return observacoes;
    }

    private String montarTextoAgricultor(RecomendacaoInput input, PerfilRegional perfil, boolean necessidadeCalagem, boolean atencaoAluminio) {
        String municipio = input.municipio() != null ? " em " + input.municipio().getNome() : "";
        StringBuilder texto = new StringBuilder("Para a região ").append(input.regiaoAgricola().getNome()).append(municipio)
                .append(", as opções com melhor aderência inicial são ")
                .append(String.join(", ", perfil.culturasRecomendadas())).append(".");
        if (necessidadeCalagem) {
            texto.append(" Há indicativo de avaliar calagem antes do plantio.");
        }
        if (atencaoAluminio) {
            texto.append(" O alumínio merece atenção porque pode limitar o desenvolvimento das raízes.");
        }
        texto.append(" Esta recomendação é apoio à decisão e não substitui laudo ou orientação de engenheiro agrônomo.");
        return texto.toString();
    }

    private boolean contemIgnorandoCaixa(List<String> valores, String busca) {
        String termo = busca.toLowerCase();
        return valores.stream().anyMatch(valor -> valor.toLowerCase().contains(termo) || termo.contains(valor.toLowerCase()));
    }

    private boolean menorQue(BigDecimal valor, String limite) {
        return valor != null && valor.compareTo(new BigDecimal(limite)) < 0;
    }

    private boolean maiorQue(BigDecimal valor, String limite) {
        return valor != null && valor.compareTo(new BigDecimal(limite)) > 0;
    }

    private <T> T primeiro(T principal, T fallback) {
        return principal != null ? principal : fallback;
    }

    private record PerfilRegional(List<String> culturasRecomendadas, List<String> culturasComAtencao, String justificativaTecnica) {
    }

    private record RecomendacaoInput(
            Municipio municipio,
            RegiaoAgricola regiaoAgricola,
            String tipoSolo,
            BigDecimal ph,
            BigDecimal aluminio,
            BigDecimal calcio,
            BigDecimal magnesio,
            BigDecimal potassio,
            BigDecimal fosforo,
            BigDecimal materiaOrganica,
            BigDecimal saturacaoBases,
            BigDecimal saturacaoAluminio,
            BigDecimal ctc,
            BigDecimal altitude,
            String culturaPretendida
    ) {
    }
}
