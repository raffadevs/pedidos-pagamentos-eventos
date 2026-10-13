CREATE TABLE outbox (
    id            UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    agregado_id   BIGINT      NOT NULL,
    tipo_evento   VARCHAR(60) NOT NULL,
    routing_key   VARCHAR(100) NOT NULL,
    payload       JSONB       NOT NULL,
    criado_em     TIMESTAMPTZ NOT NULL DEFAULT now(),
    publicado_em  TIMESTAMPTZ
);

CREATE INDEX idx_outbox_nao_publicados ON outbox (criado_em) WHERE publicado_em IS NULL;

CREATE TABLE mensagem_processada (
    id_mensagem   UUID        NOT NULL,
    consumidor    VARCHAR(100) NOT NULL,
    processada_em TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (id_mensagem, consumidor)
);
