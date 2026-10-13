package dev.raffadevs.notificacao.common;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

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
