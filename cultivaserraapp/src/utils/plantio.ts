import { isAxiosError } from "axios";
import type { Plantio, StatusPlantio, TipoOcorrenciaPlantio } from "../types/domain";

export function hojeIso() {
  const agora = new Date();
  agora.setMinutes(agora.getMinutes() - agora.getTimezoneOffset());
  return agora.toISOString().slice(0, 10);
}

export function somarDias(dataIso: string, dias: number) {
  const [ano, mes, dia] = dataIso.split("-").map(Number);
  const data = new Date(Date.UTC(ano, mes - 1, dia + dias));
  return data.toISOString().slice(0, 10);
}

export function formatarData(data?: string | null) {
  if (!data) return "—";
  const [ano, mes, dia] = data.slice(0, 10).split("-");
  return `${dia}/${mes}/${ano}`;
}

export function mensagemDeErro(erro: unknown, padrao: string) {
  if (isAxiosError(erro) && typeof erro.response?.data?.mensagem === "string" && erro.response.data.mensagem) {
    // A importação do laudo manda o motivo em "detalhe" (ex.: chave da OpenAI inválida); sem ele, a pessoa só via
    // "Não foi possível importar" e não sabia o que fazer.
    const detalhe = erro.response.data.detalhe;
    return typeof detalhe === "string" && detalhe
      ? `${erro.response.data.mensagem} ${detalhe}`
      : (erro.response.data.mensagem as string);
  }
  return padrao;
}

export const estiloStatusPlantio: Record<StatusPlantio, string> = {
  PLANEJADO: "bg-sky-100 text-sky-800",
  EM_ANDAMENTO: "bg-[#e3eed6] text-mata",
  COLHIDO: "bg-[#efe4da] text-terra",
  PERDIDO: "bg-red-100 text-red-700",
};

export const tiposOcorrencia: Array<{ valor: TipoOcorrenciaPlantio; rotulo: string; cor: string }> = [
  { valor: "ADUBACAO", rotulo: "Adubação", cor: "bg-folha" },
  { valor: "IRRIGACAO", rotulo: "Irrigação", cor: "bg-sky-500" },
  { valor: "PRAGA_DOENCA", rotulo: "Praga ou doença", cor: "bg-red-500" },
  { valor: "TRATO_CULTURAL", rotulo: "Trato cultural", cor: "bg-terra" },
  { valor: "CLIMA", rotulo: "Clima", cor: "bg-amber-400" },
  { valor: "OBSERVACAO", rotulo: "Observação", cor: "bg-mata/50" },
];

export function corDaOcorrencia(tipo: TipoOcorrenciaPlantio) {
  return tiposOcorrencia.find((item) => item.valor === tipo)?.cor ?? "bg-mata/50";
}

/** Frase curta sobre o momento do plantio, em linguagem do produtor. */
export function situacaoDoPlantio(plantio: Plantio) {
  if (plantio.status === "COLHIDO") return `Colhido em ${formatarData(plantio.dataFim)}`;
  if (plantio.status === "PERDIDO") return `Encerrado com perda em ${formatarData(plantio.dataFim)}`;
  if (plantio.status === "PLANEJADO") {
    const dias = -plantio.diasDesdePlantio;
    return dias === 1 ? "Plantio previsto para amanhã" : `Plantio previsto em ${dias} dias`;
  }
  if (plantio.colheitaAtrasada && plantio.diasParaColheita !== undefined && plantio.diasParaColheita !== null) {
    const atraso = -plantio.diasParaColheita;
    return `Colheita prevista há ${atraso} ${atraso === 1 ? "dia" : "dias"}`;
  }
  if (plantio.diasParaColheita === 0) return "Colheita prevista para hoje";
  if (plantio.diasParaColheita !== undefined && plantio.diasParaColheita !== null) {
    return `Faltam ${plantio.diasParaColheita} ${plantio.diasParaColheita === 1 ? "dia" : "dias"} para a colheita`;
  }
  return `${plantio.diasDesdePlantio} dias desde o plantio`;
}

/**
 * Mostra um número salvo no formato brasileiro (vírgula) ao preencher um formulário para edição.
 * O schema do formulário aceita vírgula e converte de volta para número ao salvar.
 */
export function comVirgula(valor?: number | null) {
  return (valor == null ? undefined : String(valor).replace(".", ",")) as unknown as number | undefined;
}
