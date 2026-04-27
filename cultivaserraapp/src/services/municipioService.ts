import { api } from "./api";
import type { Municipio } from "../types/domain";

export const municipioService = {
  async listar() {
    const { data } = await api.get<Municipio[]>("/municipios");
    return data;
  },
  async buscar(id: number) {
    const { data } = await api.get<Municipio>(`/municipios/${id}`);
    return data;
  },
  async buscarRegiaoAgricola(id: number) {
    const { data } = await api.get(`/municipios/${id}/regiao-agricola`);
    return data;
  },
};
