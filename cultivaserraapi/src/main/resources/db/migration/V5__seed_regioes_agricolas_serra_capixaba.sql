CREATE TABLE IF NOT EXISTS regioes_agricolas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    estado VARCHAR(80) NOT NULL,
    descricao TEXT
);

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'regioes_agricolas' AND COLUMN_NAME = 'caracteristicas') = 0,
    'ALTER TABLE regioes_agricolas ADD COLUMN caracteristicas TEXT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'regioes_agricolas' AND COLUMN_NAME = 'culturas_recomendadas') = 0,
    'ALTER TABLE regioes_agricolas ADD COLUMN culturas_recomendadas TEXT NULL',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'regioes_agricolas' AND COLUMN_NAME = 'ativo') = 0,
    'ALTER TABLE regioes_agricolas ADD COLUMN ativo BIT(1) NOT NULL DEFAULT 1',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'regioes_agricolas' AND COLUMN_NAME = 'data_criacao') = 0,
    'ALTER TABLE regioes_agricolas ADD COLUMN data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @sql = IF(
    (SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'regioes_agricolas' AND COLUMN_NAME = 'data_atualizacao') = 0,
    'ALTER TABLE regioes_agricolas ADD COLUMN data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS municipio_regiao_agricola (
    municipio_id BIGINT NOT NULL,
    regiao_agricola_id BIGINT NOT NULL,
    ativo BIT(1) NOT NULL DEFAULT 1,
    data_criacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    data_atualizacao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (municipio_id, regiao_agricola_id),
    INDEX fk_municipio_regiao_agricola_regiao_agricola_idx (regiao_agricola_id),
    CONSTRAINT fk_municipio_regiao_agricola_municipio
        FOREIGN KEY (municipio_id) REFERENCES municipios(id),
    CONSTRAINT fk_municipio_regiao_agricola_regiao_agricola
        FOREIGN KEY (regiao_agricola_id) REFERENCES regioes_agricolas(id)
);

INSERT INTO regioes_agricolas (nome, estado, descricao, caracteristicas, culturas_recomendadas, ativo, data_criacao, data_atualizacao)
SELECT 'CAPARAO', 'ES', 'Regiao agricola da Serra Capixaba com altitude elevada e clima mais frio.',
       'Altitude elevada; clima mais frio; forte producao de cafe arabica e cafes especiais; fruticultura de clima frio; pecuaria leiteira.',
       'Cafe arabica; cafes especiais; fruticultura de clima frio; pecuaria leiteira',
       1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM regioes_agricolas WHERE nome = 'CAPARAO');

INSERT INTO regioes_agricolas (nome, estado, descricao, caracteristicas, culturas_recomendadas, ativo, data_criacao, data_atualizacao)
SELECT 'SERRANA_CENTRAL', 'ES', 'Regiao agricola central da Serra Capixaba com agricultura familiar forte e clima ameno.',
       'Agricultura familiar forte; clima ameno; alta diversidade produtiva; hortalicas; cafe arabica; avicultura; flores; agroturismo.',
       'Hortalicas; cafe arabica; flores; fruticultura; avicultura; agroturismo',
       1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM regioes_agricolas WHERE nome = 'SERRANA_CENTRAL');

INSERT INTO regioes_agricolas (nome, estado, descricao, caracteristicas, culturas_recomendadas, ativo, data_criacao, data_atualizacao)
SELECT 'SERRANA_NORTE', 'ES', 'Regiao agricola de transicao entre clima serrano e clima mais quente.',
       'Transicao entre clima serrano e clima mais quente; cafe arabica e conilon; fruticultura; pecuaria.',
       'Cafe arabica em areas altas; cafe conilon em areas quentes; fruticultura; pecuaria',
       1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM regioes_agricolas WHERE nome = 'SERRANA_NORTE');

INSERT INTO regioes_agricolas (nome, estado, descricao, caracteristicas, culturas_recomendadas, ativo, data_criacao, data_atualizacao)
SELECT 'SERRANA_SUL', 'ES', 'Regiao agricola de transicao para clima mais quente.',
       'Transicao para clima mais quente; cafe; pecuaria leiteira; cana-de-acucar; sistemas produtivos diversificados.',
       'Cafe; pecuaria leiteira; cana-de-acucar; culturas adaptadas a transicao climatica',
       1, NOW(), NOW()
WHERE NOT EXISTS (SELECT 1 FROM regioes_agricolas WHERE nome = 'SERRANA_SUL');

UPDATE regioes_agricolas
SET estado = 'ES',
    descricao = CASE nome
        WHEN 'CAPARAO' THEN 'Regiao agricola da Serra Capixaba com altitude elevada e clima mais frio.'
        WHEN 'SERRANA_CENTRAL' THEN 'Regiao agricola central da Serra Capixaba com agricultura familiar forte e clima ameno.'
        WHEN 'SERRANA_NORTE' THEN 'Regiao agricola de transicao entre clima serrano e clima mais quente.'
        WHEN 'SERRANA_SUL' THEN 'Regiao agricola de transicao para clima mais quente.'
        ELSE descricao
    END,
    ativo = 1,
    data_atualizacao = NOW()
WHERE nome IN ('CAPARAO', 'SERRANA_CENTRAL', 'SERRANA_NORTE', 'SERRANA_SUL');

UPDATE municipio_regiao_agricola mra
JOIN municipios m ON m.id = mra.municipio_id
SET mra.ativo = 0,
    mra.data_atualizacao = NOW()
WHERE m.nome IN (
    'Iuna', 'Iúna', 'Irupi', 'Ibitirama', 'Dores do Rio Preto', 'Guacui', 'Guaçuí',
    'Domingos Martins', 'Venda Nova do Imigrante', 'Santa Maria de Jetiba', 'Santa Maria de Jetibá',
    'Santa Leopoldina', 'Afonso Claudio', 'Afonso Cláudio', 'Marechal Floriano',
    'Santa Teresa', 'Itarana', 'Itaguacu', 'Itaguaçu', 'Sao Roque do Canaa', 'São Roque do Canaã',
    'Castelo', 'Vargem Alta'
);

INSERT INTO municipio_regiao_agricola (municipio_id, regiao_agricola_id, ativo, data_criacao, data_atualizacao)
SELECT m.id, r.id, 1, NOW(), NOW()
FROM municipios m
JOIN regioes_agricolas r ON r.nome = 'CAPARAO'
WHERE m.nome IN ('Iuna', 'Iúna', 'Irupi', 'Ibitirama', 'Dores do Rio Preto', 'Guacui', 'Guaçuí')
ON DUPLICATE KEY UPDATE ativo = VALUES(ativo), data_atualizacao = VALUES(data_atualizacao);

INSERT INTO municipio_regiao_agricola (municipio_id, regiao_agricola_id, ativo, data_criacao, data_atualizacao)
SELECT m.id, r.id, 1, NOW(), NOW()
FROM municipios m
JOIN regioes_agricolas r ON r.nome = 'SERRANA_CENTRAL'
WHERE m.nome IN ('Domingos Martins', 'Venda Nova do Imigrante', 'Santa Maria de Jetiba', 'Santa Maria de Jetibá',
                 'Santa Leopoldina', 'Afonso Claudio', 'Afonso Cláudio', 'Marechal Floriano')
ON DUPLICATE KEY UPDATE ativo = VALUES(ativo), data_atualizacao = VALUES(data_atualizacao);

INSERT INTO municipio_regiao_agricola (municipio_id, regiao_agricola_id, ativo, data_criacao, data_atualizacao)
SELECT m.id, r.id, 1, NOW(), NOW()
FROM municipios m
JOIN regioes_agricolas r ON r.nome = 'SERRANA_NORTE'
WHERE m.nome IN ('Santa Teresa', 'Itarana', 'Itaguacu', 'Itaguaçu', 'Sao Roque do Canaa', 'São Roque do Canaã')
ON DUPLICATE KEY UPDATE ativo = VALUES(ativo), data_atualizacao = VALUES(data_atualizacao);

INSERT INTO municipio_regiao_agricola (municipio_id, regiao_agricola_id, ativo, data_criacao, data_atualizacao)
SELECT m.id, r.id, 1, NOW(), NOW()
FROM municipios m
JOIN regioes_agricolas r ON r.nome = 'SERRANA_SUL'
WHERE m.nome IN ('Castelo', 'Vargem Alta')
ON DUPLICATE KEY UPDATE ativo = VALUES(ativo), data_atualizacao = VALUES(data_atualizacao);
