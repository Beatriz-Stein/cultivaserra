import { api } from "./api";
import type { AnaliseSolo } from "../types/domain";

export const analiseSoloService = {
  async listar(talhaoId: number) {
    const { data } = await api.get<AnaliseSolo[]>(`/talhoes/${talhaoId}/analises-solo`);
    return data;
  },
  async criar(talhaoId: number, payload: Record<string, unknown>) {
    const { data } = await api.post<AnaliseSolo>(`/talhoes/${talhaoId}/analises-solo`, payload);
    return data;
  },
};
