-- Ao excluir uma propriedade ou um talhão, os dados que dependem dele são excluídos junto
-- (antes a exclusão falhava com erro quando havia análises, plantios ou recomendações).

ALTER TABLE talhoes DROP FOREIGN KEY fk_talhao_propriedade;
ALTER TABLE talhoes ADD CONSTRAINT fk_talhao_propriedade
    FOREIGN KEY (propriedade_id) REFERENCES propriedades(id) ON DELETE CASCADE;

ALTER TABLE analises_solo DROP FOREIGN KEY fk_analise_talhao;
ALTER TABLE analises_solo ADD CONSTRAINT fk_analise_talhao
    FOREIGN KEY (talhao_id) REFERENCES talhoes(id) ON DELETE CASCADE;

ALTER TABLE plantios DROP FOREIGN KEY fk_plantio_talhao;
ALTER TABLE plantios ADD CONSTRAINT fk_plantio_talhao
    FOREIGN KEY (talhao_id) REFERENCES talhoes(id) ON DELETE CASCADE;

ALTER TABLE plantios_fertilizantes DROP FOREIGN KEY fk_plantiofert_plantio;
ALTER TABLE plantios_fertilizantes ADD CONSTRAINT fk_plantiofert_plantio
    FOREIGN KEY (plantio_id) REFERENCES plantios(id) ON DELETE CASCADE;

ALTER TABLE recomendacoes_rotacao DROP FOREIGN KEY fk_recomendacao_talhao;
ALTER TABLE recomendacoes_rotacao ADD CONSTRAINT fk_recomendacao_talhao
    FOREIGN KEY (talhao_id) REFERENCES talhoes(id) ON DELETE CASCADE;

ALTER TABLE recomendacao_itens DROP FOREIGN KEY fk_recomendacao_item_rotacao;
ALTER TABLE recomendacao_itens ADD CONSTRAINT fk_recomendacao_item_rotacao
    FOREIGN KEY (recomendacao_rotacao_id) REFERENCES recomendacoes_rotacao(id) ON DELETE CASCADE;
