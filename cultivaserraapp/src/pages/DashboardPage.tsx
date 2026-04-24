import { useEffect, useState } from "react";
import { PageHeader } from "../components/PageHeader";
import { StatCard } from "../components/StatCard";
import { propriedadeService } from "../services/propriedadeService";
import { recomendacaoService } from "../services/recomendacaoService";
import type { Propriedade, RecomendacaoResultado } from "../types/domain";

export function DashboardPage() {
  const [propriedades, setPropriedades] = useState<Propriedade[]>([]);
  const [recomendacoes, setRecomendacoes] = useState<RecomendacaoResultado[]>([]);

  useEffect(() => {
    void propriedadeService.listar().then(setPropriedades).catch(() => setPropriedades([]));
    void recomendacaoService.listar().then(setRecomendacoes).catch(() => setRecomendacoes([]));
  }, []);

  return (
    <div>
      <PageHeader
        title="Dashboard"
        subtitle="Uma visão rápida do que já foi cadastrado e dos sinais mais recentes para apoiar as decisões no campo."
      />
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-5">
        <StatCard titulo="Propriedades" valor={String(propriedades.length)} descricao="Áreas cadastradas na plataforma." />
        <StatCard titulo="Talhões" valor="-" descricao="Quantidade será consolidada conforme novos cadastros." />
        <StatCard titulo="Última análise" valor="-" descricao="Registre análises de solo para enriquecer as recomendações." />
        <StatCard titulo="Recomendação" valor={String(recomendacoes.length)} descricao="Cenários recentes já gerados." />
        <StatCard titulo="Alertas" valor="Solo" descricao="Priorize análises atualizadas e cobertura em áreas íngremes." />
      </div>
    </div>
  );
}
