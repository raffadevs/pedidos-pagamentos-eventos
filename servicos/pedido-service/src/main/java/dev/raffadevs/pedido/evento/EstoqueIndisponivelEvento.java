package dev.raffadevs.pedido.evento;

public record EstoqueIndisponivelEvento(Long pedidoId, String motivo) {
}
