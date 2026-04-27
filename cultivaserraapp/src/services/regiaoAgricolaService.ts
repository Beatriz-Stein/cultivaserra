import { api } from "./api";
import type { Municipio, RegiaoAgricola } from "../types/domain";

export const regiaoAgricolaService = {
  async listar() {
    const { data } = await api.get<RegiaoAgricola[]>("/regioes-agricolas");
    return data;
  },
  async buscar(id: number) {
    const { data } = await api.get<RegiaoAgricola>(`/regioes-agricolas/${id}`);
    return data;
  },
  async listarMunicipios(id: number) {
    const { data } = await api.get<Municipio[]>(`/regioes-agricolas/${id}/municipios`);
    return data;
  },
};
