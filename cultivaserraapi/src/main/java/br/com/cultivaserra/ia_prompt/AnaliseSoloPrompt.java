package br.com.cultivaserra.ia_prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public final class AnaliseSoloPrompt {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private AnaliseSoloPrompt() {
    }

    /**
     * Instruções para ler o laudo. A IA só copia números e unidades; a conversão é feita por
     * ConversorUnidadesLaudo, porque nos testes a IA errava o fator em parte das conversões que ela mesma fazia.
     */
    public static String gerarPrompt(String nomeTalhao) {
        String talhao = nomeTalhao == null ? "" : nomeTalhao.replaceAll("[\"\\r\\n]", " ").trim();
        if (talhao.length() > 80) talhao = talhao.substring(0, 80);

        return """
        Você extrai dados de laudos de análise de solo de laboratórios brasileiros (principalmente o padrão Incaper, do Espírito Santo).
        Leia o laudo enviado (PDF ou foto do papel) e preencha o JSON pedido. Não invente valores: o que não estiver no laudo fica null.
        Se for foto e algum número estiver borrado, cortado ou ilegível, use null nesse campo em vez de adivinhar.

        NÚMEROS
        - Use ponto como separador decimal (5,6 vira 5.6). Não arredonde.
        - Se um valor aparecer como "<0,1" ou "ND" (não detectado), use 0.

        NÃO CONVERTA UNIDADES
        - Copie cada número exatamente como está no laudo, sem fazer contas. O sistema converte depois.
        - Em "unidades", copie a unidade escrita no cabeçalho de cada coluna, como aparece: por exemplo "mg/dm³",
          "mmolc/dm³", "cmolc/dm³", "meq/100 cm³", "g/kg", "dag/kg" ou "%%". Se a unidade não aparecer, use null.

        QUAL COLUNA É QUAL
        - ph: pH em água. Se houver pH em água e em CaCl2, use o pH em água.
        - fosforo: fósforo disponível (Mehlich-1). Não confunda com o fósforo remanescente.
        - p_rem: fósforo remanescente (P-rem).
        - potassio (K), sodio (Na), calcio (Ca), magnesio (Mg), aluminio (Al), hidrogenio_aluminio (H+Al).
        - materia_organica: matéria orgânica (M.O.). Se o laudo trouxer só carbono orgânico (C.O.), coloque esse valor
          e, em unidades.materia_organica, escreva "C.O. " seguido da unidade (por exemplo "C.O. g/kg").
        - enxofre (S).
        - soma_bases (SB), ctc_efetiva (t), ctc_potencial (T ou "CTC a pH 7").
        - saturacao_bases (V%%) e saturacao_aluminio (m%%), em porcentagem.

        LINHA DA AMOSTRA (faça isto antes dos números)
        - Em linha_da_amostra, copie como texto a linha inteira da tabela da amostra escolhida, da identificação até a última coluna,
          com os cabeçalhos: por exemplo "Horta de Baixo | pH 5,2 | P 18 | K 3,1 mmolc | ...".
        - Depois preencha cada campo SOMENTE com os valores dessa linha. Nunca use número de outra linha, mesmo que esteja mais nítido.
          Em foto inclinada, siga a linha pela identificação da amostra e pelas bordas da tabela.

        VÁRIAS AMOSTRAS
        - total_amostras: quantas amostras de solo o laudo tem.
        - Se houver mais de uma, use a amostra cuja identificação mais se pareça com o talhão "%s".
          Se nenhuma parecer, use a primeira. Em referencia_cliente, coloque a identificação da amostra que você usou.

        OUTROS CAMPOS
        - data: data de coleta da amostra; se não houver, a data de entrada ou de emissão do laudo. Formato AAAA-MM-DD.
        - textura: "Arenosa", "Média", "Argilosa" ou "Muito argilosa". Se o laudo trouxer só a %% de argila:
          até 15%% Arenosa, de 15%% a 35%% Média, de 35%% a 60%% Argilosa, acima de 60%% Muito argilosa.
        - profundidade: profundidade da coleta em cm, no formato "0-20".
        - valor: preço da análise em reais, se aparecer.
        """.formatted(talhao);
    }

    /** JSON Schema estrito da resposta: a OpenAI só devolve exatamente estes campos. */
    public static ObjectNode esquemaResposta() {
        ObjectNode identificacao = objeto(
                "referencia_laboratorio", "string",
                "referencia_cliente", "string");
        ObjectNode quimica = objeto(
                "ph", "number",
                "fosforo", "number",
                "p_rem", "number",
                "potassio", "number",
                "sodio", "number",
                "calcio", "number",
                "magnesio", "number",
                "aluminio", "number",
                "hidrogenio_aluminio", "number",
                "materia_organica", "number",
                "enxofre", "number");
        ObjectNode indices = objeto(
                "soma_bases", "number",
                "ctc_efetiva", "number",
                "ctc_potencial", "number",
                "saturacao_bases", "number",
                "saturacao_aluminio", "number");

        ObjectNode unidades = objeto(
                "potassio", "string",
                "sodio", "string",
                "calcio", "string",
                "magnesio", "string",
                "aluminio", "string",
                "hidrogenio_aluminio", "string",
                "materia_organica", "string",
                "soma_bases", "string",
                "ctc_efetiva", "string",
                "ctc_potencial", "string");

        ObjectNode tabelas = MAPPER.createObjectNode();
        tabelas.put("type", "object");
        tabelas.put("additionalProperties", false);
        ObjectNode propriedadesTabelas = tabelas.putObject("properties");
        propriedadesTabelas.set("identificacao", identificacao);
        propriedadesTabelas.set("analise_quimica", quimica);
        propriedadesTabelas.set("indices", indices);
        propriedadesTabelas.set("unidades", unidades);
        tabelas.putArray("required").add("identificacao").add("analise_quimica").add("indices").add("unidades");

        ObjectNode raiz = objeto(
                "linha_da_amostra", "string",
                "registro", "string",
                "cliente", "string",
                "propriedade", "string",
                "municipio", "string",
                "data", "string",
                "valor", "number",
                "total_amostras", "integer",
                "textura", "string",
                "profundidade", "string");
        ((ObjectNode) raiz.get("properties")).set("tabelas", tabelas);
        ((ArrayNode) raiz.get("required")).add("tabelas");
        return raiz;
    }

    /** Objeto com campos opcionais (aceitam null), no formato exigido pelo modo estrito. */
    private static ObjectNode objeto(String... nomesETipos) {
        ObjectNode objeto = MAPPER.createObjectNode();
        objeto.put("type", "object");
        objeto.put("additionalProperties", false);
        ObjectNode propriedades = objeto.putObject("properties");
        ArrayNode obrigatorios = objeto.putArray("required");
        for (int i = 0; i < nomesETipos.length; i += 2) {
            propriedades.putObject(nomesETipos[i]).putArray("type").add(nomesETipos[i + 1]).add("null");
            obrigatorios.add(nomesETipos[i]);
        }
        return objeto;
    }
}
