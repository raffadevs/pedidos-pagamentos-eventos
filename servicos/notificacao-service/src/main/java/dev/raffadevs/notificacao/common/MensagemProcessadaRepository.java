package dev.raffadevs.notificacao.common;

import org.springframework.data.jpa.repository.JpaRepository;

public interface MensagemProcessadaRepository extends JpaRepository<MensagemProcessada, MensagemProcessada.Id> {

    boolean existsById_IdMensagemAndId_Consumidor(java.util.UUID idMensagem, String consumidor);
}
