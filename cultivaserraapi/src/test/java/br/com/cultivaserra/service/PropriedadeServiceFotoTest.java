package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import br.com.cultivaserra.exception.RegraNegocioException;
import org.junit.jupiter.api.Test;

class PropriedadeServiceFotoTest {

    @Test
    void deveAceitarFotoSugeridaEFotoEnviada() {
        assertThat(PropriedadeService.validarFoto("sugerida:cafezal")).isEqualTo("sugerida:cafezal");
        assertThat(PropriedadeService.validarFoto("data:image/jpeg;base64,/9j/4AAQSkZJRg==")).startsWith("data:image/jpeg");
    }

    @Test
    void deveTratarFotoVaziaComoSemFoto() {
        assertThat(PropriedadeService.validarFoto(null)).isNull();
        assertThat(PropriedadeService.validarFoto("  ")).isNull();
    }

    @Test
    void deveRecusarConteudoQueNaoEImagem() {
        assertThatThrownBy(() -> PropriedadeService.validarFoto("data:text/html;base64,PHNjcmlwdD4="))
                .isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> PropriedadeService.validarFoto("javascript:alert(1)"))
                .isInstanceOf(RegraNegocioException.class);
        assertThatThrownBy(() -> PropriedadeService.validarFoto("data:image/png;base64,não é base64!"))
                .isInstanceOf(RegraNegocioException.class);
    }
}
