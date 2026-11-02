-- Nome mais curto e conhecido pelo produtor; o termo "planta de cobertura" passa para a descrição.
UPDATE culturas
SET nome = 'Adubação verde',
    descricao = 'Plantas de cobertura (como crotalária e mucuna) que protegem o solo, reciclam nutrientes e devolvem matéria orgânica.'
WHERE nome = 'Planta de cobertura / Adubação verde';
