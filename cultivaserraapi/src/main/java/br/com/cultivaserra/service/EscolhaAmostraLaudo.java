package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.LaudoLidoDTO;
import br.com.cultivaserra.dto.LaudoLidoDTO.AmostraLida;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Escolhe a amostra do laudo que é a do talhão: a primeira cuja identificação tem uma palavra do nome do talhão;
 * se nenhuma tiver, a primeira do laudo. A regra é fixa de propósito: quando a IA escolhia, ela deduzia pelo
 * sentido ("Área Nova" não seria a amostra "Velho 5 mil") e a escolha mudava de uma leitura para outra.
 */
final class EscolhaAmostraLaudo {

    /** Palavras comuns em nomes de talhão que não identificam a amostra. */
    private static final Set<String> PALAVRAS_GENERICAS = Set.of(
            "talhao", "area", "lote", "gleba", "quadra", "roca", "campo", "terreno", "setor", "parte",
            "amostra", "das", "dos", "com", "sem", "para");

    private EscolhaAmostraLaudo() {
    }

    record Escolha(AmostraLida amostra, int totalAmostras) {
    }

    static Escolha escolher(LaudoLidoDTO laudo, String nomeTalhao) {
        List<AmostraLida> amostras = laudo.amostras() == null ? List.of()
                : laudo.amostras().stream().filter(a -> a.medidas() != null && !a.medidas().isEmpty()).toList();
        if (amostras.isEmpty()) {
            // Formato antigo: a IA já devolvia só a amostra escolhida.
            int total = laudo.amostrasNoLaudo() == null ? 1 : Math.max(1, laudo.amostrasNoLaudo().size());
            return new Escolha(new AmostraLida(laudo.amostraUsada(), laudo.medidas() == null ? List.of() : laudo.medidas()), total);
        }

        List<String> palavras = palavrasDoTalhao(nomeTalhao);
        for (AmostraLida amostra : amostras) {
            String identificacao = " " + SugestaoPlantioService.normalizar(amostra.identificacao()).replaceAll("[^a-z0-9]+", " ") + " ";
            if (palavras.stream().anyMatch(palavra -> identificacao.contains(" " + palavra + " "))) {
                return new Escolha(amostra, amostras.size());
            }
        }
        return new Escolha(amostras.getFirst(), amostras.size());
    }

    static List<String> palavrasDoTalhao(String nomeTalhao) {
        return Arrays.stream(Pattern.compile("[^a-z0-9]+").split(SugestaoPlantioService.normalizar(nomeTalhao)))
                .filter(palavra -> palavra.length() >= 3 && !PALAVRAS_GENERICAS.contains(palavra))
                .toList();
    }
}
