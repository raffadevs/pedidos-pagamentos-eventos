-- O container sobe com um banco default (POSTGRES_DB). Este script cria os
-- outros três, um por serviço — "cada serviço com seu próprio banco", como
-- pede o projeto, só que compartilhando uma única instância de Postgres por
-- economia de recursos (em produção, seriam instâncias totalmente separadas).
CREATE DATABASE estoque;
CREATE DATABASE pagamento;
CREATE DATABASE notificacao;
