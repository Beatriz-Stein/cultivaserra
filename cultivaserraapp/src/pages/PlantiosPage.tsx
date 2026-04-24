import { PageHeader } from "../components/PageHeader";

export function PlantiosPage() {
  return (
    <div>
      <PageHeader title="Plantios" subtitle="Área reservada para evolução do histórico produtivo e econômico dos talhões." />
      <div className="rounded-3xl border border-dashed border-mata/20 p-8 text-sm text-mata/70">
        A estrutura inicial da página foi criada para receber os fluxos de cadastro e consulta de plantios nas próximas iterações.
      </div>
    </div>
  );
}
