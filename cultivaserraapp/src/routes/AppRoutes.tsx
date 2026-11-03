import { BrowserRouter, Route, Routes } from "react-router-dom";
import { DashboardLayout } from "../layouts/DashboardLayout";
import { ProtectedRoute } from "./ProtectedRoute";
import { LoginPage } from "../pages/LoginPage";
import { RegisterPage } from "../pages/RegisterPage";
import { EsqueciSenhaPage } from "../pages/EsqueciSenhaPage";
import { RedefinirSenhaPage } from "../pages/RedefinirSenhaPage";
import { LandingPage } from "../pages/LandingPage";
import { DashboardPage } from "../pages/DashboardPage";
import { PropriedadesPage } from "../pages/PropriedadesPage";
import { PropriedadeFormPage } from "../pages/PropriedadeFormPage";
import { TalhoesPage } from "../pages/TalhoesPage";
import { TalhaoFormPage } from "../pages/TalhaoFormPage";
import { AnalisesSoloPage } from "../pages/AnalisesSoloPage";
import { AnaliseSoloFormPage } from "../pages/AnaliseSoloFormPage";
import { FertilidadeSoloPage } from "../pages/FertilidadeSoloPage";
import { CulturasPage } from "../pages/CulturasPage";
import { PlantiosPage } from "../pages/PlantiosPage";
import { PlantioFormPage } from "../pages/PlantioFormPage";
import { PlantioDetalhePage } from "../pages/PlantioDetalhePage";
import { RecomendacoesPage } from "../pages/RecomendacoesPage";
import { AjudaPage } from "../pages/AjudaPage";

export function AppRoutes() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/" element={<LandingPage />} />
        <Route path="/landing" element={<LandingPage />} />
        <Route path="/sobre" element={<LandingPage />} />
        <Route path="/login" element={<LoginPage />} />
        <Route path="/registrar" element={<RegisterPage />} />
        <Route path="/esqueci-senha" element={<EsqueciSenhaPage />} />
        <Route path="/redefinir-senha" element={<RedefinirSenhaPage />} />
        <Route element={<ProtectedRoute />}>
          <Route element={<DashboardLayout />}>
            <Route path="/dashboard" element={<DashboardPage />} />
            <Route path="/propriedades" element={<PropriedadesPage />} />
            <Route path="/propriedades/nova" element={<PropriedadeFormPage />} />
            <Route path="/propriedades/:propriedadeId/editar" element={<PropriedadeFormPage />} />
            <Route path="/propriedades/:propriedadeId/talhoes" element={<TalhoesPage />} />
            <Route path="/propriedades/:propriedadeId/talhoes/novo" element={<TalhaoFormPage />} />
            <Route path="/talhoes/:talhaoId/editar" element={<TalhaoFormPage />} />
            <Route path="/talhoes/:talhaoId/analises-solo" element={<AnalisesSoloPage />} />
            <Route path="/talhoes/:talhaoId/fertilidade" element={<FertilidadeSoloPage />} />
            <Route path="/talhoes/:talhaoId/analises-solo/nova" element={<AnaliseSoloFormPage />} />
            <Route path="/analises-solo/:analiseSoloId/editar" element={<AnaliseSoloFormPage />} />
            <Route path="/analises-solo/:analiseSoloId/fertilidade" element={<FertilidadeSoloPage />} />
            <Route path="/culturas" element={<CulturasPage />} />
            <Route path="/ajuda" element={<AjudaPage />} />
            <Route path="/plantios" element={<PlantiosPage />} />
            <Route path="/plantios/novo" element={<PlantioFormPage />} />
            <Route path="/plantios/:plantioId" element={<PlantioDetalhePage />} />
            <Route path="/plantios/:plantioId/editar" element={<PlantioFormPage />} />
            <Route path="/recomendacoes" element={<RecomendacoesPage />} />
            <Route path="/recomendacoes/nova" element={<RecomendacoesPage />} />
          </Route>
        </Route>
      </Routes>
    </BrowserRouter>
  );
}
