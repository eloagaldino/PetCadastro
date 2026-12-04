-- =====================================================
-- Sistema de Cadastro de Clientes e Animais (Pet)
-- Banco: MySQL 8+
-- =====================================================
SET NAMES utf8mb4;
CREATE DATABASE IF NOT EXISTS petshop CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE petshop;

DROP TABLE IF EXISTS animal;
DROP TABLE IF EXISTS raca;
DROP TABLE IF EXISTS cliente;

CREATE TABLE cliente (
    id_cliente            INT AUTO_INCREMENT PRIMARY KEY,
    nome                  VARCHAR(100) NOT NULL,
    cpf                   VARCHAR(11)  NOT NULL UNIQUE,
    data_nascimento       DATE,
    telefone              VARCHAR(20),
    endereco              VARCHAR(150),
    bairro                VARCHAR(80),
    cidade                VARCHAR(80),
    estado                CHAR(2),
    cep                   VARCHAR(8),
    status                BOOLEAN NOT NULL DEFAULT TRUE,
    data_ultima_alteracao DATETIME NULL
) ENGINE=InnoDB;

CREATE TABLE raca (
    id_raca               INT AUTO_INCREMENT PRIMARY KEY,
    nome_raca             VARCHAR(80) NOT NULL,
    tipo_animal           VARCHAR(10) NOT NULL,
    status                BOOLEAN NOT NULL DEFAULT TRUE,
    data_ultima_alteracao DATETIME NULL,
    CONSTRAINT chk_tipo_animal CHECK (tipo_animal IN ('Cachorro', 'Gato')),
    CONSTRAINT uq_raca_tipo UNIQUE (nome_raca, tipo_animal)
) ENGINE=InnoDB;

CREATE TABLE animal (
    id_animal             INT AUTO_INCREMENT PRIMARY KEY,
    nome                  VARCHAR(80) NOT NULL,
    data_nascimento       DATE,
    sexo                  CHAR(1),
    cor                   VARCHAR(40),
    observacoes           VARCHAR(255),
    id_cliente            INT NOT NULL,
    id_raca               INT NOT NULL,
    status                BOOLEAN NOT NULL DEFAULT TRUE,
    data_ultima_alteracao DATETIME NULL,
    CONSTRAINT chk_sexo CHECK (sexo IN ('M', 'F')),
    CONSTRAINT fk_animal_cliente FOREIGN KEY (id_cliente) REFERENCES cliente (id_cliente),
    CONSTRAINT fk_animal_raca    FOREIGN KEY (id_raca)    REFERENCES raca (id_raca)
) ENGINE=InnoDB;

-- ---------------- Dados iniciais ----------------
INSERT INTO raca (nome_raca, tipo_animal) VALUES
 ('Labrador',        'Cachorro'),
 ('Poodle',          'Cachorro'),
 ('Golden Retriever','Cachorro'),
 ('Vira-lata',       'Cachorro'),
 ('Siames',          'Gato'),
 ('Persa',           'Gato'),
 ('Maine Coon',      'Gato'),
 ('Vira-lata',       'Gato');

-- CPFs válidos (apenas para teste)
INSERT INTO cliente (nome, cpf, data_nascimento, telefone, endereco, bairro, cidade, estado, cep) VALUES
 ('Maria Silva',  '52998224725', '1985-03-12', '(12) 99111-2222', 'Rua das Flores, 100',   'Centro',        'Caçapava',            'SP', '12281000'),
 ('João Pereira', '11144477735', '1990-11-25', '(12) 99333-4444', 'Av. Brasil, 250',       'Jardim Elvira', 'Caçapava',            'SP', '12283000'),
 ('Ana Souza',    '39053344705', '1978-03-30', '(12) 98888-7777', 'Rua Santos Dumont, 45', 'Vila Resende',  'São José dos Campos', 'SP', '12210000');

INSERT INTO animal (nome, data_nascimento, sexo, cor, observacoes, id_cliente, id_raca) VALUES
 ('Rex',  '2020-03-05', 'M', 'Caramelo', 'Muito brincalhão',  1, 1),
 ('Mel',  '2022-07-18', 'F', 'Branca',   'Alérgica a frango', 1, 2),
 ('Mimi', '2019-11-02', 'F', 'Cinza',    NULL,                2, 5),
 ('Thor', '2021-03-20', 'M', 'Preto',    'Precisa de vacina', 3, 4),
 ('Luna', '2023-01-10', 'F', 'Rajada',   NULL,                3, 8);
