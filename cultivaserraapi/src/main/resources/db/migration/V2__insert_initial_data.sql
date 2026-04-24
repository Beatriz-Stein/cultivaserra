INSERT INTO regioes_agricolas (id, nome, estado, descricao)
VALUES (1, 'Região Serrana do Espírito Santo', 'ES', 'Região foco inicial da solução CultivaSerra.');

INSERT INTO municipios (regiao_agricola_id, nome, estado, codigo_ibge, altitude_media) VALUES
    (1, 'Santa Teresa', 'ES', '3204608', 655.00),
    (1, 'Santa Leopoldina', 'ES', '3204509', 146.00),
    (1, 'Venda Nova do Imigrante', 'ES', '3205068', 750.00),
    (1, 'Domingos Martins', 'ES', '3201902', 542.00),
    (1, 'Afonso Cláudio', 'ES', '3200102', 380.00);

INSERT INTO tipos_solo (nome, descricao) VALUES
    ('Latossolo', 'Solo profundo, bem drenado e comum em áreas agricultáveis.'),
    ('Argissolo', 'Solo com horizonte B textural e variação relevante de fertilidade.'),
    ('Cambissolo', 'Solo jovem, comum em relevos ondulados da região serrana.');

INSERT INTO tipos_irrigacao (nome, descricao) VALUES
    ('Sequeiro', 'Cultivo sem irrigação artificial.'),
    ('Gotejamento', 'Irrigação localizada com alta eficiência.'),
    ('Aspersão', 'Irrigação por aspersores para diferentes topografias.'),
    ('Pivô central', 'Irrigação mecanizada para áreas compatíveis.');

INSERT INTO culturas (nome, nome_cientifico, ciclo_dias, exigencia_hidrica, exigencia_nutricional, impacto_solo, familia_botanica, rentabilidade_media, descricao) VALUES
    ('Café arábica', 'Coffea arabica', 1460, 'Média', 'Alta', 'Perene', 'Rubiaceae', 14000.00, 'Cultura estratégica para áreas serranas de altitude.'),
    ('Milho', 'Zea mays', 140, 'Média', 'Alta', 'Moderado', 'Poaceae', 4500.00, 'Boa opção para rotação e alimentação animal.'),
    ('Feijão', 'Phaseolus vulgaris', 95, 'Média', 'Média', 'Melhora biológica', 'Fabaceae', 5200.00, 'Leguminosa útil para rotação e mercado regional.'),
    ('Tomate', 'Solanum lycopersicum', 120, 'Alta', 'Alta', 'Exigente', 'Solanaceae', 18000.00, 'Cultura de alto valor agregado com manejo intensivo.'),
    ('Alface', 'Lactuca sativa', 60, 'Alta', 'Média', 'Baixo impacto', 'Asteraceae', 8000.00, 'Folhosa de ciclo curto para diversificação.'),
    ('Brássicas', 'Brassica oleracea', 110, 'Média', 'Média', 'Cobertura moderada', 'Brassicaceae', 9000.00, 'Grupo relevante para diversificação em clima ameno.'),
    ('Planta de cobertura / Adubação verde', 'Mix de espécies', 90, 'Baixa', 'Baixa', 'Proteção do solo', 'Diversas', 2500.00, 'Estratégia para cobertura, ciclagem de nutrientes e conservação.');

INSERT INTO usuarios (nome, email, senha, perfil, ativo, data_criacao, data_atualizacao)
VALUES (
    'Administrador',
    'admin@cultivaserra.com',
    '$2a$10$fJnGey9m15l7HWrZt4MwsuugjvGep.aN51N/gLvmvqFQuLvi1AJey',
    'ADMIN',
    b'1',
    NOW(),
    NOW()
);

INSERT INTO parametros_regionais (regiao_agricola_id, chave, valor, descricao) VALUES
    (1, 'altitude_cafe_min', '600', 'Altitude mínima sugerida para café arábica de montanha.'),
    (1, 'altitude_cafe_max', '1200', 'Altitude máxima sugerida para café arábica de montanha.'),
    (1, 'declividade_alerta', '20', 'Declividade a partir da qual o sistema sinaliza maior risco de erosão.');
