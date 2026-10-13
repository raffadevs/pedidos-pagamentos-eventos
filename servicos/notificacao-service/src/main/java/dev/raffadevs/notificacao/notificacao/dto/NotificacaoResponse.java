package dev.raffadevs.notificacao.notificacao.dto;

import dev.raffadevs.notificacao.notificacao.Notificacao;

import java.time.Instant;

public record NotificacaoResponse(Long id, Long pedidoId, String tipo, String mensagem, Instant enviadoEm) {

    public static NotificacaoResponse from(Notificacao notificacao) {
        return new NotificacaoResponse(notificacao.getId(), notificacao.getPedidoId(), notificacao.getTipo(),
                notificacao.getMensagem(), notificacao.getEnviadoEm());
    }
}
