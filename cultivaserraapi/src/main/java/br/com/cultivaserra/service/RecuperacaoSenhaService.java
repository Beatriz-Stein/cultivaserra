package br.com.cultivaserra.service;

import br.com.cultivaserra.config.EmailProperties;
import br.com.cultivaserra.entity.TokenRecuperacaoSenha;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.repository.TokenRecuperacaoSenhaRepository;
import br.com.cultivaserra.repository.UsuarioRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;

/**
 * "Esqueci minha senha": envia por e-mail um link de uso único, válido por 1 hora.
 *
 * A resposta é sempre a mesma, exista ou não o e-mail, para ninguém descobrir quem tem conta. Guardamos só o
 * hash do código; um pedido novo invalida os anteriores; e há um intervalo mínimo entre pedidos para evitar
 * que alguém encha a caixa de e-mail de outra pessoa.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecuperacaoSenhaService {

    static final int VALIDADE_MINUTOS = 60;
    static final int INTERVALO_MINIMO_MINUTOS = 2;
    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final UsuarioRepository usuarioRepository;
    private final TokenRecuperacaoSenhaRepository tokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;
    private final EmailProperties emailProperties;

    @Transactional
    public void solicitar(String email) {
        Usuario usuario = usuarioRepository.findByEmail(email.trim().toLowerCase(Locale.ROOT)).orElse(null);
        if (usuario == null || !Boolean.TRUE.equals(usuario.getAtivo())) {
            log.info("Pedido de troca de senha para um e-mail sem conta ativa.");
            return;
        }
        LocalDateTime agora = LocalDateTime.now();
        if (tokenRepository.existsByUsuarioIdAndCriadoEmAfter(usuario.getId(), agora.minusMinutes(INTERVALO_MINIMO_MINUTOS))) {
            log.info("Pedido de troca de senha repetido em menos de {} minutos para o usuário {}; ignorado.", INTERVALO_MINIMO_MINUTOS, usuario.getId());
            return;
        }

        String codigo = gerarCodigo();
        tokenRepository.deleteByUsuarioId(usuario.getId());
        tokenRepository.save(TokenRecuperacaoSenha.builder()
                .usuario(usuario)
                .tokenHash(hash(codigo))
                .criadoEm(agora)
                .expiraEm(agora.plusMinutes(VALIDADE_MINUTOS))
                .build());

        String link = emailProperties.urlFrontend() + "/redefinir-senha?token=" + codigo;
        if (!emailService.configurado()) {
            if (emailProperties.mostrarLinkNoLog()) {
                log.warn("E-mail não configurado. Link de troca de senha (só para testes): {}", link);
            } else {
                log.error("E-mail não configurado: não foi possível enviar o link de troca de senha ao usuário {}.", usuario.getId());
            }
            return;
        }
        try {
            emailService.enviar(usuario.getEmail(), usuario.getNome(), "CultivaSerra: troca de senha",
                    html(usuario.getNome(), link), texto(usuario.getNome(), link));
            log.info("Link de troca de senha enviado ao usuário {}.", usuario.getId());
        } catch (Exception e) {
            log.error("Falha ao enviar o link de troca de senha ao usuário {}: {}", usuario.getId(), e.getMessage());
        }
    }

    @Transactional
    public void redefinir(String codigo, String novaSenha) {
        TokenRecuperacaoSenha token = tokenRepository.findByTokenHash(hash(codigo))
                .filter(t -> t.getUsadoEm() == null && t.getExpiraEm().isAfter(LocalDateTime.now()))
                .orElseThrow(() -> new RegraNegocioException(
                        "Este link de troca de senha não vale mais. Peça um novo em \"Esqueci minha senha\"."));

        Usuario usuario = token.getUsuario();
        usuario.setSenha(passwordEncoder.encode(novaSenha));
        usuarioRepository.save(usuario);
        token.setUsadoEm(LocalDateTime.now());
        tokenRepository.save(token);
        log.info("Senha trocada pelo link de recuperação para o usuário {}.", usuario.getId());
    }

    static String gerarCodigo() {
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    static String hash(String codigo) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(codigo.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static String texto(String nome, String link) {
        return "Olá, " + nome + "!\n\n"
                + "Recebemos um pedido para trocar a senha da sua conta no CultivaSerra.\n"
                + "Para criar uma senha nova, abra o link abaixo (ele vale por 1 hora e só pode ser usado uma vez):\n\n"
                + link + "\n\n"
                + "Se não foi você, ignore este e-mail: sua senha continua a mesma.\n";
    }

    private static String html(String nome, String link) {
        String linkSeguro = HtmlUtils.htmlEscape(link);
        return "<div style=\"font-family:Arial,sans-serif;max-width:520px;color:#1f3a2b;line-height:1.5\">"
                + "<h2 style=\"color:#2f5a3a\">CultivaSerra</h2>"
                + "<p>Olá, " + HtmlUtils.htmlEscape(nome) + "!</p>"
                + "<p>Recebemos um pedido para trocar a senha da sua conta.</p>"
                + "<p><a href=\"" + linkSeguro + "\" style=\"display:inline-block;background:#2f5a3a;color:#fff;padding:12px 22px;"
                + "border-radius:999px;text-decoration:none;font-weight:bold\">Criar senha nova</a></p>"
                + "<p style=\"font-size:13px;color:#5b6b60\">O link vale por 1 hora e só pode ser usado uma vez. "
                + "Se o botão não abrir, copie este endereço no navegador:<br>" + linkSeguro + "</p>"
                + "<p style=\"font-size:13px;color:#5b6b60\">Se não foi você, ignore este e-mail: sua senha continua a mesma.</p>"
                + "</div>";
    }
}
