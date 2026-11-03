package br.com.cultivaserra.service;

import br.com.cultivaserra.config.EmailProperties;
import jakarta.mail.internet.MimeMessage;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.MediaType;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

/** Envia e-mails pela API da Brevo ou por SMTP, conforme {@link EmailProperties}. */
@Service
public class EmailService {

    private final EmailProperties propriedades;
    private final ObjectProvider<JavaMailSender> smtp;
    private final RestClient brevo;

    public EmailService(EmailProperties propriedades, ObjectProvider<JavaMailSender> smtp) {
        this.propriedades = propriedades;
        this.smtp = smtp;
        this.brevo = RestClient.builder().baseUrl("https://api.brevo.com/v3").build();
    }

    /** O envio está configurado (Brevo ou SMTP)? */
    public boolean configurado() {
        return temTexto(propriedades.brevoApiKey()) || smtp.getIfAvailable() != null;
    }

    public void enviar(String para, String nome, String assunto, String html, String texto) {
        if (temTexto(propriedades.brevoApiKey())) {
            brevo.post()
                    .uri("/smtp/email")
                    .header("api-key", propriedades.brevoApiKey())
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(Map.of(
                            "sender", Map.of("name", propriedades.nomeRemetente(), "email", propriedades.remetente()),
                            "to", List.of(Map.of("email", para, "name", nome)),
                            "subject", assunto,
                            "htmlContent", html,
                            "textContent", texto))
                    .retrieve()
                    .toBodilessEntity();
            return;
        }
        JavaMailSender sender = smtp.getIfAvailable();
        if (sender == null) {
            throw new IllegalStateException("Envio de e-mail não configurado.");
        }
        try {
            MimeMessage mensagem = sender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mensagem, true, StandardCharsets.UTF_8.name());
            helper.setFrom(propriedades.remetente(), propriedades.nomeRemetente());
            helper.setTo(para);
            helper.setSubject(assunto);
            helper.setText(texto, html);
            sender.send(mensagem);
        } catch (Exception e) {
            throw new IllegalStateException("Não foi possível enviar o e-mail.", e);
        }
    }

    private static boolean temTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
