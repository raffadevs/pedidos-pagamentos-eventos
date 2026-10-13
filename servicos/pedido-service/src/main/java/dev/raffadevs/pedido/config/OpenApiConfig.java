package dev.raffadevs.pedido.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("pedido-service")
                .description("Cria pedidos e participa da saga coreografada pedidos-pagamentos-eventos")
                .version("v1"));
    }
}
