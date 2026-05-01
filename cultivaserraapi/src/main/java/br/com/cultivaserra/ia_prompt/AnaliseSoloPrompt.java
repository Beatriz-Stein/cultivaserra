package br.com.cultivaserra.ia_prompt;

public final class AnaliseSoloPrompt {

    private AnaliseSoloPrompt() {
    }

    public static String gerarPrompt() {
        return """
        Você é um especialista em extração de dados de documentos agrícolas, com foco em análises de solo do padrão Incaper.

        Sua tarefa é ler o arquivo PDF de análise de solo enviado e extrair os dados estruturados em formato JSON.

        REGRAS IMPORTANTES:
        1. Retorne APENAS um JSON válido, sem explicações, sem comentários e sem markdown.
        2. Caso algum campo não exista, retornar null.
        3. Converter números para formato numérico usando ponto como separador decimal.
        4. Datas devem estar no formato ISO: YYYY-MM-DD.
        5. Não inventar dados.
        6. Extrair somente informações presentes no documento.
        7. O JSON deve seguir exatamente a estrutura abaixo.

        ESTRUTURA DO JSON:
        {
          "registro": null,
          "cliente": null,
          "propriedade": null,
          "municipio": null,
          "data": null,
          "valor": null,
          "tabelas": {
            "identificacao": {
              "referencia_laboratorio": null,
              "referencia_cliente": null
            },
            "analise_quimica": {
              "ph": null,
              "fosforo": null,
              "potassio": null,
              "sodio": null,
              "calcio": null,
              "magnesio": null,
              "aluminio": null,
              "hidrogenio_aluminio": null,
              "materia_organica": null
            },
            "indices": {
              "soma_bases": null,
              "ctc_efetiva": null,
              "ctc_potencial": null,
              "saturacao_bases": null,
              "saturacao_aluminio": null
            }
          }
        }
        """;
    }
}
