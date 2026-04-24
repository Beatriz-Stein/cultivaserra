package br.com.cultivaserra.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(new Info()
                .title("CultivaSerra API")
                .description("API para apoio à decisão agrícola na região serrana do Espírito Santo.")
                .version("v1"));
    }
}
