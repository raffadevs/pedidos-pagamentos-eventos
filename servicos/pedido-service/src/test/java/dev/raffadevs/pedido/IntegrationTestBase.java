package dev.raffadevs.pedido;

import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.containers.RabbitMQContainer;

/**
 * Containers compartilhados entre todas as subclasses de teste de integração.
 *
 * Deliberadamente NÃO usa @Testcontainers/@Container: como os campos estáticos
 * vivem nesta superclasse, a extensão do JUnit encerraria os containers ao
 * final da PRIMEIRA classe de teste que rodasse, quebrando as demais. O padrão
 * "singleton container" abaixo inicia os containers uma única vez por JVM.
 *
 * Também troca o cliente HTTP do TestRestTemplate para o Apache HttpClient 5:
 * o padrão (HttpURLConnection do JDK) não suporta PATCH e falha com
 * "cannot retry due to server authentication, in streaming mode" num 401/409
 * em resposta a um POST com corpo.
 */
@Import(IntegrationTestBase.TestRestTemplateConfig.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public abstract class IntegrationTestBase {

    static final PostgreSQLContainer<?> POSTGRES = new PostgreSQLContainer<>("postgres:16-alpine")
            .withDatabaseName("pedido")
            .withUsername("pedido")
            .withPassword("pedido");

    static final RabbitMQContainer RABBITMQ = new RabbitMQContainer("rabbitmq:3.13-management-alpine");

    static {
        POSTGRES.start();
        RABBITMQ.start();
    }

    @DynamicPropertySource
    static void propriedades(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", POSTGRES::getJdbcUrl);
        registry.add("spring.datasource.username", POSTGRES::getUsername);
        registry.add("spring.datasource.password", POSTGRES::getPassword);
        registry.add("spring.rabbitmq.host", RABBITMQ::getHost);
        registry.add("spring.rabbitmq.port", RABBITMQ::getAmqpPort);
        registry.add("spring.rabbitmq.username", RABBITMQ::getAdminUsername);
        registry.add("spring.rabbitmq.password", RABBITMQ::getAdminPassword);
        // Agiliza o publicador do outbox nos testes, em vez de esperar o
        // intervalo padrão de produção (2s).
        registry.add("app.outbox.intervalo-ms", () -> "300");
    }

    @TestConfiguration
    static class TestRestTemplateConfig {

        @Bean
        RestTemplateBuilder restTemplateBuilder() {
            return new RestTemplateBuilder()
                    .requestFactory(() -> new HttpComponentsClientHttpRequestFactory(HttpClients.createDefault()));
        }
    }
}
