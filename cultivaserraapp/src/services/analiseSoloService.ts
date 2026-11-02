import { api } from "./api";
import type { AnaliseSolo, AnaliseSoloImportacaoResponse, FertilidadeSoloResponse } from "../types/domain";
import { prepararLaudo } from "../utils/laudo";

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
  async remover(id: number) {
    await api.delete(`/analises-solo/${id}`);
  },
  /** Envia o laudo (PDF ou foto) para a leitura automática; fotos são reduzidas antes do envio. */
  async importar(propriedadeId: number, talhaoId: number, arquivo: File) {
    const formData = new FormData();
    formData.append("arquivo", await prepararLaudo(arquivo));

    const { data } = await api.post<AnaliseSoloImportacaoResponse>(
      `/propriedades/${propriedadeId}/talhoes/${talhaoId}/analises/importar`,
      formData,
      {
        headers: {
          "Content-Type": "multipart/form-data",
        },
      },
    );
    return data;
  },
  async buscarFertilidadeSolo(analiseSoloId: number) {
    const { data } = await api.get<FertilidadeSoloResponse>(`/analises-solo/${analiseSoloId}/fertilidade`);
    return data;
  },
};
