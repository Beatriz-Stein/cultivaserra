import { api } from "./api";
import type { Talhao } from "../types/domain";

export const talhaoService = {
  async listar(propriedadeId: number) {
    const { data } = await api.get<Talhao[]>(`/propriedades/${propriedadeId}/talhoes`);
    return data;
  },
  async buscar(id: number) {
    const { data } = await api.get<Talhao>(`/talhoes/${id}`);
    return data;
  },
  async criar(propriedadeId: number, payload: Record<string, unknown>) {
    const { data } = await api.post<Talhao>(`/propriedades/${propriedadeId}/talhoes`, payload);
    return data;
  },
  async atualizar(id: number, payload: Record<string, unknown>) {
    const { data } = await api.put<Talhao>(`/talhoes/${id}`, payload);
    return data;
  },
  async remover(id: number) {
    await api.delete(`/talhoes/${id}`);
  },
};
