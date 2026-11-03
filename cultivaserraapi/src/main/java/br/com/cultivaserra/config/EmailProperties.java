package br.com.cultivaserra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Envio de e-mail (recuperação de senha). Com {@code brevoApiKey}, usa a API HTTP da Brevo (funciona em
 * hospedagens que bloqueiam SMTP); sem ela, usa o SMTP de {@code spring.mail.*}. Sem nenhum dos dois, o
 * e-mail não sai: em desenvolvimento, {@code mostrarLinkNoLog} escreve o link no log da API para testes.
 *
 * @param remetente       e-mail que aparece como remetente (precisa estar verificado no provedor)
 * @param nomeRemetente   nome que aparece como remetente
 * @param urlFrontend     endereço das telas, usado para montar o link (ex.: https://cultivaserra.vercel.app)
 */
@ConfigurationProperties(prefix = "app.email")
public record EmailProperties(
        String remetente,
        String nomeRemetente,
        String urlFrontend,
        String brevoApiKey,
        boolean mostrarLinkNoLog
) {
    public String nomeRemetente() {
        return nomeRemetente == null || nomeRemetente.isBlank() ? "CultivaSerra" : nomeRemetente;
    }

    public String urlFrontend() {
        String url = urlFrontend == null || urlFrontend.isBlank() ? "http://localhost:5173" : urlFrontend;
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}
