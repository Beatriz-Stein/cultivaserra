package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.UsuarioResponse;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.exception.AutenticacaoException;
import br.com.cultivaserra.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final UsuarioMapper usuarioMapper;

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
}
