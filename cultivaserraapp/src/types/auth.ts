export interface Usuario {
  id: number;
  nome: string;
  email: string;
  perfil: "ADMIN" | "AGRICULTOR" | "AGRONOMO";
  ativo: boolean;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface LoginResponse {
  token: string;
  usuario: Usuario;
}
