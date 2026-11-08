package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.UsuarioResponse;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.exception.AutenticacaoException;
import br.com.cultivaserra.repository.CulturaRepository;
import br.com.cultivaserra.repository.UsuarioRepository;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;
    private final CulturaRepository culturaRepository;

    public Usuario getUsuarioAutenticado() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || authentication.getName() == null) {
            throw new AutenticacaoException("Usuário autenticado não encontrado.");
        }

        return usuarioRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new AutenticacaoException("Usuário autenticado não encontrado."));
    }

    public UsuarioResponse me() {
        return usuarioMapper.toResponse(getUsuarioAutenticado());
    }

    /** Culturas que o produtor planta ou consegue plantar; vazia enquanto ele não marcar nenhuma. */
    @Transactional(readOnly = true)
    public List<Long> culturasQuePlanto() {
        return culturaRepository.idsDasCulturasDoUsuario(getUsuarioAutenticado().getId());
    }

    /** Substitui a lista inteira. Ids que não existem são ignorados. */
    @Transactional
    public List<Long> salvarCulturasQuePlanto(List<Long> culturaIds) {
        Long usuarioId = getUsuarioAutenticado().getId();
        Set<Long> validos = new LinkedHashSet<>();
        if (culturaIds != null && !culturaIds.isEmpty()) {
            culturaRepository.findAllById(culturaIds).forEach(cultura -> validos.add(cultura.getId()));
        }
        culturaRepository.apagarCulturasDoUsuario(usuarioId);
        validos.forEach(id -> culturaRepository.adicionarCulturaDoUsuario(usuarioId, id));
        return culturaRepository.idsDasCulturasDoUsuario(usuarioId);
    }
}
