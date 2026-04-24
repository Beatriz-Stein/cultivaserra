import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { propriedadeService } from "../services/propriedadeService";
import type { Propriedade } from "../types/domain";

export function PropriedadesPage() {
  const [items, setItems] = useState<Propriedade[]>([]);

  useEffect(() => {
    void propriedadeService.listar().then(setItems).catch(() => setItems([]));
  }, []);

  return (
    <div>
      <PageHeader title="Propriedades" subtitle="Gerencie as propriedades rurais acompanhadas no sistema." />
      <div className="mb-4 flex justify-end">
        <Link className="rounded-full bg-folha px-5 py-3 text-sm font-semibold text-white" to="/propriedades/nova">
          Nova propriedade
        </Link>
      </div>
      <div className="grid gap-4">
        {items.map((item) => (
          <div key={item.id} className="rounded-3xl border border-mata/10 p-5">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="font-display text-2xl text-mata">{item.nome}</h3>
                <p className="text-sm text-mata/70">{item.municipioNome}</p>
              </div>
              <Link className="text-sm font-semibold text-terra" to={`/propriedades/${item.id}/talhoes`}>
                Ver talhões
              </Link>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
