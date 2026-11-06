-- Produtividade que o produtor espera colher (café em sacas/ha, banana em t/ha). Usada na adubação de produção
-- do Manual do Incaper (p. 115–116 e 134–136). Diferente de "produtividade", que é a colhida, informada no encerramento.
ALTER TABLE plantios ADD COLUMN produtividade_esperada DECIMAL(10,2);
