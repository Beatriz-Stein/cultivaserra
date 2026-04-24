package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.LoginRequest;
import br.com.cultivaserra.dto.LoginResponse;
import br.com.cultivaserra.dto.RegistrarUsuarioRequest;
import br.com.cultivaserra.dto.UsuarioResponse;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.exception.AutenticacaoException;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.repository.UsuarioRepository;
import br.com.cultivaserra.security.JwtService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UsuarioMapper usuarioMapper;

    public UsuarioResponse registrar(RegistrarUsuarioRequest request) {
        if (usuarioRepository.existsByEmail(request.email())) {
            throw new RegraNegocioException("Já existe um usuário cadastrado com este e-mail.");
        }

        Usuario usuario = Usuario.builder()
                .nome(request.nome())
                .email(request.email().toLowerCase())
                .senha(passwordEncoder.encode(request.senha()))
                .perfil(request.perfil())
                .ativo(Boolean.TRUE)
                .build();

        Usuario salvo = usuarioRepository.save(usuario);
        log.info("Usuário registrado com sucesso: {}", salvo.getEmail());
        return usuarioMapper.toResponse(salvo);
    }

    public LoginResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email().toLowerCase(), request.senha()));
        } catch (Exception ex) {
            throw new AutenticacaoException("Credenciais inválidas.");
        }

        Usuario usuario = usuarioRepository.findByEmail(request.email().toLowerCase())
                .orElseThrow(() -> new AutenticacaoException("Usuário não encontrado."));

        String token = jwtService.generateToken(usuario);
        log.info("Login realizado com sucesso para {}", usuario.getEmail());
        return new LoginResponse(token, usuarioMapper.toResponse(usuario));
    }
}
