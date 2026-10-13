package dev.raffadevs.pagamento.cobranca;

import com.fasterxml.jackson.databind.JsonNode;
import dev.raffadevs.pagamento.IntegrationTestBase;
import dev.raffadevs.pagamento.evento.RoutingKeys;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class CobrancaEventoListenerIT extends IntegrationTestBase {

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private RabbitTemplate rabbitTemplate;

    @Autowired
    private CobrancaRepository cobrancaRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    void estoqueReservadoCriaCobrancaPixPendente() {
        Long pedidoId = 2001L;
        publicarEstoqueReservado(pedidoId, "150.00");

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<JsonNode> resposta = restTemplate.getForEntity(
                    "/api/pagamentos/pedido/" + pedidoId, JsonNode.class);
            assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
            assertThat(resposta.getBody().get("status").asText()).isEqualTo("PENDENTE");
            assertThat(resposta.getBody().get("codigoPix").asText()).startsWith("PIX-");
        });
    }

    @Test
    void confirmarMarcaCobrancaComoPaga() {
        Long pedidoId = 2002L;
        publicarEstoqueReservado(pedidoId, "80.00");

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(cobrancaRepository.findByPedidoId(pedidoId)).isPresent());

        ResponseEntity<JsonNode> resposta = restTemplate.postForEntity(
                "/api/pagamentos/" + pedidoId + "/confirmar", null, JsonNode.class);

        assertThat(resposta.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resposta.getBody().get("status").asText()).isEqualTo("PAGA");
    }

    @Test
    void confirmarCobrancaJaPagaRetorna409() {
        Long pedidoId = 2003L;
        publicarEstoqueReservado(pedidoId, "80.00");
        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(cobrancaRepository.findByPedidoId(pedidoId)).isPresent());

        restTemplate.postForEntity("/api/pagamentos/" + pedidoId + "/confirmar", null, JsonNode.class);
        ResponseEntity<JsonNode> segundaConfirmacao = restTemplate.postForEntity(
                "/api/pagamentos/" + pedidoId + "/confirmar", null, JsonNode.class);

        assertThat(segundaConfirmacao.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void cobrancaVencidaEhExpiradaEPublicaPagamentoExpirado() {
        Long pedidoId = 2004L;
        publicarEstoqueReservado(pedidoId, "80.00");

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                assertThat(cobrancaRepository.findByPedidoId(pedidoId)).isPresent());

        // força o vencimento diretamente no banco, sem precisar esperar os
        // minutos reais de expiração configurados para produção
        jdbcTemplate.update("UPDATE cobranca SET expira_em = ? WHERE pedido_id = ?",
                Timestamp.from(Instant.now().minusSeconds(60)), pedidoId);

        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() -> {
            ResponseEntity<JsonNode> resposta = restTemplate.getForEntity(
                    "/api/pagamentos/pedido/" + pedidoId, JsonNode.class);
            assertThat(resposta.getBody().get("status").asText()).isEqualTo("EXPIRADA");
        });
    }

    private void publicarEstoqueReservado(Long pedidoId, String valorTotal) {
        rabbitTemplate.convertAndSend(RoutingKeys.EXCHANGE, RoutingKeys.ESTOQUE_RESERVADO,
                Map.of("pedidoId", pedidoId, "valorTotal", valorTotal), mensagem -> {
                    mensagem.getMessageProperties().setHeader("eventId", UUID.randomUUID().toString());
                    return mensagem;
                });
    }
}
