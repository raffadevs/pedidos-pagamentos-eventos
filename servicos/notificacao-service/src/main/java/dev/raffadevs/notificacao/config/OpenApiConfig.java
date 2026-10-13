package dev.raffadevs.notificacao.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("notificacao-service")
                .description("Registra (simula) notificações ao cliente a cada mudança de status da saga")
                .version("v1"));
    }
}
