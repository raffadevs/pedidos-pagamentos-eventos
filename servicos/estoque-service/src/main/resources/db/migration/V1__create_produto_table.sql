CREATE TABLE produto (
    id                   BIGSERIAL PRIMARY KEY,
    nome                 VARCHAR(120)   NOT NULL,
    preco                NUMERIC(12, 2) NOT NULL,
    quantidade_disponivel INTEGER       NOT NULL CHECK (quantidade_disponivel >= 0)
);

INSERT INTO produto (nome, preco, quantidade_disponivel) VALUES
    ('Teclado mecânico', 350.00, 20),
    ('Mouse sem fio', 120.00, 35),
    ('Monitor 27 polegadas', 1200.00, 8),
    ('Headset gamer', 280.00, 15),
    ('Webcam Full HD', 220.00, 3);
