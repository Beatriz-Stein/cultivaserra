package br.com.cultivaserra.util;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class NomeArquivoUtilsTest {

    @Test
    void deveSanitizarNomeComAcentosEspacosECaracteresEspeciais() {
        assertThat(NomeArquivoUtils.normalizar("João Antônio Müller"))
                .isEqualTo("JOAO_ANTONIO_MULLER");
        assertThat(NomeArquivoUtils.normalizar("  Sítio Boa Vista / Café 01  "))
                .isEqualTo("SITIO_BOA_VISTA_CAFE_01");
    }
}
