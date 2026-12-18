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


-- Base exclusiva da etapa 9. Insere somente IDs de demonstração quando ausentes.
INSERT IGNORE INTO cargos(id,cargo,descricao,salario,permissoes) VALUES
(1,'Gerente','Gerenciamento',3500,'produtos,funcionarios,cargos,caixa,entregas'),
(2,'Caixa','Registro de vendas',1800,'caixa,entregas'),
(3,'Estoquista','Controle de estoque',1800,'produtos'),
(4,'Entregador','Entregas',1800,'caixa,entregas');

-- Contas fictícias LOCAIS: troque a senha antes de uso real.
INSERT IGNORE INTO usuarios(id,login,senha) VALUES
(1,'admin','pbkdf2:eFh4Nx064VXcddDJolK6rg==:fvPC4yHQOyY5vdnUCCE+wE/tas6EyT3JwxqzZgR2V4M='),(2,'funcionario_teste','pbkdf2:3XSNkzeYE2lJByzzSeBwkA==:FGeMMBOKdws37JkRiCWnq2GviawZXExTWl7uyg2zOSE=');
INSERT IGNORE INTO funcionarios(id,nome,cpf,telefone,email,usuarios_id,cargos_id) VALUES
(1,'Gerente Demo','00000000000','21900000000','gerente@example.invalid',1,1),
(2,'Caixa Demo','00000000001','21900000001','caixa@example.invalid',2,2);
INSERT IGNORE INTO produtos(id,nome,dataDeVencimento,peso,marca,fornecedor,estoque,valor) VALUES
(1,'Arroz','2027-12-31','1kg','Marca Teste','Fornecedor Teste',20,5.99),
(2,'Feijao','2027-12-31','1kg','Marca Teste','Fornecedor Teste',16,6.99);
