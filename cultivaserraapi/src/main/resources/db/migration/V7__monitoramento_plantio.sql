ALTER TABLE plantios
    ADD COLUMN data_previsao_colheita DATE NULL AFTER data_inicio;

CREATE TABLE plantio_ocorrencias (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    plantio_id BIGINT NOT NULL,
    data_ocorrencia DATE NOT NULL,
    tipo VARCHAR(40) NOT NULL,
    descricao TEXT NOT NULL,
    data_registro DATETIME NOT NULL,
    CONSTRAINT fk_ocorrencia_plantio FOREIGN KEY (plantio_id) REFERENCES plantios(id) ON DELETE CASCADE
);

CREATE INDEX idx_ocorrencia_plantio_data ON plantio_ocorrencias (plantio_id, data_ocorrencia);
