package dev.raffadevs.pedido.pedido;

import com.fasterxml.jackson.databind.JsonNode;
import dev.raffadevs.pedido.IntegrationTestBase;
import dev.raffadevs.pedido.evento.RoutingKeys;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.AmqpAdmin;
import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.*;

import java.time.Duration;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testa pedido-service isoladamente contra um broker real: publica eventos
 * "como se" fossem outros serviços da saga (estoque-service, pagamento-service)
 * diretamente no exchange compartilhado, e verifica que pedido-service reage
 * corretamente — sem precisar subir os outros três serviços.
 */
class PedidoControllerIT extends IntegrationTestBase {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private AmqpAdmin amqpAdmin;

    @Test
    void criarPedidoPublicaEventoPedidoCriadoViaOutbox() {
        Queue filaTeste = declararFilaDeTeste(RoutingKeys.PEDIDO_CRIADO);

        ResponseEntity<JsonNode> resposta = criarPedido();
        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            org.springframework.amqp.core.Message mensagem = rabbitTemplate.receive(filaTeste.getName());
            assertThat(mensagem).isNotNull();
            assertThat(mensagem.getMessageProperties().getHeaders()).containsKey("eventId");
        });

        assertThat(resposta.getBody().get("status").asText()).isEqualTo("CRIADO");
        assertThat(resposta.getBody().get("clienteId").asLong()).isEqualTo(1L);
    }

    @Test
    void consumirEstoqueReservadoMovePedidoParaAguardandoPagamento() {
        Long pedidoId = criarPedido().getBody().get("id").asLong();

        publicarEvento(RoutingKeys.ESTOQUE_RESERVADO, Map.of("pedidoId", pedidoId, "valorTotal", 100.00));

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<JsonNode> pedido = restTemplate.getForEntity("/api/pedidos/" + pedidoId, JsonNode.class);
            assertThat(pedido.getBody().get("status").asText()).isEqualTo("AGUARDANDO_PAGAMENTO");
        });
    }

    @Test
    void consumirEstoqueIndisponivelCancelaPedido() {
        Long pedidoId = criarPedido().getBody().get("id").asLong();

        publicarEvento(RoutingKeys.ESTOQUE_INDISPONIVEL, Map.of("pedidoId", pedidoId, "motivo", "sem estoque"));

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<JsonNode> pedido = restTemplate.getForEntity("/api/pedidos/" + pedidoId, JsonNode.class);
            assertThat(pedido.getBody().get("status").asText()).isEqualTo("CANCELADO");
        });
    }

    @Test
    void consumirPagamentoConfirmadoConfirmaPedido() {
        Long pedidoId = criarPedido().getBody().get("id").asLong();

        publicarEvento(RoutingKeys.PAGAMENTO_CONFIRMADO, Map.of("pedidoId", pedidoId));

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<JsonNode> pedido = restTemplate.getForEntity("/api/pedidos/" + pedidoId, JsonNode.class);
            assertThat(pedido.getBody().get("status").asText()).isEqualTo("CONFIRMADO");
        });
    }

    private ResponseEntity<JsonNode> criarPedido() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>("""
                {"clienteId":1,"itens":[{"produtoId":10,"quantidade":2,"preco":50.00}]}
                """, headers);
        return restTemplate.postForEntity("/api/pedidos", request, JsonNode.class);
    }

    private void publicarEvento(String routingKey, Map<String, Object> payload) {
        rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, routingKey, payload, mensagem -> {
            mensagem.getMessageProperties().setHeader("eventId", UUID.randomUUID().toString());
            return mensagem;
        });
    }

    private Queue declararFilaDeTeste(String routingKey) {
        Queue fila = new Queue("teste." + routingKey + "." + UUID.randomUUID(), false, false, true);
        amqpAdmin.declareQueue(fila);
        Binding binding = BindingBuilder.bind(fila).to(new TopicExchange(RoutingKeys.EXCHANGE)).with(routingKey);
        amqpAdmin.declareBinding(binding);
        return fila;
    }
}
