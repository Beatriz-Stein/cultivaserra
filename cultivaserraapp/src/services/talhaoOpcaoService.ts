import { api } from "./api";

export interface OpcaoSelect {
  value: string;
  label: string;
}

export const talhaoOpcaoService = {
  async listarTiposSolo() {
    const { data } = await api.get<OpcaoSelect[]>("/tipos-solo");
    return data;
  },
  async listarTiposIrrigacao() {
    const { data } = await api.get<OpcaoSelect[]>("/tipos-irrigacao");
    return data;
  },
  async listarExposicoesSolares() {
    const { data } = await api.get<OpcaoSelect[]>("/exposicoes-solares");
    return data;
  },
  async listarRiscosErosao() {
    const { data } = await api.get<OpcaoSelect[]>("/riscos-erosao");
    return data;
  },
};
