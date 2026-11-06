import axios from "axios";
import { limparSessao, obterToken } from "../utils/storage";

export const api = axios.create({
  // "/api" passa pelo proxy do Vite (vite.config.ts), o que faz o sistema funcionar também no celular.
  baseURL: import.meta.env.VITE_API_URL ?? "/api",
});

api.interceptors.request.use((config) => {
  const token = obterToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    // 401 no login/cadastro é senha errada, não sessão expirada: a própria tela mostra a mensagem
    const rotaDeAutenticacao = String(error.config?.url ?? "").startsWith("/auth/");
    if (error.response?.status === 401 && !rotaDeAutenticacao) {
      limparSessao();
      window.location.href = "/login?sessao=expirada";
    }
    return Promise.reject(error);
  },
);
