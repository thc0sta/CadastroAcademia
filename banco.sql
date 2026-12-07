-- Opcional: o programa ja cria o banco e a tabela sozinho na primeira vez.
-- Use este script apenas se quiser criar manualmente (phpMyAdmin > aba SQL).
CREATE DATABASE IF NOT EXISTS academia;
USE academia;

CREATE TABLE IF NOT EXISTS aluno (
    id       INT AUTO_INCREMENT PRIMARY KEY,
    nome     VARCHAR(100),
    idade    INT,
    peso     FLOAT,
    altura   FLOAT,
    objetivo VARCHAR(200)
);
