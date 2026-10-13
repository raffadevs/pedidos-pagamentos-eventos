package dev.raffadevs.notificacao.common;

import jakarta.persistence.*;

import java.io.Serializable;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Entity
@Table(name = "mensagem_processada")
public class MensagemProcessada {

    @EmbeddedId
    private Id id;

    @Column(name = "processada_em", nullable = false)
    private Instant processadaEm;

    protected MensagemProcessada() {
    }

    public MensagemProcessada(UUID idMensagem, String consumidor) {
        this.id = new Id(idMensagem, consumidor);
        this.processadaEm = Instant.now();
    }

    @Embeddable
    public static class Id implements Serializable {
        @Column(name = "id_mensagem")
        private UUID idMensagem;
        @Column(name = "consumidor")
        private String consumidor;

        protected Id() {
        }

        public Id(UUID idMensagem, String consumidor) {
            this.idMensagem = idMensagem;
            this.consumidor = consumidor;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Id id)) return false;
            return Objects.equals(idMensagem, id.idMensagem) && Objects.equals(consumidor, id.consumidor);
        }

        @Override
        public int hashCode() {
            return Objects.hash(idMensagem, consumidor);
        }
    }
}
