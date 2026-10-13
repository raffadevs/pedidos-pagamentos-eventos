package dev.raffadevs.notificacao.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.raffadevs.notificacao.evento.RoutingKeys;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_PEDIDO_CRIADO = "notificacao-service.pedido-criado";
    public static final String FILA_ESTOQUE_INDISPONIVEL = "notificacao-service.estoque-indisponivel";
    public static final String FILA_COBRANCA_CRIADA = "notificacao-service.cobranca-criada";
    public static final String FILA_PAGAMENTO_CONFIRMADO = "notificacao-service.pagamento-confirmado";
    public static final String FILA_PAGAMENTO_EXPIRADO = "notificacao-service.pagamento-expirado";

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
        Queue filaEstoqueIndisponivel = new Queue(FILA_ESTOQUE_INDISPONIVEL, true);
        Queue filaCobrancaCriada = new Queue(FILA_COBRANCA_CRIADA, true);
        Queue filaPagamentoConfirmado = new Queue(FILA_PAGAMENTO_CONFIRMADO, true);
        Queue filaPagamentoExpirado = new Queue(FILA_PAGAMENTO_EXPIRADO, true);

        return new Declarables(
                exchange,
                filaPedidoCriado, filaEstoqueIndisponivel, filaCobrancaCriada,
                filaPagamentoConfirmado, filaPagamentoExpirado,
                BindingBuilder.bind(filaPedidoCriado).to(exchange).with(RoutingKeys.PEDIDO_CRIADO),
                BindingBuilder.bind(filaEstoqueIndisponivel).to(exchange).with(RoutingKeys.ESTOQUE_INDISPONIVEL),
                BindingBuilder.bind(filaCobrancaCriada).to(exchange).with(RoutingKeys.COBRANCA_CRIADA),
                BindingBuilder.bind(filaPagamentoConfirmado).to(exchange).with(RoutingKeys.PAGAMENTO_CONFIRMADO),
                BindingBuilder.bind(filaPagamentoExpirado).to(exchange).with(RoutingKeys.PAGAMENTO_EXPIRADO)
        );
    }
}
