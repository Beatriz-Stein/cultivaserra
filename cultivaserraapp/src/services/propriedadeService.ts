import { api } from "./api";
import type { Propriedade } from "../types/domain";

export const propriedadeService = {
  async listar() {
    const { data } = await api.get<Propriedade[]>("/propriedades");
    return data;
  },
  async buscar(id: number) {
    const { data } = await api.get<Propriedade>(`/propriedades/${id}`);
    return data;
  },
  async criar(payload: Record<string, unknown>) {
    const { data } = await api.post<Propriedade>("/propriedades", payload);
    return data;
  },
  async atualizar(id: number, payload: Record<string, unknown>) {
    const { data } = await api.put<Propriedade>(`/propriedades/${id}`, payload);
    return data;
  },
  async remover(id: number) {
    await api.delete(`/propriedades/${id}`);
  },
};
