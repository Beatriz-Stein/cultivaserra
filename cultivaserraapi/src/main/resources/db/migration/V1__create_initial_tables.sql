CREATE TABLE regioes_agricolas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    estado VARCHAR(80) NOT NULL,
    descricao TEXT
);

CREATE TABLE usuarios (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(180) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    perfil VARCHAR(30) NOT NULL,
    ativo BIT NOT NULL,
    data_criacao DATETIME NOT NULL,
    data_atualizacao DATETIME NOT NULL
);

CREATE TABLE municipios (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    regiao_agricola_id BIGINT NOT NULL,
    nome VARCHAR(120) NOT NULL,
    estado VARCHAR(80) NOT NULL,
    codigo_ibge VARCHAR(20),
    altitude_media DECIMAL(10,2),
    CONSTRAINT fk_municipio_regiao FOREIGN KEY (regiao_agricola_id) REFERENCES regioes_agricolas(id)
);

CREATE TABLE tipos_solo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT
);

CREATE TABLE tipos_irrigacao (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(120) NOT NULL,
    descricao TEXT
);

CREATE TABLE culturas (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    nome_cientifico VARCHAR(180),
    ciclo_dias INT,
    exigencia_hidrica VARCHAR(120),
    exigencia_nutricional VARCHAR(120),
    impacto_solo VARCHAR(120),
    familia_botanica VARCHAR(120),
    rentabilidade_media DECIMAL(12,2),
    descricao TEXT
);

CREATE TABLE fertilizantes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(150) NOT NULL,
    tipo VARCHAR(120),
    composicao VARCHAR(255),
    fabricante VARCHAR(150),
    descricao TEXT
);

CREATE TABLE propriedades (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    usuario_id BIGINT NOT NULL,
    municipio_id BIGINT NOT NULL,
    nome VARCHAR(150) NOT NULL,
    localizacao VARCHAR(255),
    area_total DECIMAL(12,2),
    area_cultivavel DECIMAL(12,2),
    altitude DECIMAL(10,2),
    declividade DECIMAL(10,2),
    observacoes TEXT,
    data_criacao DATETIME NOT NULL,
    data_atualizacao DATETIME NOT NULL,
    CONSTRAINT fk_propriedade_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id),
    CONSTRAINT fk_propriedade_municipio FOREIGN KEY (municipio_id) REFERENCES municipios(id)
);

CREATE TABLE talhoes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    propriedade_id BIGINT NOT NULL,
    nome VARCHAR(120) NOT NULL,
    area DECIMAL(12,2),
    tipo_solo_id BIGINT,
    tipo_irrigacao_id BIGINT,
    altitude DECIMAL(10,2),
    declividade DECIMAL(10,2),
    exposicao_solar VARCHAR(120),
    risco_erosao VARCHAR(120),
    observacoes TEXT,
    data_criacao DATETIME NOT NULL,
    data_atualizacao DATETIME NOT NULL,
    CONSTRAINT fk_talhao_propriedade FOREIGN KEY (propriedade_id) REFERENCES propriedades(id),
    CONSTRAINT fk_talhao_tipo_solo FOREIGN KEY (tipo_solo_id) REFERENCES tipos_solo(id),
    CONSTRAINT fk_talhao_tipo_irrigacao FOREIGN KEY (tipo_irrigacao_id) REFERENCES tipos_irrigacao(id)
);

CREATE TABLE analises_solo (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    talhao_id BIGINT NOT NULL,
    data_analise DATE NOT NULL,
    ph DECIMAL(10,2),
    materia_organica DECIMAL(10,2),
    nitrogenio DECIMAL(10,2),
    fosforo DECIMAL(10,2),
    potassio DECIMAL(10,2),
    calcio DECIMAL(10,2),
    magnesio DECIMAL(10,2),
    enxofre DECIMAL(10,2),
    aluminio DECIMAL(10,2),
    saturacao_bases DECIMAL(10,2),
    textura VARCHAR(120),
    observacoes TEXT,
    arquivo_laudo VARCHAR(255),
    CONSTRAINT fk_analise_talhao FOREIGN KEY (talhao_id) REFERENCES talhoes(id)
);

CREATE TABLE plantios (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    talhao_id BIGINT NOT NULL,
    cultura_id BIGINT NOT NULL,
    data_inicio DATE NOT NULL,
    data_fim DATE,
    area_plantada DECIMAL(12,2),
    produtividade DECIMAL(12,2),
    custo_estimado DECIMAL(14,2),
    receita_estimada DECIMAL(14,2),
    status VARCHAR(80),
    observacoes TEXT,
    CONSTRAINT fk_plantio_talhao FOREIGN KEY (talhao_id) REFERENCES talhoes(id),
    CONSTRAINT fk_plantio_cultura FOREIGN KEY (cultura_id) REFERENCES culturas(id)
);

CREATE TABLE plantios_fertilizantes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plantio_id BIGINT NOT NULL,
    fertilizante_id BIGINT NOT NULL,
    data_aplicacao DATE NOT NULL,
    quantidade DECIMAL(12,2),
    unidade_medida VARCHAR(50),
    finalidade VARCHAR(120),
    observacoes TEXT,
    CONSTRAINT fk_plantiofert_plantio FOREIGN KEY (plantio_id) REFERENCES plantios(id),
    CONSTRAINT fk_plantiofert_fertilizante FOREIGN KEY (fertilizante_id) REFERENCES fertilizantes(id)
);

CREATE TABLE recomendacoes_rotacao (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    talhao_id BIGINT NOT NULL,
    usuario_id BIGINT NOT NULL,
    data_geracao DATETIME NOT NULL,
    tipo_cenario VARCHAR(60) NOT NULL,
    pontuacao_sustentabilidade DECIMAL(10,2),
    pontuacao_rentabilidade DECIMAL(10,2),
    pontuacao_risco DECIMAL(10,2),
    resumo TEXT,
    justificativa TEXT,
    CONSTRAINT fk_recomendacao_talhao FOREIGN KEY (talhao_id) REFERENCES talhoes(id),
    CONSTRAINT fk_recomendacao_usuario FOREIGN KEY (usuario_id) REFERENCES usuarios(id)
);

CREATE TABLE recomendacao_itens (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    recomendacao_rotacao_id BIGINT NOT NULL,
    ordem INT NOT NULL,
    cultura_id BIGINT NOT NULL,
    periodo_inicio DATE,
    periodo_fim DATE,
    observacoes TEXT,
    CONSTRAINT fk_recomendacao_item_rotacao FOREIGN KEY (recomendacao_rotacao_id) REFERENCES recomendacoes_rotacao(id),
    CONSTRAINT fk_recomendacao_item_cultura FOREIGN KEY (cultura_id) REFERENCES culturas(id)
);

CREATE TABLE parametros_regionais (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    regiao_agricola_id BIGINT NOT NULL,
    chave VARCHAR(120) NOT NULL,
    valor VARCHAR(255) NOT NULL,
    descricao TEXT,
    CONSTRAINT fk_parametro_regiao FOREIGN KEY (regiao_agricola_id) REFERENCES regioes_agricolas(id)
);
