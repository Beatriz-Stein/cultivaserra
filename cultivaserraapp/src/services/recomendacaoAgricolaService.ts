import { api } from "./api";
import type { RecomendacaoAgricolaRequest, RecomendacaoAgricolaResponse } from "../types/domain";

export const recomendacaoAgricolaService = {
  async gerarPorRegiao(payload: RecomendacaoAgricolaRequest) {
    const { data } = await api.post<RecomendacaoAgricolaResponse>("/recomendacoes-agricolas/regiao", payload);
    return data;
  },
};
