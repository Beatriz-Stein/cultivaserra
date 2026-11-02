package br.com.cultivaserra.ia_prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public final class AnaliseSoloPrompt {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private AnaliseSoloPrompt() {
    }

    /**
     * Instruções para ler o laudo. As unidades são fixas porque o sistema calcula soma de bases,
     * CTC e V% a partir desses números: um valor na unidade errada muda a recomendação de calcário.
     */
    public static String gerarPrompt(String nomeTalhao) {
        String talhao = nomeTalhao == null ? "" : nomeTalhao.replaceAll("[\"\\r\\n]", " ").trim();
        if (talhao.length() > 80) talhao = talhao.substring(0, 80);

        return """
        Você extrai dados de laudos de análise de solo de laboratórios brasileiros (principalmente o padrão Incaper, do Espírito Santo).
        Leia o PDF enviado e preencha o JSON pedido. Não invente valores: o que não estiver no laudo fica null.

        NÚMEROS
        - Use ponto como separador decimal (5,6 vira 5.6). Não arredonde.
        - Se um valor aparecer como "<0,1" ou "ND" (não detectado), use 0.

        UNIDADES OBRIGATÓRIAS (converta quando o laudo usar outra)
        - ph: pH em água. Se houver pH em água e em CaCl2, use o pH em água.
        - fosforo: fósforo disponível (Mehlich-1) em mg/dm³. Não confunda com o fósforo remanescente.
        - p_rem: fósforo remanescente (P-rem) em mg/L.
        - potassio: mg/dm³. Se estiver em cmolc/dm³, multiplique por 391. Se estiver em mmolc/dm³, multiplique por 39.1.
        - sodio: mg/dm³. Se estiver em cmolc/dm³, multiplique por 230. Se estiver em mmolc/dm³, multiplique por 23.
        - calcio, magnesio, aluminio, hidrogenio_aluminio: cmolc/dm³ (igual a meq/100 cm³). Se estiver em mmolc/dm³, divida por 10.
        - materia_organica: dag/kg (igual a %%). Se estiver em g/kg, divida por 10. Se o laudo trouxer só carbono orgânico, multiplique por 1.724.
        - enxofre: mg/dm³.
        - soma_bases, ctc_efetiva, ctc_potencial: cmolc/dm³ (mesma conversão do cálcio). CTC potencial também aparece como "CTC a pH 7" ou "T".
        - saturacao_bases (V) e saturacao_aluminio (m): em %%.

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

        ObjectNode tabelas = MAPPER.createObjectNode();
        tabelas.put("type", "object");
        tabelas.put("additionalProperties", false);
        ObjectNode propriedadesTabelas = tabelas.putObject("properties");
        propriedadesTabelas.set("identificacao", identificacao);
        propriedadesTabelas.set("analise_quimica", quimica);
        propriedadesTabelas.set("indices", indices);
        tabelas.putArray("required").add("identificacao").add("analise_quimica").add("indices");

        ObjectNode raiz = objeto(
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
