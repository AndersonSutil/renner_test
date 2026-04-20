CREATE TABLE conta (
    id UUID PRIMARY KEY,
    cliente_nome VARCHAR(255) NOT NULL,
    saldo DECIMAL(19, 2) NOT NULL,
    version BIGINT NOT NULL DEFAULT 0
);

CREATE TABLE transferencia (
    id UUID PRIMARY KEY,
    conta_origem_id UUID NOT NULL,
    conta_destino_id UUID NOT NULL,
    valor DECIMAL(19, 2) NOT NULL,
    data_hora TIMESTAMP NOT NULL,
    CONSTRAINT fk_conta_origem FOREIGN KEY (conta_origem_id) REFERENCES conta(id),
    CONSTRAINT fk_conta_destino FOREIGN KEY (conta_destino_id) REFERENCES conta(id)
);

-- Dados Semeados (Seed)
INSERT INTO conta (id, saldo, cliente_nome, version) VALUES ('11111111-1111-1111-1111-111111111111', 1500.00, 'João Silva', 0);
INSERT INTO conta (id, saldo, cliente_nome, version) VALUES ('22222222-2222-2222-2222-222222222222', 25000.00, 'Maria Oliveira', 0);
INSERT INTO conta (id, saldo, cliente_nome, version) VALUES ('33333333-3333-3333-3333-333333333333', 10.50, 'Lucas Santos', 0);
INSERT INTO conta (id, saldo, cliente_nome, version) VALUES ('44444444-4444-4444-4444-444444444444', 300.00, 'Ana Souza', 0);
