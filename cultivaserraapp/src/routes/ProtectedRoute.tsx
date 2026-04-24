import { Navigate, Outlet } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";

export function ProtectedRoute() {
  const { autenticado, carregando } = useAuth();

  if (carregando) {
    return <div className="flex min-h-screen items-center justify-center bg-neblina text-mata">Carregando...</div>;
  }

  return autenticado ? <Outlet /> : <Navigate to="/login" replace />;
}
