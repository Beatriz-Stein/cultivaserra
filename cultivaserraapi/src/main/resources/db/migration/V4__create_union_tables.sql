CREATE TABLE `cultivaserradb`.`municipio_regiao_agricola` (
  `municipio_id` BIGINT NOT NULL,
  `regiao_agricola_id` BIGINT NOT NULL,
  `ativo` BIT(1) NOT NULL DEFAULT 1,
  `data_criacao` DATETIME NOT NULL,
  `data_atualizacao` DATETIME NOT NULL,
  PRIMARY KEY (`municipio_id`, `regiao_agricola_id`),
  INDEX `fk_municipio_regiao_agricola_regiao_agricola_idx` (`regiao_agricola_id` ASC) VISIBLE,
  CONSTRAINT `fk_municipio_regiao_agricola_municipio`
    FOREIGN KEY (`municipio_id`)
    REFERENCES `cultivaserradb`.`municipios` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION,
  CONSTRAINT `fk_municipio_regiao_agricola_regiao_agricola`
    FOREIGN KEY (`regiao_agricola_id`)
    REFERENCES `cultivaserradb`.`regioes_agricolas` (`id`)
    ON DELETE NO ACTION
    ON UPDATE NO ACTION);

INSERT INTO municipio_regiao_agricola(municipio_id, regiao_agricola_id, ativo, data_criacao, data_atualizacao)
SELECT id, regiao_agricola_id, 1, NOW(), NOW() FROM municipios;

ALTER TABLE `cultivaserradb`.`municipios` 
DROP FOREIGN KEY `fk_municipio_regiao`;
ALTER TABLE `cultivaserradb`.`municipios` 
DROP COLUMN `regiao_agricola_id`,
DROP INDEX `fk_municipio_regiao` ;
;