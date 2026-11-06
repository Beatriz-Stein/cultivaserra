package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.PlantioEncerramentoRequest;
import br.com.cultivaserra.dto.PlantioOcorrenciaRequest;
import br.com.cultivaserra.dto.PlantioOcorrenciaResponse;
import br.com.cultivaserra.dto.PlantioRequest;
import br.com.cultivaserra.dto.PlantioResponse;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.PlantioOcorrencia;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.enums.StatusPlantioEnum;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.repository.CulturaRepository;
import br.com.cultivaserra.repository.PlantioOcorrenciaRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PlantioService {

    private final PlantioRepository plantioRepository;
    private final PlantioOcorrenciaRepository ocorrenciaRepository;
    private final CulturaRepository culturaRepository;
    private final TalhaoService talhaoService;
    private final UsuarioService usuarioService;

    @Transactional
    public PlantioResponse criar(Long talhaoId, PlantioRequest request) {
        Talhao talhao = talhaoService.obterEntidadeDoUsuario(talhaoId);
        Cultura cultura = obterCultura(request.culturaId());
        validar(talhao, request);

        Plantio plantio = Plantio.builder()
                .talhao(talhao)
                .cultura(cultura)
                .dataInicio(request.dataInicio())
                .dataPrevisaoColheita(previsaoColheita(request, cultura))
                .areaPlantada(request.areaPlantada())
                .produtividadeEsperada(request.produtividadeEsperada())
                .observacoes(request.observacoes())
                .status(request.dataInicio().isAfter(LocalDate.now()) ? StatusPlantioEnum.PLANEJADO : StatusPlantioEnum.EM_ANDAMENTO)
                .build();

        return toResponse(plantioRepository.save(plantio), false);
    }

    @Transactional(readOnly = true)
    public List<PlantioResponse> listarDoUsuario() {
        Long usuarioId = usuarioService.getUsuarioAutenticado().getId();
        return plantioRepository.findByTalhaoPropriedadeUsuarioIdOrderByDataInicioDesc(usuarioId)
                .stream()
                .map(plantio -> toResponse(plantio, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<PlantioResponse> listarPorTalhao(Long talhaoId) {
        talhaoService.obterEntidadeDoUsuario(talhaoId);
        return plantioRepository.findByTalhaoIdOrderByDataInicioDesc(talhaoId)
                .stream()
                .map(plantio -> toResponse(plantio, false))
                .toList();
    }

    @Transactional(readOnly = true)
    public PlantioResponse buscarPorId(Long id) {
        return toResponse(obterEntidadeDoUsuario(id), true);
    }

    @Transactional
    public PlantioResponse atualizar(Long id, PlantioRequest request) {
        Plantio plantio = obterEntidadeDoUsuario(id);
        Cultura cultura = obterCultura(request.culturaId());
        validar(plantio.getTalhao(), request);

        plantio.setCultura(cultura);
        plantio.setDataInicio(request.dataInicio());
        plantio.setDataPrevisaoColheita(previsaoColheita(request, cultura));
        plantio.setAreaPlantada(request.areaPlantada());
        plantio.setProdutividadeEsperada(request.produtividadeEsperada());
        plantio.setObservacoes(request.observacoes());
        if (!plantio.getStatus().isEncerrado()) {
            plantio.setStatus(request.dataInicio().isAfter(LocalDate.now()) ? StatusPlantioEnum.PLANEJADO : StatusPlantioEnum.EM_ANDAMENTO);
        }
        return toResponse(plantioRepository.save(plantio), true);
    }

    @Transactional
    public PlantioResponse encerrar(Long id, PlantioEncerramentoRequest request) {
        Plantio plantio = obterEntidadeDoUsuario(id);

        if (!request.status().isEncerrado()) {
            throw new RegraNegocioException("Para encerrar, informe se o plantio foi colhido ou perdido.");
        }
        if (request.dataFim().isBefore(plantio.getDataInicio())) {
            throw new RegraNegocioException("A data de encerramento não pode ser anterior à data do plantio.");
        }
        if (request.dataFim().isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data de encerramento não pode estar no futuro.");
        }

        plantio.setStatus(request.status());
        plantio.setDataFim(request.dataFim());
        plantio.setProdutividade(request.produtividade());
        if (request.observacoes() != null && !request.observacoes().isBlank()) {
            plantio.setObservacoes(request.observacoes());
        }
        return toResponse(plantioRepository.save(plantio), true);
    }

    @Transactional
    public void remover(Long id) {
        Plantio plantio = obterEntidadeDoUsuario(id);
        ocorrenciaRepository.deleteByPlantioId(plantio.getId());
        plantioRepository.delete(plantio);
    }

    @Transactional
    public PlantioOcorrenciaResponse registrarOcorrencia(Long plantioId, PlantioOcorrenciaRequest request) {
        Plantio plantio = obterEntidadeDoUsuario(plantioId);

        if (request.dataOcorrencia().isAfter(LocalDate.now())) {
            throw new RegraNegocioException("A data da ocorrência não pode estar no futuro.");
        }

        PlantioOcorrencia ocorrencia = PlantioOcorrencia.builder()
                .plantio(plantio)
                .tipo(request.tipo())
                .dataOcorrencia(request.dataOcorrencia())
                .descricao(request.descricao().trim())
                .dataRegistro(LocalDateTime.now())
                .build();
        return toOcorrenciaResponse(ocorrenciaRepository.save(ocorrencia));
    }

    @Transactional
    public void removerOcorrencia(Long plantioId, Long ocorrenciaId) {
        obterEntidadeDoUsuario(plantioId);
        PlantioOcorrencia ocorrencia = ocorrenciaRepository.findById(ocorrenciaId)
                .filter(item -> item.getPlantio().getId().equals(plantioId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ocorrência não encontrada."));
        ocorrenciaRepository.delete(ocorrencia);
    }

    public Plantio obterEntidadeDoUsuario(Long id) {
        Plantio plantio = plantioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plantio não encontrado."));
        talhaoService.obterEntidadeDoUsuario(plantio.getTalhao().getId());
        return plantio;
    }

    /** Um plantio planejado passa a estar em andamento quando a data de início chega. */
    public static StatusPlantioEnum statusAtual(Plantio plantio) {
        if (plantio.getStatus() == StatusPlantioEnum.PLANEJADO && !plantio.getDataInicio().isAfter(LocalDate.now())) {
            return StatusPlantioEnum.EM_ANDAMENTO;
        }
        return plantio.getStatus();
    }

    private void validar(Talhao talhao, PlantioRequest request) {
        if (request.dataPrevisaoColheita() != null && request.dataPrevisaoColheita().isBefore(request.dataInicio())) {
            throw new RegraNegocioException("A previsão de colheita não pode ser anterior à data do plantio.");
        }
        if (request.areaPlantada() != null && talhao.getArea() != null && request.areaPlantada().compareTo(talhao.getArea()) > 0) {
            throw new RegraNegocioException("A área plantada não pode ser maior que a área do talhão (" + talhao.getArea() + " ha).");
        }
    }

    private LocalDate previsaoColheita(PlantioRequest request, Cultura cultura) {
        if (request.dataPrevisaoColheita() != null) {
            return request.dataPrevisaoColheita();
        }
        return cultura.getCicloDias() == null ? null : request.dataInicio().plusDays(cultura.getCicloDias());
    }

    private Cultura obterCultura(Long culturaId) {
        return culturaRepository.findById(culturaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cultura não encontrada."));
    }

    private PlantioResponse toResponse(Plantio plantio, boolean incluirOcorrencias) {
        LocalDate hoje = LocalDate.now();
        StatusPlantioEnum status = statusAtual(plantio);
        boolean encerrado = status.isEncerrado();
        LocalDate previsao = plantio.getDataPrevisaoColheita();

        List<PlantioOcorrenciaResponse> ocorrencias = ocorrenciaRepository.findByPlantioIdOrderByDataOcorrenciaDescIdDesc(plantio.getId())
                .stream()
                .map(this::toOcorrenciaResponse)
                .toList();

        LocalDate referencia = encerrado && plantio.getDataFim() != null ? plantio.getDataFim() : hoje;
        Integer diasDesdePlantio = (int) ChronoUnit.DAYS.between(plantio.getDataInicio(), referencia);
        Integer diasParaColheita = encerrado || previsao == null ? null : (int) ChronoUnit.DAYS.between(hoje, previsao);

        return new PlantioResponse(
                plantio.getId(),
                plantio.getTalhao().getId(),
                plantio.getTalhao().getNome(),
                plantio.getTalhao().getPropriedade().getId(),
                plantio.getTalhao().getPropriedade().getNome(),
                plantio.getCultura().getId(),
                plantio.getCultura().getNome(),
                plantio.getDataInicio(),
                previsao,
                plantio.getDataFim(),
                plantio.getAreaPlantada(),
                plantio.getProdutividade(),
                plantio.getProdutividadeEsperada(),
                status,
                status.getDescricao(),
                plantio.getObservacoes(),
                diasDesdePlantio,
                diasParaColheita,
                progresso(plantio, status, hoje),
                !encerrado && previsao != null && previsao.isBefore(hoje),
                ocorrencias.size(),
                ocorrencias.isEmpty() ? null : ocorrencias.getFirst(),
                incluirOcorrencias ? ocorrencias : List.of()
        );
    }

    private Integer progresso(Plantio plantio, StatusPlantioEnum status, LocalDate hoje) {
        if (status.isEncerrado()) {
            return 100;
        }
        LocalDate previsao = plantio.getDataPrevisaoColheita();
        if (previsao == null) {
            return null;
        }
        long total = ChronoUnit.DAYS.between(plantio.getDataInicio(), previsao);
        long decorrido = ChronoUnit.DAYS.between(plantio.getDataInicio(), hoje);
        if (total <= 0) {
            return decorrido >= 0 ? 100 : 0;
        }
        return (int) Math.max(0, Math.min(100, decorrido * 100 / total));
    }

    private PlantioOcorrenciaResponse toOcorrenciaResponse(PlantioOcorrencia ocorrencia) {
        return new PlantioOcorrenciaResponse(
                ocorrencia.getId(),
                ocorrencia.getTipo(),
                ocorrencia.getTipo().getDescricao(),
                ocorrencia.getDataOcorrencia(),
                ocorrencia.getDescricao(),
                ocorrencia.getDataRegistro()
        );
    }
}
