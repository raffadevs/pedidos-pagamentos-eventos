package dev.raffadevs.pagamento.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.raffadevs.pagamento.evento.RoutingKeys;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_ESTOQUE_RESERVADO = "pagamento-service.estoque-reservado";

    @Bean
    public MessageConverter messageConverter(ObjectMapper springObjectMapper) {
        ObjectMapper mapper = springObjectMapper.copy()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    public Declarables topologia() {
        TopicExchange exchange = new TopicExchange(RoutingKeys.EXCHANGE, true, false);
        Queue filaEstoqueReservado = new Queue(FILA_ESTOQUE_RESERVADO, true);

        return new Declarables(
                exchange,
                filaEstoqueReservado,
                BindingBuilder.bind(filaEstoqueReservado).to(exchange).with(RoutingKeys.ESTOQUE_RESERVADO)
        );
    }
}
