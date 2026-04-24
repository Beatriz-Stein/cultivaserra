package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.PropriedadeRequest;
import br.com.cultivaserra.dto.PropriedadeResponse;
import br.com.cultivaserra.entity.Municipio;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.MunicipioRepository;
import br.com.cultivaserra.repository.PropriedadeRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PropriedadeService {

    private final PropriedadeRepository propriedadeRepository;
    private final MunicipioRepository municipioRepository;
    private final UsuarioService usuarioService;

    @Transactional
    public PropriedadeResponse criar(PropriedadeRequest request) {
        Usuario usuario = usuarioService.getUsuarioAutenticado();
        Municipio municipio = municipioRepository.findById(request.municipioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Município não encontrado."));

        Propriedade propriedade = Propriedade.builder()
                .usuario(usuario)
                .municipio(municipio)
                .nome(request.nome())
                .localizacao(request.localizacao())
                .areaTotal(request.areaTotal())
                .areaCultivavel(request.areaCultivavel())
                .altitude(request.altitude())
                .declividade(request.declividade())
                .observacoes(request.observacoes())
                .build();

        Propriedade salva = propriedadeRepository.save(propriedade);
        log.info("Propriedade criada: {} para usuário {}", salva.getNome(), usuario.getEmail());
        return toResponse(salva);
    }

    public List<PropriedadeResponse> listar() {
        return propriedadeRepository.findByUsuarioId(usuarioService.getUsuarioAutenticado().getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public PropriedadeResponse buscarPorId(Long id) {
        return toResponse(obterEntidadeDoUsuario(id));
    }

    @Transactional
    public PropriedadeResponse atualizar(Long id, PropriedadeRequest request) {
        Propriedade propriedade = obterEntidadeDoUsuario(id);
        Municipio municipio = municipioRepository.findById(request.municipioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Município não encontrado."));
        propriedade.setMunicipio(municipio);
        propriedade.setNome(request.nome());
        propriedade.setLocalizacao(request.localizacao());
        propriedade.setAreaTotal(request.areaTotal());
        propriedade.setAreaCultivavel(request.areaCultivavel());
        propriedade.setAltitude(request.altitude());
        propriedade.setDeclividade(request.declividade());
        propriedade.setObservacoes(request.observacoes());
        return toResponse(propriedadeRepository.save(propriedade));
    }

    @Transactional
    public void remover(Long id) {
        Propriedade propriedade = obterEntidadeDoUsuario(id);
        propriedadeRepository.delete(propriedade);
    }

    public Propriedade obterEntidadeDoUsuario(Long id) {
        Long usuarioId = usuarioService.getUsuarioAutenticado().getId();
        return propriedadeRepository.findById(id)
                .filter(propriedade -> propriedade.getUsuario().getId().equals(usuarioId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Propriedade não encontrada."));
    }

    public PropriedadeResponse toResponse(Propriedade propriedade) {
        return new PropriedadeResponse(
                propriedade.getId(),
                propriedade.getUsuario().getId(),
                propriedade.getMunicipio().getId(),
                propriedade.getMunicipio().getNome(),
                propriedade.getNome(),
                propriedade.getLocalizacao(),
                propriedade.getAreaTotal(),
                propriedade.getAreaCultivavel(),
                propriedade.getAltitude(),
                propriedade.getDeclividade(),
                propriedade.getObservacoes(),
                propriedade.getDataCriacao(),
                propriedade.getDataAtualizacao()
        );
    }
}
