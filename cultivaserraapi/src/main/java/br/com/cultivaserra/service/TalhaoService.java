package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.TalhaoRequest;
import br.com.cultivaserra.dto.TalhaoResponse;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.entity.TipoIrrigacao;
import br.com.cultivaserra.entity.TipoSolo;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.TalhaoRepository;
import br.com.cultivaserra.repository.TipoIrrigacaoRepository;
import br.com.cultivaserra.repository.TipoSoloRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class TalhaoService {

    private final TalhaoRepository talhaoRepository;
    private final TipoSoloRepository tipoSoloRepository;
    private final TipoIrrigacaoRepository tipoIrrigacaoRepository;
    private final PropriedadeService propriedadeService;

    @Transactional
    public TalhaoResponse criar(Long propriedadeId, TalhaoRequest request) {
        Propriedade propriedade = propriedadeService.obterEntidadeDoUsuario(propriedadeId);
        Talhao talhao = Talhao.builder()
                .propriedade(propriedade)
                .nome(request.nome())
                .area(request.area())
                .tipoSolo(resolveTipoSolo(request.tipoSoloId()))
                .tipoIrrigacao(resolveTipoIrrigacao(request.tipoIrrigacaoId()))
                .altitude(request.altitude())
                .declividade(request.declividade())
                .exposicaoSolar(request.exposicaoSolar())
                .riscoErosao(request.riscoErosao())
                .observacoes(request.observacoes())
                .build();
        return toResponse(talhaoRepository.save(talhao));
    }

    public List<TalhaoResponse> listarPorPropriedade(Long propriedadeId) {
        propriedadeService.obterEntidadeDoUsuario(propriedadeId);
        return talhaoRepository.findByPropriedadeId(propriedadeId).stream().map(this::toResponse).toList();
    }

    public TalhaoResponse buscarPorId(Long id) {
        return toResponse(obterEntidadeDoUsuario(id));
    }

    @Transactional
    public TalhaoResponse atualizar(Long id, TalhaoRequest request) {
        Talhao talhao = obterEntidadeDoUsuario(id);
        talhao.setNome(request.nome());
        talhao.setArea(request.area());
        talhao.setTipoSolo(resolveTipoSolo(request.tipoSoloId()));
        talhao.setTipoIrrigacao(resolveTipoIrrigacao(request.tipoIrrigacaoId()));
        talhao.setAltitude(request.altitude());
        talhao.setDeclividade(request.declividade());
        talhao.setExposicaoSolar(request.exposicaoSolar());
        talhao.setRiscoErosao(request.riscoErosao());
        talhao.setObservacoes(request.observacoes());
        return toResponse(talhaoRepository.save(talhao));
    }

    @Transactional
    public void remover(Long id) {
        talhaoRepository.delete(obterEntidadeDoUsuario(id));
    }

    public Talhao obterEntidadeDoUsuario(Long id) {
        Talhao talhao = talhaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Talhão não encontrado."));
        propriedadeService.obterEntidadeDoUsuario(talhao.getPropriedade().getId());
        return talhao;
    }

    public TalhaoResponse toResponse(Talhao talhao) {
        return new TalhaoResponse(
                talhao.getId(),
                talhao.getPropriedade().getId(),
                talhao.getNome(),
                talhao.getArea(),
                talhao.getTipoSolo() != null ? talhao.getTipoSolo().getId() : null,
                talhao.getTipoSolo() != null ? talhao.getTipoSolo().getNome() : null,
                talhao.getTipoIrrigacao() != null ? talhao.getTipoIrrigacao().getId() : null,
                talhao.getTipoIrrigacao() != null ? talhao.getTipoIrrigacao().getNome() : null,
                talhao.getAltitude(),
                talhao.getDeclividade(),
                talhao.getExposicaoSolar() != null ? talhao.getExposicaoSolar().name() : null,
                talhao.getRiscoErosao() != null ? talhao.getRiscoErosao().name() : null,
                talhao.getObservacoes(),
                talhao.getDataCriacao(),
                talhao.getDataAtualizacao()
        );
    }

    private TipoSolo resolveTipoSolo(Long id) {
        if (id == null) {
            return null;
        }
        return tipoSoloRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de solo não encontrado."));
    }

    private TipoIrrigacao resolveTipoIrrigacao(Long id) {
        if (id == null) {
            return null;
        }
        return tipoIrrigacaoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tipo de irrigação não encontrado."));
    }
}
