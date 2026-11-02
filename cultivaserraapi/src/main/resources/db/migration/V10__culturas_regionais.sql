-- Culturas comuns na região serrana e de transição do Espírito Santo.
-- ciclo_dias: tempo até a primeira colheita. Rentabilidade média em R$/ha/ano, valor de referência aproximado.
INSERT INTO culturas (nome, nome_cientifico, ciclo_dias, exigencia_hidrica, exigencia_nutricional, impacto_solo, familia_botanica, rentabilidade_media, descricao) VALUES
    ('Banana-prata', 'Musa spp. (grupo AAB)', 395, 'Alta', 'Alta', 'Cobertura moderada', 'Musaceae', 12000.00, 'A banana mais plantada no ES. Planta rústica, de boa aceitação no mercado; produz o ano todo.'),
    ('Banana-nanica', 'Musa spp. (grupo AAA)', 365, 'Alta', 'Alta', 'Cobertura moderada', 'Musaceae', 13000.00, 'Porte baixo e cacho grande. Sensível ao frio e ao vento: prefere áreas mais baixas e abrigadas.'),
    ('Banana-maçã', 'Musa spp. (grupo AAB)', 400, 'Média', 'Alta', 'Cobertura moderada', 'Musaceae', 16000.00, 'Fruta de alto valor, mas muito sensível ao mal-do-panamá: use mudas sadias e áreas sem histórico da doença.'),
    ('Banana-da-terra', 'Musa spp. (grupo AAB)', 450, 'Alta', 'Alta', 'Cobertura moderada', 'Musaceae', 14000.00, 'Fruto grande, consumido cozido ou frito. Ciclo mais longo que o das outras bananas.'),
    ('Gengibre', 'Zingiber officinale', 270, 'Média', 'Alta', 'Exigente', 'Zingiberaceae', 30000.00, 'Muito cultivado em Santa Leopoldina. Precisa de solo solto, bem drenado e rico em matéria orgânica; evite replantar na mesma área por 3 a 4 anos.'),
    ('Pimenta-do-reino', 'Piper nigrum', 730, 'Média', 'Alta', 'Perene', 'Piperaceae', 20000.00, 'Trepadeira perene que precisa de tutor e de clima quente. Rende mais nas regiões baixas do ES.'),
    ('Cana-de-açúcar', 'Saccharum officinarum', 365, 'Média', 'Alta', 'Cobertura moderada', 'Poaceae', 6000.00, 'Usada para garapa, rapadura, melado e trato do gado. Rebrota por vários anos depois do corte.'),
    ('Aipim (mandioca)', 'Manihot esculenta', 300, 'Baixa', 'Baixa', 'Moderado', 'Euphorbiaceae', 7000.00, 'Rústico: tolera solo ácido e pouca chuva. Boa opção para áreas de solo mais fraco.'),
    ('Inhame', 'Colocasia esculenta', 240, 'Alta', 'Média', 'Moderado', 'Araceae', 15000.00, 'Tradicional na região serrana do ES. Gosta de solo úmido, solto e rico em matéria orgânica.');
