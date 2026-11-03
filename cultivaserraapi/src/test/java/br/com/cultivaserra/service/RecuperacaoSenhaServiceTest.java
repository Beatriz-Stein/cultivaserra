package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.config.EmailProperties;
import br.com.cultivaserra.entity.TokenRecuperacaoSenha;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.repository.TokenRecuperacaoSenhaRepository;
import br.com.cultivaserra.repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

@ExtendWith(MockitoExtension.class)
class RecuperacaoSenhaServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private TokenRecuperacaoSenhaRepository tokenRepository;
    @Mock
    private PasswordEncoder passwordEncoder;
    @Mock
    private EmailService emailService;

    private RecuperacaoSenhaService service;
    private final Usuario maria = Usuario.builder().id(7L).nome("Maria").email("maria@exemplo.com").ativo(true).senha("antiga").build();

    @BeforeEach
    void setUp() {
        EmailProperties propriedades = new EmailProperties("cultivaserra@exemplo.com", "CultivaSerra", "https://cultivaserra.vercel.app/", null, false);
        service = new RecuperacaoSenhaService(usuarioRepository, tokenRepository, passwordEncoder, emailService, propriedades);
    }

    @Test
    void enviaUmLinkDeUsoUnicoEGuardaSoOHash() {
        when(usuarioRepository.findByEmail("maria@exemplo.com")).thenReturn(Optional.of(maria));
        when(emailService.configurado()).thenReturn(true);

        service.solicitar("  Maria@Exemplo.com ");

        ArgumentCaptor<TokenRecuperacaoSenha> salvo = ArgumentCaptor.forClass(TokenRecuperacaoSenha.class);
        verify(tokenRepository).save(salvo.capture());
        ArgumentCaptor<String> texto = ArgumentCaptor.forClass(String.class);
        verify(emailService).enviar(eq("maria@exemplo.com"), eq("Maria"), anyString(), anyString(), texto.capture());

        String codigo = texto.getValue().replaceAll("(?s).*redefinir-senha\\?token=(\\S+).*", "$1");
        assertThat(texto.getValue()).contains("https://cultivaserra.vercel.app/redefinir-senha?token=");
        assertThat(salvo.getValue().getTokenHash()).isEqualTo(RecuperacaoSenhaService.hash(codigo)).isNotEqualTo(codigo);
        assertThat(salvo.getValue().getExpiraEm()).isAfter(LocalDateTime.now().plusMinutes(59));
        verify(tokenRepository).deleteByUsuarioId(7L);
    }

    @Test
    void emailSemContaNaoRevelaNadaENaoEnvia() {
        when(usuarioRepository.findByEmail("ninguem@exemplo.com")).thenReturn(Optional.empty());

        service.solicitar("ninguem@exemplo.com");

        verify(tokenRepository, never()).save(any());
        verify(emailService, never()).enviar(anyString(), anyString(), anyString(), anyString(), anyString());
    }

    @Test
    void pedidosSeguidosNaoEnchemACaixaDeEmail() {
        when(usuarioRepository.findByEmail("maria@exemplo.com")).thenReturn(Optional.of(maria));
        when(tokenRepository.existsByUsuarioIdAndCriadoEmAfter(eq(7L), any())).thenReturn(true);

        service.solicitar("maria@exemplo.com");

        verify(tokenRepository, never()).save(any());
    }

    @Test
    void trocaASenhaEInvalidaOLink() {
        TokenRecuperacaoSenha token = token(LocalDateTime.now().plusMinutes(30), null);
        when(tokenRepository.findByTokenHash(RecuperacaoSenhaService.hash("codigo"))).thenReturn(Optional.of(token));
        when(passwordEncoder.encode("novaSenha1")).thenReturn("hash-da-nova");

        service.redefinir("codigo", "novaSenha1");

        assertThat(maria.getSenha()).isEqualTo("hash-da-nova");
        assertThat(token.getUsadoEm()).isNotNull();
    }

    @Test
    void linkVencidoOuJaUsadoNaoVale() {
        when(tokenRepository.findByTokenHash(RecuperacaoSenhaService.hash("vencido")))
                .thenReturn(Optional.of(token(LocalDateTime.now().minusMinutes(1), null)));
        when(tokenRepository.findByTokenHash(RecuperacaoSenhaService.hash("usado")))
                .thenReturn(Optional.of(token(LocalDateTime.now().plusMinutes(30), LocalDateTime.now().minusMinutes(5))));

        assertThatThrownBy(() -> service.redefinir("vencido", "novaSenha1")).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> service.redefinir("usado", "novaSenha1")).isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> service.redefinir("inventado", "novaSenha1")).isInstanceOf(RegraNegocioException.class);
        verify(passwordEncoder, never()).encode(anyString());
    }

    private TokenRecuperacaoSenha token(LocalDateTime expiraEm, LocalDateTime usadoEm) {
        return TokenRecuperacaoSenha.builder().id(1L).usuario(maria).tokenHash("x").criadoEm(LocalDateTime.now().minusMinutes(10))
                .expiraEm(expiraEm).usadoEm(usadoEm).build();
    }
}
