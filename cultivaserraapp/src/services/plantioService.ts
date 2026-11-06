import { api } from "./api";
import type { Plantio, PlantioOcorrencia, StatusPlantio, TipoOcorrenciaPlantio } from "../types/domain";

export type PlantioPayload = {
  culturaId: number;
  dataInicio: string;
  dataPrevisaoColheita?: string;
  areaPlantada?: number;
  /** Sacas/ha (café) ou t/ha (banana). */
  produtividadeEsperada?: number;
  observacoes?: string;
};

export const plantioService = {
  async listar() {
    const { data } = await api.get<Plantio[]>("/plantios");
    return data;
  },
  async listarPorTalhao(talhaoId: number) {
    const { data } = await api.get<Plantio[]>(`/talhoes/${talhaoId}/plantios`);
    return data;
  },
  async buscar(id: number) {
    const { data } = await api.get<Plantio>(`/plantios/${id}`);
    return data;
  },
  async criar(talhaoId: number, payload: PlantioPayload) {
    const { data } = await api.post<Plantio>(`/talhoes/${talhaoId}/plantios`, payload);
    return data;
  },
  async atualizar(id: number, payload: PlantioPayload) {
    const { data } = await api.put<Plantio>(`/plantios/${id}`, payload);
    return data;
  },
  async encerrar(id: number, payload: { status: StatusPlantio; dataFim: string; produtividade?: number; observacoes?: string }) {
    const { data } = await api.patch<Plantio>(`/plantios/${id}/encerrar`, payload);
    return data;
  },
  async remover(id: number) {
    await api.delete(`/plantios/${id}`);
  },
  async registrarOcorrencia(id: number, payload: { tipo: TipoOcorrenciaPlantio; dataOcorrencia: string; descricao: string }) {
    const { data } = await api.post<PlantioOcorrencia>(`/plantios/${id}/ocorrencias`, payload);
    return data;
  },
  async removerOcorrencia(id: number, ocorrenciaId: number) {
    await api.delete(`/plantios/${id}/ocorrencias/${ocorrenciaId}`);
  },
};
