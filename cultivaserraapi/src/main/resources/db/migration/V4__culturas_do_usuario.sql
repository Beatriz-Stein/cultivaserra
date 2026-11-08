-- Culturas que o produtor planta ou consegue plantar (tem muda, mercado e costume). A tela "O que plantar?" mostra
-- primeiro as sugestões entre elas; as demais aparecem à parte, como opções para conhecer.
CREATE TABLE usuario_culturas (
    usuario_id BIGINT NOT NULL REFERENCES usuarios (id) ON DELETE CASCADE,
    cultura_id BIGINT NOT NULL REFERENCES culturas (id) ON DELETE CASCADE,
    PRIMARY KEY (usuario_id, cultura_id)
);
