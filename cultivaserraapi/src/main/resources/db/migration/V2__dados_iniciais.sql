-- Dados iniciais do CultivaSerra (mesmo conteúdo final das migrations da versão em MySQL).

-- Regiões agrícolas
INSERT INTO regioes_agricolas (nome, estado, descricao) VALUES
    ('Região Serrana do Espírito Santo', 'ES', 'Região foco inicial da solução CultivaSerra.');

INSERT INTO regioes_agricolas (nome, estado, descricao, caracteristicas, culturas_recomendadas) VALUES
    ('CAPARAO', 'ES', 'Regiao agricola da Serra Capixaba com altitude elevada e clima mais frio.',
     'Altitude elevada; clima mais frio; forte producao de cafe arabica e cafes especiais; fruticultura de clima frio; pecuaria leiteira.',
     'Cafe arabica; cafes especiais; fruticultura de clima frio; pecuaria leiteira'),
    ('SERRANA_CENTRAL', 'ES', 'Regiao agricola central da Serra Capixaba com agricultura familiar forte e clima ameno.',
     'Agricultura familiar forte; clima ameno; alta diversidade produtiva; hortalicas; cafe arabica; avicultura; flores; agroturismo.',
     'Hortalicas; cafe arabica; flores; fruticultura; avicultura; agroturismo'),
    ('SERRANA_NORTE', 'ES', 'Regiao agricola de transicao entre clima serrano e clima mais quente.',
     'Transicao entre clima serrano e clima mais quente; cafe arabica e conilon; fruticultura; pecuaria.',
     'Cafe arabica em areas altas; cafe conilon em areas quentes; fruticultura; pecuaria'),
    ('SERRANA_SUL', 'ES', 'Regiao agricola de transicao para clima mais quente.',
     'Transicao para clima mais quente; cafe; pecuaria leiteira; cana-de-acucar; sistemas produtivos diversificados.',
     'Cafe; pecuaria leiteira; cana-de-acucar; culturas adaptadas a transicao climatica');

-- Municípios
INSERT INTO municipios (nome, estado, codigo_ibge, altitude_media) VALUES
    ('Santa Teresa', 'ES', '3204608', 655.00),
    ('Santa Leopoldina', 'ES', '3204509', 146.00),
    ('Venda Nova do Imigrante', 'ES', '3205068', 750.00),
    ('Domingos Martins', 'ES', '3201902', 542.00),
    ('Afonso Cláudio', 'ES', '3200102', 380.00);

-- Vínculo antigo com a região inicial (desativado) e vínculo atual com as regiões da Serra Capixaba
INSERT INTO municipio_regiao_agricola (municipio_id, regiao_agricola_id, ativo)
SELECT m.id, r.id, FALSE
FROM municipios m
JOIN regioes_agricolas r ON r.nome = 'Região Serrana do Espírito Santo';

INSERT INTO municipio_regiao_agricola (municipio_id, regiao_agricola_id, ativo)
SELECT m.id, r.id, TRUE
FROM municipios m
JOIN regioes_agricolas r ON r.nome = CASE
        WHEN m.nome = 'Santa Teresa' THEN 'SERRANA_NORTE'
        ELSE 'SERRANA_CENTRAL'
    END;

-- Tipos de solo e de irrigação
INSERT INTO tipos_solo (nome, descricao) VALUES
    ('Latossolo', 'Solo profundo, bem drenado e comum em áreas agricultáveis.'),
    ('Argissolo', 'Solo com horizonte B textural e variação relevante de fertilidade.'),
    ('Cambissolo', 'Solo jovem, comum em relevos ondulados da região serrana.');

INSERT INTO tipos_irrigacao (nome, descricao) VALUES
    ('Sequeiro', 'Cultivo sem irrigação artificial.'),
    ('Gotejamento', 'Irrigação localizada com alta eficiência.'),
    ('Aspersão', 'Irrigação por aspersores para diferentes topografias.'),
    ('Pivô central', 'Irrigação mecanizada para áreas compatíveis.');

-- Culturas
INSERT INTO culturas (nome, nome_cientifico, ciclo_dias, exigencia_hidrica, exigencia_nutricional, impacto_solo, familia_botanica, rentabilidade_media, descricao) VALUES
    ('Café arábica', 'Coffea arabica', 1460, 'Média', 'Alta', 'Perene', 'Rubiaceae', 14000.00, 'Cultura estratégica para áreas serranas de altitude.'),
    ('Milho', 'Zea mays', 140, 'Média', 'Alta', 'Moderado', 'Poaceae', 4500.00, 'Boa opção para rotação e alimentação animal.'),
    ('Feijão', 'Phaseolus vulgaris', 95, 'Média', 'Média', 'Melhora biológica', 'Fabaceae', 5200.00, 'Leguminosa útil para rotação e mercado regional.'),
    ('Tomate', 'Solanum lycopersicum', 120, 'Alta', 'Alta', 'Exigente', 'Solanaceae', 18000.00, 'Cultura de alto valor agregado com manejo intensivo.'),
    ('Alface', 'Lactuca sativa', 60, 'Alta', 'Média', 'Baixo impacto', 'Asteraceae', 8000.00, 'Folhosa de ciclo curto para diversificação.'),
    ('Brássicas', 'Brassica oleracea', 110, 'Média', 'Média', 'Cobertura moderada', 'Brassicaceae', 9000.00, 'Grupo relevante para diversificação em clima ameno.'),
    ('Adubação verde', 'Mix de espécies', 90, 'Baixa', 'Baixa', 'Proteção do solo', 'Diversas', 2500.00, 'Plantas de cobertura (como crotalária e mucuna) que protegem o solo, reciclam nutrientes e devolvem matéria orgânica.');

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

-- Usuário administrador
INSERT INTO usuarios (nome, email, senha, perfil, ativo, data_criacao, data_atualizacao) VALUES (
    'Administrador',
    'admin@cultivaserra.com',
    '$2a$10$fJnGey9m15l7HWrZt4MwsuugjvGep.aN51N/gLvmvqFQuLvi1AJey',
    'ADMIN',
    TRUE,
    CURRENT_TIMESTAMP,
    CURRENT_TIMESTAMP
);

-- Parâmetros regionais
INSERT INTO parametros_regionais (regiao_agricola_id, chave, valor, descricao)
SELECT r.id, p.chave, p.valor, p.descricao
FROM regioes_agricolas r
CROSS JOIN (VALUES
    ('altitude_cafe_min', '600', 'Altitude mínima sugerida para café arábica de montanha.'),
    ('altitude_cafe_max', '1200', 'Altitude máxima sugerida para café arábica de montanha.'),
    ('declividade_alerta', '20', 'Declividade a partir da qual o sistema sinaliza maior risco de erosão.')
) AS p (chave, valor, descricao)
WHERE r.nome = 'Região Serrana do Espírito Santo';
