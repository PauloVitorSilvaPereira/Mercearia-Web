-- Mercearia - PI Etapa 6 - Senac
-- Execute em uma instalacao de testes. Nao apaga dados existentes.
CREATE DATABASE IF NOT EXISTS mercearia_web CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE mercearia_web;

CREATE TABLE IF NOT EXISTS cargos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    cargo VARCHAR(45) NOT NULL UNIQUE,
    permissoes VARCHAR(100) NOT NULL,
    descricao MEDIUMTEXT NOT NULL,
    salario DECIMAL(7,2) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS usuarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    senha TEXT NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produtos (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(45) NOT NULL,
    dataDeVencimento DATE NOT NULL,
    peso VARCHAR(5) NOT NULL,
    marca VARCHAR(45) NOT NULL,
    fornecedor VARCHAR(45) NOT NULL,
    estoque INT NOT NULL,
    valor DECIMAL(7,2) NOT NULL
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS funcionarios (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cpf VARCHAR(11) NOT NULL UNIQUE,
    email VARCHAR(150),
    telefone VARCHAR(12) NOT NULL,
    usuarios_id INT NOT NULL UNIQUE,
    cargos_id INT NOT NULL,
    FOREIGN KEY (usuarios_id) REFERENCES usuarios(id),
    FOREIGN KEY (cargos_id) REFERENCES cargos(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS vendas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    dataDeCompra DATETIME NOT NULL,
    valorTotal DECIMAL(7,2) NOT NULL,
    funcionarios_id INT NOT NULL,
    FOREIGN KEY (funcionarios_id) REFERENCES funcionarios(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS entregas (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nomeCliente VARCHAR(100) NOT NULL,
    ruaCliente MEDIUMTEXT NOT NULL,
    numeroCliente INT NOT NULL,
    bairroCliente VARCHAR(45) NOT NULL,
    telefoneCliente VARCHAR(12) NOT NULL,
    frete DECIMAL(5,2) NOT NULL,
    funcionarios_id INT NOT NULL,
    FOREIGN KEY (funcionarios_id) REFERENCES funcionarios(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS comanda (
    produtos_id INT NOT NULL,
    vendas_id INT NOT NULL,
    quantidade INT NOT NULL,
    subTotal DECIMAL(7,2) NOT NULL,
    PRIMARY KEY (produtos_id, vendas_id),
    FOREIGN KEY (produtos_id) REFERENCES produtos(id),
    FOREIGN KEY (vendas_id) REFERENCES vendas(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS entregasvendas (
    entregas_id INT NOT NULL,
    vendas_id INT NOT NULL,
    PRIMARY KEY (entregas_id, vendas_id),
    FOREIGN KEY (entregas_id) REFERENCES entregas(id),
    FOREIGN KEY (vendas_id) REFERENCES vendas(id)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS produtosentregas (
    produtos_id INT NOT NULL,
    entregas_id INT NOT NULL,
    quantidade INT NOT NULL,
    subTotal DECIMAL(7,2) NOT NULL,
    PRIMARY KEY (produtos_id, entregas_id),
    FOREIGN KEY (produtos_id) REFERENCES produtos(id),
    FOREIGN KEY (entregas_id) REFERENCES entregas(id)
) ENGINE=InnoDB;

