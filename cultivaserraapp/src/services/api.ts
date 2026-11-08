import axios from "axios";
import { limparSessao, obterToken } from "../utils/storage";

export const api = axios.create({
  // "/api" passa pelo proxy do Vite (vite.config.ts), o que faz o sistema funcionar também no celular.
  baseURL: import.meta.env.VITE_API_URL ?? "/api",
});

/**
 * Aviso de lentidão: no plano gratuito do Render a API "dorme" após 15 minutos sem uso e o primeiro pedido pode levar
 * até 2 minutos. Quando um pedido passa de 5 s, a tela avisa que o sistema está ligando, para a pessoa não achar que
 * travou. Envio de arquivo (laudo) fica de fora: já tem a própria mensagem de espera.
 */
const ESPERA_ANTES_DO_AVISO_MS = 5000;
const pedidos = new WeakMap<object, { timer: number; lento: boolean }>();
const ouvintesDeLentidao = new Set<(lento: boolean) => void>();
let pedidosLentos = 0;

export function aoMudarLentidao(ouvinte: (lento: boolean) => void) {
  ouvintesDeLentidao.add(ouvinte);
  return () => {
    ouvintesDeLentidao.delete(ouvinte);
  };
}

function avisarLentidao() {
  ouvintesDeLentidao.forEach((ouvinte) => ouvinte(pedidosLentos > 0));
}

function terminarPedido(config: object | undefined) {
  const pedido = config ? pedidos.get(config) : undefined;
  if (!pedido || !config) return;
  window.clearTimeout(pedido.timer);
  pedidos.delete(config);
  if (pedido.lento) {
    pedidosLentos -= 1;
    avisarLentidao();
  }
}

api.interceptors.request.use((config) => {
  const token = obterToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  if (!(config.data instanceof FormData)) {
    const pedido = { lento: false, timer: 0 };
    pedido.timer = window.setTimeout(() => {
      pedido.lento = true;
      pedidosLentos += 1;
      avisarLentidao();
    }, ESPERA_ANTES_DO_AVISO_MS);
    pedidos.set(config, pedido);
  }
  return config;
});

api.interceptors.response.use(
  (response) => {
    terminarPedido(response.config);
    return response;
  },
  (error) => {
    terminarPedido(error.config);
    // 401 no login/cadastro é senha errada, não sessão expirada: a própria tela mostra a mensagem
    const rotaDeAutenticacao = String(error.config?.url ?? "").startsWith("/auth/");
    if (error.response?.status === 401 && !rotaDeAutenticacao) {
      limparSessao();
      window.location.href = "/login?sessao=expirada";
    }
    return Promise.reject(error);
  },
);
