package br.com.cultivaserra.exception;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.HttpMediaTypeNotSupportedException;

class GlobalExceptionHandlerTest {

    @Test
    void jsonMalformadoEErroDeQuemEnviouNaoDoServidor() {
        // Antes caía no tratamento genérico: 500 e a mensagem técnica do Jackson ("Invalid UTF-8 middle byte...").
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/registrar");
        HttpMessageNotReadableException erro = new HttpMessageNotReadableException(
                "JSON parse error: Invalid UTF-8 middle byte 0xe3", new MockHttpInputMessage(new byte[0]));

        ResponseEntity<ApiErrorResponse> resposta = new GlobalExceptionHandler().handleNotReadable(erro, request);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(resposta.getBody().mensagem()).doesNotContain("UTF-8").contains("formato");
    }

    @Test
    void envioSemTipoDeConteudoNaoEErroDoServidor() {
        // Visto em produção: POST sem "Content-Type" respondia 500.
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login");
        HttpMediaTypeNotSupportedException erro = new HttpMediaTypeNotSupportedException("Content-Type 'application/octet-stream' is not supported");

        ResponseEntity<ApiErrorResponse> resposta = new GlobalExceptionHandler().handleMediaType(erro, request);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.UNSUPPORTED_MEDIA_TYPE);
        assertThat(resposta.getBody().mensagem()).contains("formato");
    }
}
