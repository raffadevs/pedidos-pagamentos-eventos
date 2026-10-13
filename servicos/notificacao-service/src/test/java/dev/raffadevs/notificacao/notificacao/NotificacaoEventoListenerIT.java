package dev.raffadevs.notificacao.notificacao;

import com.fasterxml.jackson.databind.JsonNode;
import dev.raffadevs.notificacao.IntegrationTestBase;
import dev.raffadevs.notificacao.evento.RoutingKeys;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.ResponseEntity;

import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class NotificacaoEventoListenerIT extends IntegrationTestBase {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    void pedidoCriadoComCamposExtrasGeraNotificacao() {
        Long pedidoId = 3001L;

        // payload real de PedidoCriadoEvento tem mais campos (clienteId, valorTotal,
        // itens) do que este serviço precisa — prova de que propriedades
        // desconhecidas não quebram a desserialização
        rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, RoutingKeys.PEDIDO_CRIADO, Map.of(
                "pedidoId", pedidoId, "clienteId", 1L, "valorTotal", 100.00,
                "itens", List.of(Map.of("produtoId", 1L, "quantidade", 2, "preco", 50.00))
        ), mensagem -> {
            mensagem.getMessageProperties().setHeader("eventId", UUID.randomUUID().toString());
            return mensagem;
        });

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<JsonNode> resposta = restTemplate.getForEntity(
                    "/api/notificacoes/pedido/" + pedidoId, JsonNode.class);
            assertThat(resposta.getBody()).hasSize(1);
            assertThat(resposta.getBody().get(0).get("tipo").asText()).isEqualTo("PEDIDO_CRIADO");
        });
    }

    @Test
    void duplicarAMesmaMensagemNaoGeraNotificacaoDuplicada() {
        Long pedidoId = 3002L;
        UUID eventId = UUID.randomUUID();

        publicarPagamentoConfirmado(eventId, pedidoId);
        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<JsonNode> resposta = restTemplate.getForEntity(
                    "/api/notificacoes/pedido/" + pedidoId, JsonNode.class);
            assertThat(resposta.getBody()).hasSize(1);
        });

        publicarPagamentoConfirmado(eventId, pedidoId); // mesmo eventId — simula redelivery

        Awaitility.await().pollDelay(Duration.ofSeconds(1)).atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<JsonNode> resposta = restTemplate.getForEntity(
                    "/api/notificacoes/pedido/" + pedidoId, JsonNode.class);
            assertThat(resposta.getBody()).hasSize(1);
        });
    }

    private void publicarPagamentoConfirmado(UUID eventId, Long pedidoId) {
        rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, RoutingKeys.PAGAMENTO_CONFIRMADO,
                Map.of("pedidoId", pedidoId), mensagem -> {
                    mensagem.getMessageProperties().setHeader("eventId", eventId.toString());
                    return mensagem;
                });
    }
}
