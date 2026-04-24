import { api } from "./api";
import type { Cultura } from "../types/domain";

export const culturaService = {
  async listar() {
    const { data } = await api.get<Cultura[]>("/culturas");
    return data;
  },
  async criar(payload: Record<string, unknown>) {
    const { data } = await api.post<Cultura>("/culturas", payload);
    return data;
  },
};
