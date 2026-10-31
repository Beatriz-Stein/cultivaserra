import { api } from "./api";
import type { SugestaoPlantio } from "../types/domain";

export const sugestaoPlantioService = {
  async sugerir(talhaoId: number) {
    const { data } = await api.get<SugestaoPlantio>(`/talhoes/${talhaoId}/sugestao-plantio`);
    return data;
  },
};
