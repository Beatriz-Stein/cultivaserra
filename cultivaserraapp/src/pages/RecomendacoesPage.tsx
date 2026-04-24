import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { recomendacaoService } from "../services/recomendacaoService";
import type { RecomendacaoResultado } from "../types/domain";

export function RecomendacoesPage() {
  const [items, setItems] = useState<RecomendacaoResultado[]>([]);

  useEffect(() => {
    void recomendacaoService.listar().then(setItems).catch(() => setItems([]));
  }, []);

  return (
    <div>
      <PageHeader title="Recomendações" subtitle="Veja os cenários já gerados e inicie novas análises de rotação." />
      <div className="mb-4 flex justify-end">
        <Link className="rounded-full bg-folha px-5 py-3 text-sm font-semibold text-white" to="/recomendacoes/nova">
          Gerar recomendação
        </Link>
      </div>
      <div className="grid gap-4">
        {items.map((item, index) => (
          <div key={`${item.talhaoId}-${index}`} className="rounded-3xl border border-mata/10 p-5">
            <h3 className="font-display text-2xl text-mata">{item.talhaoNome}</h3>
            <p className="text-sm text-mata/70">Gerada em {new Date(item.dataGeracao).toLocaleString("pt-BR")}</p>
          </div>
        ))}
      </div>
    </div>
  );
}
