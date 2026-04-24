import { api } from "./api";
import type { RecomendacaoResultado } from "../types/domain";

export const recomendacaoService = {
  async listar() {
    const { data } = await api.get<RecomendacaoResultado[]>("/recomendacoes");
    return data;
  },
  async gerar(payload: { talhaoId: number; objetivoRecomendacao: string }) {
    const { data } = await api.post<RecomendacaoResultado>("/recomendacoes/gerar", payload);
    return data;
  },
};
