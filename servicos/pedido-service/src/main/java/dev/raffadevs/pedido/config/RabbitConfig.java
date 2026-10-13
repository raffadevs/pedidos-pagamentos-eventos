package dev.raffadevs.pedido.config;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import dev.raffadevs.pedido.evento.RoutingKeys;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {

    public static final String FILA_ESTOQUE_RESERVADO = "pedido-service.estoque-reservado";
    public static final String FILA_ESTOQUE_INDISPONIVEL = "pedido-service.estoque-indisponivel";
    public static final String FILA_PAGAMENTO_CONFIRMADO = "pedido-service.pagamento-confirmado";
    public static final String FILA_PAGAMENTO_EXPIRADO = "pedido-service.pagamento-expirado";

    /**
     * Usa o ObjectMapper gerenciado pelo Spring (com o JavaTimeModule já
     * registrado, necessário para desserializar campos Instant) em vez do
     * padrão sem argumentos do Jackson2JsonMessageConverter, que cria um
     * ObjectMapper "cru". Também ignora propriedades desconhecidas: um
     * evento pode carregar mais campos do que um consumidor específico
     * precisa (ex.: notificacao-service só lê pedidoId de PedidoCriadoEvento).
     */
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
        Queue filaEstoqueIndisponivel = new Queue(FILA_ESTOQUE_INDISPONIVEL, true);
        Queue filaPagamentoConfirmado = new Queue(FILA_PAGAMENTO_CONFIRMADO, true);
        Queue filaPagamentoExpirado = new Queue(FILA_PAGAMENTO_EXPIRADO, true);

        return new Declarables(
                exchange,
                filaEstoqueReservado, filaEstoqueIndisponivel, filaPagamentoConfirmado, filaPagamentoExpirado,
                BindingBuilder.bind(filaEstoqueReservado).to(exchange).with(RoutingKeys.ESTOQUE_RESERVADO),
                BindingBuilder.bind(filaEstoqueIndisponivel).to(exchange).with(RoutingKeys.ESTOQUE_INDISPONIVEL),
                BindingBuilder.bind(filaPagamentoConfirmado).to(exchange).with(RoutingKeys.PAGAMENTO_CONFIRMADO),
                BindingBuilder.bind(filaPagamentoExpirado).to(exchange).with(RoutingKeys.PAGAMENTO_EXPIRADO)
        );
    }
}
