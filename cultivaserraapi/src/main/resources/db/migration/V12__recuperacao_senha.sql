-- "Esqueci minha senha": cada pedido gera um código de uso único, enviado por e-mail.
-- Guardamos só o hash SHA-256 do código; quem vê o banco não consegue usar o link.
CREATE TABLE tokens_recuperacao_senha (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    token_hash CHAR(64) NOT NULL UNIQUE,
    criado_em DATETIME NOT NULL,
    expira_em DATETIME NOT NULL,
    usado_em DATETIME NULL,
    CONSTRAINT fk_token_recuperacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios (id) ON DELETE CASCADE
);
