-- ===================================================================
-- ESQUEMA RELACIONAL NORMALIZADO (3FN) - SISTEMA DE FICHA DE EPI
-- Fonte única de verdade para criação das tabelas e restrições.
-- ===================================================================

CREATE TABLE IF NOT EXISTS cargo (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL UNIQUE,
    departamento VARCHAR(100)
);

CREATE TABLE IF NOT EXISTS colaborador (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    matricula VARCHAR(50) NOT NULL UNIQUE,
    cargo_id INT NOT NULL,
    CONSTRAINT fk_colaborador_cargo FOREIGN KEY (cargo_id) REFERENCES cargo (id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS equipamento (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    categoria VARCHAR(100),
    norma VARCHAR(50),
    descricao TEXT,
    validade_padrao_meses INT NOT NULL DEFAULT 12 CHECK (validade_padrao_meses > 0)
);

CREATE TABLE IF NOT EXISTS ficha_epi (
    id SERIAL PRIMARY KEY,
    colaborador_id INT NOT NULL,
    equipamento_id INT NOT NULL,
    data_entrega DATE NOT NULL,
    validade DATE NOT NULL,
    CONSTRAINT fk_ficha_colaborador FOREIGN KEY (colaborador_id) REFERENCES colaborador (id) ON DELETE RESTRICT,
    CONSTRAINT fk_ficha_equipamento FOREIGN KEY (equipamento_id) REFERENCES equipamento (id) ON DELETE RESTRICT,
    CONSTRAINT chk_ficha_validade CHECK (validade >= data_entrega)
);

-- Índices nas chaves estrangeiras e nas colunas mais consultadas (JOINs, buscas e contagens)
CREATE INDEX IF NOT EXISTS idx_colaborador_cargo ON colaborador (cargo_id);
CREATE INDEX IF NOT EXISTS idx_ficha_colaborador ON ficha_epi (colaborador_id);
CREATE INDEX IF NOT EXISTS idx_ficha_equipamento ON ficha_epi (equipamento_id);
CREATE INDEX IF NOT EXISTS idx_ficha_validade ON ficha_epi (validade);

-- ===================================================================
-- AUTENTICAÇÃO: tabela de usuários e auditoria de ficha
-- ===================================================================

CREATE TABLE IF NOT EXISTS usuario (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    criado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

ALTER TABLE ficha_epi ADD COLUMN IF NOT EXISTS usuario_id INT;
ALTER TABLE ficha_epi ADD CONSTRAINT IF NOT EXISTS fk_ficha_usuario
    FOREIGN KEY (usuario_id) REFERENCES usuario (id) ON DELETE SET NULL;

CREATE INDEX IF NOT EXISTS idx_ficha_usuario ON ficha_epi (usuario_id);
