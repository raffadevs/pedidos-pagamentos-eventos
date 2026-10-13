CREATE TABLE notificacao (
    id         BIGSERIAL PRIMARY KEY,
    pedido_id  BIGINT       NOT NULL,
    tipo       VARCHAR(40)  NOT NULL,
    mensagem   TEXT         NOT NULL,
    enviado_em TIMESTAMPTZ  NOT NULL DEFAULT now()
);

CREATE INDEX idx_notificacao_pedido_id ON notificacao (pedido_id);
