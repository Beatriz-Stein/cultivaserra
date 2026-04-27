import { api } from "./api";
import type { AnaliseSolo, FertilidadeSoloResponse } from "../types/domain";

export const analiseSoloService = {
  async listar(talhaoId: number) {
    const { data } = await api.get<AnaliseSolo[]>(`/talhoes/${talhaoId}/analises-solo`);
    return data;
  },
  async criar(talhaoId: number, payload: Record<string, unknown>) {
    const { data } = await api.post<AnaliseSolo>(`/talhoes/${talhaoId}/analises-solo`, payload);
    return data;
  },
  async buscar(id: number) {
    const { data } = await api.get<AnaliseSolo>(`/analises-solo/${id}`);
    return data;
  },
  async atualizar(id: number, payload: Record<string, unknown>) {
    const { data } = await api.put<AnaliseSolo>(`/analises-solo/${id}`, payload);
    return data;
  },
  async buscarFertilidadeSolo(analiseSoloId: number) {
    const { data } = await api.get<FertilidadeSoloResponse>(`/analises-solo/${analiseSoloId}/fertilidade`);
    return data;
  },
};
