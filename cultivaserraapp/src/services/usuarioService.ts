import { api } from "./api";
import type { Usuario } from "../types/auth";

export const usuarioService = {
  async me() {
    const { data } = await api.get<Usuario>("/usuarios/me");
    return data;
  },
};
