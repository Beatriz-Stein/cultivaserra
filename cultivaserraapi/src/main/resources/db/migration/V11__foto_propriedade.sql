-- Foto da propriedade: "sugerida:<chave>" (foto escolhida na lista do sistema)
-- ou a foto enviada pelo produtor, já reduzida no navegador, como data URL (data:image/jpeg;base64,...).
ALTER TABLE propriedades ADD COLUMN foto MEDIUMTEXT NULL;
