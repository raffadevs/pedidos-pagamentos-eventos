CREATE TABLE cobranca (
    id          BIGSERIAL PRIMARY KEY,
    pedido_id   BIGINT         NOT NULL UNIQUE,
    valor       NUMERIC(12, 2) NOT NULL,
    codigo_pix  VARCHAR(64)    NOT NULL,
    status      VARCHAR(20)    NOT NULL,
    expira_em   TIMESTAMPTZ    NOT NULL,
    criado_em   TIMESTAMPTZ    NOT NULL DEFAULT now()
);

CREATE INDEX idx_cobranca_status_expira ON cobranca (status, expira_em);
