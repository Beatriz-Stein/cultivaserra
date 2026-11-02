package br.com.cultivaserra.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "openai")
public record OpenAiProperties(
        String apiKey,
        String model,
        String baseUrl,
        // Foto do laudo é mais difícil de ler que PDF (papel torto, luz desigual): usa um modelo mais forte.
        String modelImagem
) {
    public String modelImagem() {
        return modelImagem == null || modelImagem.isBlank() ? model : modelImagem;
    }
}