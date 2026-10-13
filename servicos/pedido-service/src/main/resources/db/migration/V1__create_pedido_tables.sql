CREATE TABLE pedido (
    id          BIGSERIAL PRIMARY KEY,
    cliente_id  BIGINT         NOT NULL,
    status      VARCHAR(30)    NOT NULL,
    valor_total NUMERIC(12, 2) NOT NULL,
    criado_em   TIMESTAMPTZ    NOT NULL DEFAULT now(),
    atualizado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE TABLE item_pedido (
    id         BIGSERIAL PRIMARY KEY,
    pedido_id  BIGINT         NOT NULL REFERENCES pedido (id) ON DELETE CASCADE,
    produto_id BIGINT         NOT NULL,
    quantidade INTEGER        NOT NULL,
    preco      NUMERIC(12, 2) NOT NULL
);

CREATE INDEX idx_item_pedido_pedido_id ON item_pedido (pedido_id);
