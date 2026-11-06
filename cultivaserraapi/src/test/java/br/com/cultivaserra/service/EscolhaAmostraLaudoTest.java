package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;

import br.com.cultivaserra.dto.LaudoLidoDTO;
import br.com.cultivaserra.dto.LaudoLidoDTO.AmostraLida;
import br.com.cultivaserra.dto.MedidaLaudoDTO;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class EscolhaAmostraLaudoTest {

    private static AmostraLida amostra(String identificacao, String ph) {
        return new AmostraLida(identificacao, List.of(new MedidaLaudoDTO("pH em H2O", null, new BigDecimal(ph))));
    }

    private static LaudoLidoDTO laudo(AmostraLida... amostras) {
        return new LaudoLidoDTO(null, null, null, null, null, null, null, null, null, null, null, List.of(amostras));
    }

    @Test
    void semPalavraDoTalhaoNaIdentificacaoUsaAPrimeira() {
        // Laudo da Fullin: "Área Nova" não aparece em nenhuma amostra. A IA chegava a escolher a 02 deduzindo
        // que "Nova" não seria a amostra "Velho"; a regra fixa usa sempre a primeira.
        var escolha = EscolhaAmostraLaudo.escolher(
                laudo(amostra("Am. 01/Velho 5 mil", "5.40"), amostra("Am. 02/2 mil plantas", "5.70")), "Área Nova");

        assertThat(escolha.amostra().identificacao()).isEqualTo("Am. 01/Velho 5 mil");
        assertThat(escolha.totalAmostras()).isEqualTo(2);
    }

    @Test
    void escolheAAmostraComUmaPalavraDoNomeDoTalhao() {
        var escolha = EscolhaAmostraLaudo.escolher(
                laudo(amostra("Amostra 01 - Talhão do Café", "5.8"), amostra("Amostra 02 - Horta de baixo", "5.2")), "Horta de Baixo");

        assertThat(escolha.amostra().identificacao()).isEqualTo("Amostra 02 - Horta de baixo");
    }

    @Test
    void palavrasGenericasEAcentosNaoAtrapalham() {
        assertThat(EscolhaAmostraLaudo.palavrasDoTalhao("Talhão do Café - Área 2")).containsExactly("cafe");
        var escolha = EscolhaAmostraLaudo.escolher(
                laudo(amostra("Área 1 - Horta", "5.2"), amostra("CAFE NOVO", "5.8")), "Talhão do Café");

        assertThat(escolha.amostra().identificacao()).isEqualTo("CAFE NOVO");
    }

    @Test
    void aceitaOFormatoAntigoComUmaSoAmostra() {
        var antigo = new LaudoLidoDTO(null, null, null, null, null, null, "Área 1", List.of("Área 1", "Área 2"), null, null,
                List.of(new MedidaLaudoDTO("pH", null, new BigDecimal("5.5"))), null);

        var escolha = EscolhaAmostraLaudo.escolher(antigo, "Qualquer");

        assertThat(escolha.amostra().identificacao()).isEqualTo("Área 1");
        assertThat(escolha.totalAmostras()).isEqualTo(2);
    }
}
