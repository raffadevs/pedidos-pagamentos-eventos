package dev.raffadevs.pedido.common;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Garante que cada evento recebido seja processado no máximo uma vez por
 * consumidor, mesmo que o broker o reentregue (redelivery após timeout de ack,
 * reinício do serviço, etc.) — RabbitMQ garante "at-least-once", não
 * "exactly-once"; esta tabela fecha essa lacuna no lado do consumidor.
 */
@Service
public class IdempotenciaService {

    private final MensagemProcessadaRepository repository;

    public IdempotenciaService(MensagemProcessadaRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public boolean jaProcessada(UUID idMensagem, String consumidor) {
        return repository.existsById_IdMensagemAndId_Consumidor(idMensagem, consumidor);
    }

    @Transactional
    public void marcarProcessada(UUID idMensagem, String consumidor) {
        repository.save(new MensagemProcessada(idMensagem, consumidor));
    }
}
