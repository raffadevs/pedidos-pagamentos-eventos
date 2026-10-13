CREATE TABLE mensagem_processada (
    id_mensagem   UUID        NOT NULL,
    consumidor    VARCHAR(100) NOT NULL,
    processada_em TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (id_mensagem, consumidor)
);
