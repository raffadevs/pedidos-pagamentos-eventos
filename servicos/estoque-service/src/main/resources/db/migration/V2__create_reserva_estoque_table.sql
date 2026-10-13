CREATE TABLE reserva_estoque (
    id         BIGSERIAL PRIMARY KEY,
    pedido_id  BIGINT      NOT NULL,
    produto_id BIGINT      NOT NULL REFERENCES produto (id),
    quantidade INTEGER     NOT NULL,
    status     VARCHAR(20) NOT NULL,
    criado_em  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_reserva_estoque_pedido_id ON reserva_estoque (pedido_id);
