import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { analiseSoloService } from "../services/analiseSoloService";
import type { AnaliseSolo } from "../types/domain";

export function AnalisesSoloPage() {
  const { talhaoId } = useParams();
  const [items, setItems] = useState<AnaliseSolo[]>([]);

  useEffect(() => {
    if (!talhaoId) return;
    void analiseSoloService.listar(Number(talhaoId)).then(setItems).catch(() => setItems([]));
  }, [talhaoId]);

  return (
    <div>
      <PageHeader title="Análises de solo" subtitle="Acompanhe os indicadores químicos e físicos do talhão." />
      <div className="mb-4 flex justify-end">
        <Link className="rounded-full bg-folha px-5 py-3 text-sm font-semibold text-white" to={`/talhoes/${talhaoId}/analises-solo/nova`}>
          Nova análise
        </Link>
      </div>
      <div className="grid gap-4">
        {items.map((item) => (
          <div key={item.id} className="rounded-3xl border border-mata/10 p-5">
            <h3 className="font-display text-2xl text-mata">{item.dataAnalise}</h3>
            <p className="text-sm text-mata/70">pH: {item.ph ?? "-"} | Matéria orgânica: {item.materiaOrganica ?? "-"}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
