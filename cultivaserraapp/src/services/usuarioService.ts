import { api } from "./api";
import type { Usuario } from "../types/auth";

export const usuarioService = {
  async me() {
    const { data } = await api.get<Usuario>("/usuarios/me");
    return data;
  },
  /** Ids das culturas que o produtor planta ou consegue plantar. */
  async culturasQuePlanto() {
    const { data } = await api.get<number[]>("/usuarios/me/culturas");
    return data;
  },
  async salvarCulturasQuePlanto(culturaIds: number[]) {
    const { data } = await api.put<number[]>("/usuarios/me/culturas", { culturaIds });
    return data;
  },
};
