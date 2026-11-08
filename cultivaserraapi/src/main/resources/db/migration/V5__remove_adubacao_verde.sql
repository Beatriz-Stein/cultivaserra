-- Adubação verde sai do catálogo: o Manual do Incaper não traz calagem nem adubação para ela, e o sistema só
-- mantém recomendações com referência. Se algum plantio antigo já usa a cultura, ela fica (o plantio não se perde).
DELETE FROM culturas c
WHERE c.nome = 'Adubação verde'
  AND NOT EXISTS (SELECT 1 FROM plantios p WHERE p.cultura_id = c.id)
  AND NOT EXISTS (SELECT 1 FROM recomendacao_itens r WHERE r.cultura_id = c.id);
