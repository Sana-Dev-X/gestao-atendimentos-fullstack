CREATE TABLE clientes (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    telefone VARCHAR(20) NOT NULL,
    criado_em TIMESTAMP NOT NULL
);
CREATE TABLE profissionais (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    especialidade VARCHAR(100) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);
CREATE TABLE atendimentos (
    id BIGSERIAL PRIMARY KEY,
    cliente_id BIGINT NOT NULL REFERENCES clientes(id),
    profissional_id BIGINT NOT NULL REFERENCES profissionais(id),
    data_hora TIMESTAMP NOT NULL,
    motivo VARCHAR(500) NOT NULL,
    valor NUMERIC(12,2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT valor_positivo CHECK (valor > 0)
);
CREATE INDEX idx_atendimentos_data ON atendimentos(data_hora);
CREATE INDEX idx_atendimentos_status ON atendimentos(status);
