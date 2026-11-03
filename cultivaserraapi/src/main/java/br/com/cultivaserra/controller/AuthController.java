package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.EsqueciSenhaRequest;
import br.com.cultivaserra.dto.LoginRequest;
import br.com.cultivaserra.dto.LoginResponse;
import br.com.cultivaserra.dto.MensagemResponse;
import br.com.cultivaserra.dto.RedefinirSenhaRequest;
import br.com.cultivaserra.dto.RegistrarUsuarioRequest;
import br.com.cultivaserra.dto.UsuarioResponse;
import br.com.cultivaserra.service.AuthService;
import br.com.cultivaserra.service.RecuperacaoSenhaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final RecuperacaoSenhaService recuperacaoSenhaService;

    @PostMapping("/registrar")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResponse registrar(@Valid @RequestBody RegistrarUsuarioRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    public LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    /** Sempre a mesma resposta, exista ou não a conta, para não revelar quem está cadastrado. */
    @PostMapping("/esqueci-senha")
    public MensagemResponse esqueciSenha(@Valid @RequestBody EsqueciSenhaRequest request) {
        recuperacaoSenhaService.solicitar(request.email());
        return new MensagemResponse("Se este e-mail estiver cadastrado, enviamos um link para criar uma senha nova. Confira também a caixa de spam.");
    }

    @PostMapping("/redefinir-senha")
    public MensagemResponse redefinirSenha(@Valid @RequestBody RedefinirSenhaRequest request) {
        recuperacaoSenhaService.redefinir(request.token(), request.novaSenha());
        return new MensagemResponse("Senha alterada. Agora é só entrar com a senha nova.");
    }
}
