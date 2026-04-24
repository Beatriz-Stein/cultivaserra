import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { talhaoService } from "../services/talhaoService";
import type { Talhao } from "../types/domain";

export function TalhoesPage() {
  const { propriedadeId } = useParams();
  const [items, setItems] = useState<Talhao[]>([]);

  useEffect(() => {
    if (!propriedadeId) return;
    void talhaoService.listar(Number(propriedadeId)).then(setItems).catch(() => setItems([]));
  }, [propriedadeId]);

  return (
    <div>
      <PageHeader title="Talhões" subtitle="Organize a área produtiva em unidades de manejo e acompanhamento." />
      <div className="mb-4 flex justify-end">
        <Link className="rounded-full bg-folha px-5 py-3 text-sm font-semibold text-white" to={`/propriedades/${propriedadeId}/talhoes/novo`}>
          Novo talhão
        </Link>
      </div>
      <div className="grid gap-4">
        {items.map((item) => (
          <div key={item.id} className="rounded-3xl border border-mata/10 p-5">
            <div className="flex items-center justify-between">
              <div>
                <h3 className="font-display text-2xl text-mata">{item.nome}</h3>
                <p className="text-sm text-mata/70">
                  Solo: {item.tipoSoloNome ?? "não informado"} | Irrigação: {item.tipoIrrigacaoNome ?? "não informada"}
                </p>
              </div>
              <Link className="text-sm font-semibold text-terra" to={`/talhoes/${item.id}/analises-solo`}>
                Ver análises
              </Link>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
