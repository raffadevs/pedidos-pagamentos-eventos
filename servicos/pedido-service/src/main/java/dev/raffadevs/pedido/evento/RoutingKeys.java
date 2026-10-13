package dev.raffadevs.pedido.evento;

/**
 * Chaves de roteamento da saga coreografada "pedidos-pagamentos-eventos".
 * Cada serviço declara sua própria fila ligada às chaves que lhe interessam,
 * no exchange de tópico compartilhado "pedidos.eventos".
 */
public final class RoutingKeys {

    public static final String EXCHANGE = "pedidos.eventos";

    public static final String PEDIDO_CRIADO = "pedido.criado";
    public static final String ESTOQUE_RESERVADO = "estoque.reservado";
    public static final String ESTOQUE_INDISPONIVEL = "estoque.indisponivel";
    public static final String COBRANCA_CRIADA = "cobranca.criada";
    public static final String PAGAMENTO_CONFIRMADO = "pagamento.confirmado";
    public static final String PAGAMENTO_EXPIRADO = "pagamento.expirado";

    private RoutingKeys() {
    }
}
