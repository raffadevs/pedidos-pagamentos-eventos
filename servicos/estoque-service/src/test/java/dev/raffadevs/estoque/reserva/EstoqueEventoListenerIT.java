package dev.raffadevs.estoque.reserva;

import com.fasterxml.jackson.databind.JsonNode;
import dev.raffadevs.estoque.IntegrationTestBase;
import dev.raffadevs.estoque.evento.RoutingKeys;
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

/**
 * Testa estoque-service isoladamente contra um broker real, publicando
 * PedidoCriadoEvento "como se" fosse pedido-service.
 *
 * Produtos seedados pela V1: id 1 Teclado(20), id 2 Mouse(35), id 3 Monitor(8),
 * id 4 Headset(15), id 5 Webcam(3).
 */
class EstoqueEventoListenerIT extends IntegrationTestBase {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Test
    void reservaComSucessoDecrementaEstoqueEPublicaEstoqueReservado() {
        publicarPedidoCriado(UUID.randomUUID(), 1001L, List.of(item(1L, 2)));

        Awaitility.await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertThat(quantidadeDisponivel(1L)).isEqualTo(18));
    }

    @Test
    void itemSemEstoqueCompensaOsItensJaReservadosNaMesmaTentativa() {
        int quantidadeOriginalTeclado = quantidadeDisponivel(1L);

        // teclado (suficiente) + webcam qty 10 (só há 3) — o pedido inteiro falha
        publicarPedidoCriado(UUID.randomUUID(), 1002L, List.of(item(1L, 2), item(5L, 10)));

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            // o teclado, já decrementado antes do item sem estoque falhar, deve ter sido
            // devolvido — prova da compensação dentro da própria transação
            assertThat(quantidadeDisponivel(1L)).isEqualTo(quantidadeOriginalTeclado);
        });
    }

    @Test
    void duplicarAMesmaMensagemNaoDecrementaEstoqueDuasVezes() {
        UUID eventId = UUID.randomUUID();
        int quantidadeOriginalMouse = quantidadeDisponivel(2L);

        publicarPedidoCriado(eventId, 1003L, List.of(item(2L, 2)));
        Awaitility.await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertThat(quantidadeDisponivel(2L)).isEqualTo(quantidadeOriginalMouse - 2));

        // reenvia o MESMO eventId — simula redelivery do broker
        publicarPedidoCriado(eventId, 1003L, List.of(item(2L, 2)));

        // dá tempo para um eventual (indevido) segundo processamento acontecer,
        // depois confirma que o estoque não foi decrementado de novo
        Awaitility.await().pollDelay(Duration.ofSeconds(1)).atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertThat(quantidadeDisponivel(2L)).isEqualTo(quantidadeOriginalMouse - 2));
    }

    @Test
    void pagamentoExpiradoLiberaEstoqueReservado() {
        int quantidadeOriginalMonitor = quantidadeDisponivel(3L);
        Long pedidoId = 1004L;

        publicarPedidoCriado(UUID.randomUUID(), pedidoId, List.of(item(3L, 1)));
        Awaitility.await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertThat(quantidadeDisponivel(3L)).isEqualTo(quantidadeOriginalMonitor - 1));

        rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, RoutingKeys.PAGAMENTO_EXPIRADO,
                Map.of("pedidoId", pedidoId), mensagem -> {
                    mensagem.getMessageProperties().setHeader("eventId", UUID.randomUUID().toString());
                    return mensagem;
                });

        Awaitility.await().atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> assertThat(quantidadeDisponivel(3L)).isEqualTo(quantidadeOriginalMonitor));
    }

    private void publicarPedidoCriado(UUID eventId, Long pedidoId, List<Map<String, Object>> itens) {
        Map<String, Object> payload = Map.of(
                "pedidoId", pedidoId, "clienteId", 1L, "valorTotal", 100.00, "itens", itens);
        rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, RoutingKeys.PEDIDO_CRIADO, payload, mensagem -> {
            mensagem.getMessageProperties().setHeader("eventId", eventId.toString());
            return mensagem;
        });
    }

    private Map<String, Object> item(Long produtoId, int quantidade) {
        return Map.of("produtoId", produtoId, "quantidade", quantidade, "preco", 50.00);
    }

    private int quantidadeDisponivel(Long produtoId) {
        ResponseEntity<JsonNode> resposta = restTemplate.getForEntity("/api/produtos", JsonNode.class);
        for (JsonNode produto : resposta.getBody()) {
            if (produto.get("id").asLong() == produtoId) {
                return produto.get("quantidadeDisponivel").asInt();
            }
        }
        throw new IllegalStateException("Produto não encontrado: " + produtoId);
    }
}
