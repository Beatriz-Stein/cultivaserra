import { createContext, useEffect, useState } from "react";
import type { ReactNode } from "react";
import type { Usuario } from "../types/auth";
import { authService } from "../services/authService";
import { usuarioService } from "../services/usuarioService";
import { limparSessao, obterToken, obterUsuario, salvarSessao } from "../utils/storage";

interface AuthContextValue {
  usuario: Usuario | null;
  autenticado: boolean;
  carregando: boolean;
  login: (email: string, senha: string) => Promise<void>;
  logout: () => void;
}

export const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [usuario, setUsuario] = useState<Usuario | null>(obterUsuario());
  const [carregando, setCarregando] = useState(true);

  useEffect(() => {
    async function bootstrap() {
      if (!obterToken()) {
        setCarregando(false);
        return;
      }
      try {
        const current = await usuarioService.me();
        setUsuario(current);
      } catch {
        limparSessao();
        setUsuario(null);
      } finally {
        setCarregando(false);
      }
    }
    void bootstrap();
  }, []);

  async function login(email: string, senha: string) {
    const response = await authService.login({ email, senha });
    salvarSessao(response);
    setUsuario(response.usuario);
  }

  function logout() {
    limparSessao();
    setUsuario(null);
  }

  return (
    <AuthContext.Provider
      value={{
        usuario,
        autenticado: Boolean(usuario),
        carregando,
        login,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}
