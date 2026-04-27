-- V__alterar_tabela_analises_solo.sql
-- Ajusta a tabela analises_solo para suportar o modelo de fertilidade do solo

ALTER TABLE analises_solo
    DROP COLUMN nitrogenio,
    DROP COLUMN saturacao_bases,
    ADD COLUMN h_al DECIMAL(10,2) NULL AFTER aluminio,
    ADD COLUMN sodio DECIMAL(10,2) NULL AFTER h_al,
    ADD COLUMN p_rem DECIMAL(10,2) NULL AFTER sodio,
    ADD COLUMN ctc_total DECIMAL(10,2) NULL AFTER p_rem,
    ADD COLUMN ctc_efetiva DECIMAL(10,2) NULL AFTER ctc_total,
    ADD COLUMN profundidade VARCHAR(20) NULL AFTER textura;