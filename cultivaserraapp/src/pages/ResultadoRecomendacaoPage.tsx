import { useState } from "react";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { recomendacaoService } from "../services/recomendacaoService";
import type { RecomendacaoResultado } from "../types/domain";

export function ResultadoRecomendacaoPage() {
  const navigate = useNavigate();
  const [talhaoId, setTalhaoId] = useState("");
  const [objetivo, setObjetivo] = useState("BALANCEADO");
  const [resultado, setResultado] = useState<RecomendacaoResultado | null>(null);

  async function handleGenerate() {
    const data = await recomendacaoService.gerar({
      talhaoId: Number(talhaoId),
      objetivoRecomendacao: objetivo,
    });
    setResultado(data);
  }

  return (
    <div>
      <PageHeader title="Gerar recomendação" subtitle="Informe o talhão e o objetivo desejado para montar cenários iniciais de rotação." />
      <div className="grid gap-4 md:grid-cols-[1fr_220px_auto]">
        <input className="rounded-2xl border p-3" placeholder="ID do talhão" value={talhaoId} onChange={(e) => setTalhaoId(e.target.value)} />
        <select className="rounded-2xl border p-3" value={objetivo} onChange={(e) => setObjetivo(e.target.value)}>
          <option value="SUSTENTABILIDADE">Sustentabilidade</option>
          <option value="RENTABILIDADE">Rentabilidade</option>
          <option value="BALANCEADO">Balanceado</option>
        </select>
        <button className="rounded-2xl bg-mata px-4 py-3 text-white" onClick={() => void handleGenerate()}>
          Gerar
        </button>
      </div>
      {resultado && (
        <div className="mt-6 grid gap-4">
          {resultado.cenarios.map((cenario) => (
            <div key={cenario.tipoCenario} className="rounded-3xl border border-mata/10 p-5">
              <h3 className="font-display text-2xl text-mata">{cenario.tipoCenario}</h3>
              <p className="mt-2 text-sm text-mata/70">Culturas sugeridas: {cenario.culturasSugeridas.join(", ")}</p>
              <p className="mt-2 text-sm text-mata/70">
                Sustentabilidade: {cenario.pontuacaoSustentabilidade} | Rentabilidade: {cenario.pontuacaoRentabilidade} |
                Risco: {cenario.pontuacaoRisco}
              </p>
              <div className="mt-3 text-sm text-mata/75">Justificativas: {cenario.justificativas.join(" | ")}</div>
              <div className="mt-2 text-sm text-red-700">Alertas: {cenario.alertas.join(" | ") || "Sem alertas críticos."}</div>
            </div>
          ))}
        </div>
      )}
      <button className="mt-6 text-sm font-semibold text-terra" onClick={() => navigate("/recomendacoes")}>
        Voltar para histórico
      </button>
    </div>
  );
}
