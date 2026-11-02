import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";

// O navegador chama sempre /api no mesmo endereço do app e o Vite repassa para a API.
// Assim o sistema abre no celular pela rede (http://IP-DO-COMPUTADOR:5173) sem depender de "localhost".
const destinoApi = process.env.API_PROXY_TARGET ?? "http://localhost:8080";

export default defineConfig({
  plugins: [react()],
  server: {
    host: "0.0.0.0",
    port: 5173,
    proxy: {
      "/api": {
        target: destinoApi,
        changeOrigin: true,
        configure: (proxy) => {
          // Pelo proxy a chamada é do mesmo endereço; sem o Origin do celular, o CORS da API não bloqueia.
          proxy.on("proxyReq", (requisicao) => requisicao.removeHeader("origin"));
        },
      },
    },
  },
});
