package dev.raffadevs.estoque.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.raffadevs.estoque.evento.RoutingKeys;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_PEDIDO_CRIADO = "estoque-service.pedido-criado";
    public static final String FILA_PAGAMENTO_EXPIRADO = "estoque-service.pagamento-expirado";

    @Bean
    public MessageConverter messageConverter(ObjectMapper springObjectMapper) {
        ObjectMapper mapper = springObjectMapper.copy()
                .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        return new Jackson2JsonMessageConverter(mapper);
    }

    @Bean
    public Declarables topologia() {
        TopicExchange exchange = new TopicExchange(RoutingKeys.EXCHANGE, true, false);

        Queue filaPedidoCriado = new Queue(FILA_PEDIDO_CRIADO, true);
        Queue filaPagamentoExpirado = new Queue(FILA_PAGAMENTO_EXPIRADO, true);

        return new Declarables(
                exchange,
                filaPedidoCriado, filaPagamentoExpirado,
                BindingBuilder.bind(filaPedidoCriado).to(exchange).with(RoutingKeys.PEDIDO_CRIADO),
                BindingBuilder.bind(filaPagamentoExpirado).to(exchange).with(RoutingKeys.PAGAMENTO_EXPIRADO)
        );
    }
}
