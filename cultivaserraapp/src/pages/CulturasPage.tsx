import { useEffect, useState } from "react";
import { PageHeader } from "../components/PageHeader";
import { culturaService } from "../services/culturaService";
import type { Cultura } from "../types/domain";

export function CulturasPage() {
  const [items, setItems] = useState<Cultura[]>([]);

  useEffect(() => {
    void culturaService.listar().then(setItems).catch(() => setItems([]));
  }, []);

  return (
    <div>
      <PageHeader title="Culturas" subtitle="Catálogo inicial das culturas e coberturas utilizadas nas recomendações." />
      <div className="grid gap-4 md:grid-cols-2">
        {items.map((item) => (
          <div key={item.id} className="rounded-3xl border border-mata/10 p-5">
            <h3 className="font-display text-2xl text-mata">{item.nome}</h3>
            <p className="mt-2 text-sm text-mata/70">{item.descricao}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
