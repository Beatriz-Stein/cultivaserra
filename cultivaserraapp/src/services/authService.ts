import { api } from "./api";
import type { LoginResponse, Usuario } from "../types/auth";

export const authService = {
  async login(payload: { email: string; senha: string }) {
    const { data } = await api.post<LoginResponse>("/auth/login", payload);
    return data;
  },
  async registrar(payload: { nome: string; email: string; senha: string; perfil: string }) {
    const { data } = await api.post<Usuario>("/auth/registrar", payload);
    return data;
  },
  async esqueciSenha(email: string) {
    const { data } = await api.post<{ mensagem: string }>("/auth/esqueci-senha", { email });
    return data;
  },
  async redefinirSenha(token: string, novaSenha: string) {
    const { data } = await api.post<{ mensagem: string }>("/auth/redefinir-senha", { token, novaSenha });
    return data;
  },
};
