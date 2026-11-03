package br.com.cultivaserra.ia_prompt;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

public final class AnaliseSoloPrompt {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    private AnaliseSoloPrompt() {
    }

    /**
     * Instruções para transcrever o laudo. A IA só copia (nome da linha, unidade e número); quem decide a que campo
     * cada linha pertence e quem converte unidades é o sistema (MapeadorMedidasLaudo). Antes, a IA preenchia campos
     * fixos (fósforo, potássio...) e escorregava para a linha vizinha de forma diferente a cada leitura.
     */
    public static String gerarPrompt(String nomeTalhao) {
        String talhao = nomeTalhao == null ? "" : nomeTalhao.replaceAll("[\"\\r\\n]", " ").trim();
        if (talhao.length() > 80) talhao = talhao.substring(0, 80);

        return """
        Você transcreve laudos de análise de solo (PDF ou foto do papel) de laboratórios brasileiros.
        Você NÃO interpreta e NÃO converte nada: só copia o que está escrito, linha por linha.
        Se um número não estiver legível (borrado, cortado, escuro), não chute: não inclua essa medida.

        COMO TRANSCREVER A TABELA
        - Em "medidas", devolva UMA entrada para cada determinação que tenha número, na mesma ordem do laudo, de cima para baixo.
        - rotulo: o nome da determinação copiado por inteiro, como está escrito, com a sigla e o extrator.
          Exemplos: "P - Fósforo - Extrator Mehlich-1", "K - Potássio - Extrator Mehlich-1", "Ca - Cálcio - Extrator KCL - mol/L",
          "H + Al - SMP", "MO - Matéria Orgânica (Colorimetria)", "%Ca CTC % de Ca C.T.C.".
        - unidade: a unidade da coluna de unidades do laudo (ex.: "mg/dm³", "cmolc/dm³", "mmolc/dm³", "dag/Kg", "g/kg", "%").
          Não confunda com a concentração do extrator que aparece dentro do nome (como "mol/L"). Sem unidade: null.
        - valor: o número DA MESMA LINHA do rótulo, sem converter, com ponto decimal (5,58 vira 5.58).

        COMO NÃO ERRAR DE LINHA
        - Laudo com as determinações em LINHAS e as amostras em COLUNAS: siga a linha do rótulo, da esquerda para a direita,
          até a coluna da amostra. Nunca use o número da linha de cima ou de baixo.
        - Laudo com as determinações em COLUNAS e as amostras em LINHAS: o rótulo é o cabeçalho da coluna e o número é o da linha da amostra.
        - Tome cuidado com linhas parecidas, que são determinações diferentes: P e P-rem; H e H + Al; pH em água e pH em CaCl2;
          K, Ca e Mg; "% da CTC" de cada nutriente; Ca/Mg, Ca/K e Mg/K.
        - Inclua TODAS as determinações numéricas da amostra: pH (em água e em CaCl2), P, K, Na, Ca, Mg, Al, H, H + Al,
          SB, t, T, V, m, as porcentagens da CTC, as relações Ca/Mg, Ca/K e Mg/K, matéria orgânica, P-rem, S, micronutrientes
          e areia, silte e argila. Os índices que o laboratório calculou (SB, CTC, V, m, relações, % da CTC) são importantes:
          o sistema os usa para conferir a sua leitura.
        - Valores como "<0,1" ou "ND" (não detectado) valem 0.

        VÁRIAS AMOSTRAS
        - Transcreva APENAS UMA amostra: aquela cuja identificação mais se parece com o talhão "{TALHAO}"; se nenhuma parecer, a primeira.
        - amostra_usada: a identificação dessa amostra, como está no laudo (ex.: "Amostra 01 - Gengibre Plantio").
        - amostras_no_laudo: a identificação de todas as amostras do laudo, na ordem. Com uma só, uma lista com um item.

        OUTROS CAMPOS
        - data: a data de coleta da amostra; se não houver, a data de entrada no laboratório; se não houver, a de emissão. Formato AAAA-MM-DD.
        - profundidade: a profundidade da coleta em cm, como "0-20", se o laudo informar.
        - textura: a classe textural escrita no laudo (Arenosa, Média, Argilosa ou Muito argilosa), se houver. Não calcule.
        - registro, cliente, propriedade, municipio e valor (preço da análise, em reais): como estão no laudo; null se não houver.
        """.replace("{TALHAO}", talhao);
    }

    /** JSON Schema estrito da resposta: a OpenAI só devolve exatamente estes campos. */
    public static ObjectNode esquemaResposta() {
        ObjectNode medida = objeto(
                "rotulo", "string",
                "unidade", "string",
                "valor", "number");

        ObjectNode raiz = objeto(
                "registro", "string",
                "cliente", "string",
                "propriedade", "string",
                "municipio", "string",
                "data", "string",
                "valor", "number",
                "amostra_usada", "string",
                "profundidade", "string",
                "textura", "string");

        ObjectNode propriedades = (ObjectNode) raiz.get("properties");
        ArrayNode obrigatorios = (ArrayNode) raiz.get("required");
        propriedades.putObject("amostras_no_laudo").put("type", "array").putObject("items").put("type", "string");
        obrigatorios.add("amostras_no_laudo");
        propriedades.putObject("medidas").put("type", "array").set("items", medida);
        obrigatorios.add("medidas");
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
