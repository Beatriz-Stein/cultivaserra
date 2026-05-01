package br.com.cultivaserra.util;

import java.text.Normalizer;
import java.util.Locale;

public final class NomeArquivoUtils {

    private NomeArquivoUtils() {
    }

    public static String normalizar(String valor) {
        if (valor == null || valor.isBlank()) {
            return "SEM_NOME";
        }

        String normalizado = Normalizer.normalize(valor, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toUpperCase(Locale.ROOT)
                .replaceAll("[^A-Z0-9]+", "_")
                .replaceAll("_+", "_")
                .replaceAll("^_|_$", "");

        return normalizado.isBlank() ? "SEM_NOME" : normalizado;
    }
}
