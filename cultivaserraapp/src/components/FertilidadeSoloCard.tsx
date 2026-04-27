import type { FertilidadeSoloResponse } from "../types/domain";

type Props = {
  fertilidade: FertilidadeSoloResponse;
};

const nf = new Intl.NumberFormat("pt-BR", {
  minimumFractionDigits: 2,
  maximumFractionDigits: 2,
});

export function FertilidadeSoloCard({ fertilidade }: Props) {
  const status = obterStatus(fertilidade.classificacaoIndiceFertilidade);
  const indicadores = [
    ["Soma de Bases", fertilidade.somaBases],
    ["CTC Total", fertilidade.ctcTotal],
    ["CTC Efetiva", fertilidade.ctcEfetiva],
    ["Saturação por Bases", fertilidade.saturacaoBases, "%"],
    ["Saturação por Alumínio", fertilidade.saturacaoAluminio, "%"],
  ];
  const classificacoes = [
    ["pH", fertilidade.classificacaoPh],
    ["Matéria Orgânica", fertilidade.classificacaoMateriaOrganica],
    ["Fósforo", fertilidade.classificacaoFosforo],
    ["Potássio", fertilidade.classificacaoPotassio],
    ["Cálcio", fertilidade.classificacaoCalcio],
    ["Magnésio", fertilidade.classificacaoMagnesio],
    ["Alumínio", fertilidade.classificacaoAluminio],
    ["V%", fertilidade.classificacaoSaturacaoBases],
    ["m%", fertilidade.classificacaoSaturacaoAluminio],
  ];
  const recomendacoes = [
    ["Calagem", fertilidade.recomendacaoCalagem],
    ["Gessagem", fertilidade.recomendacaoGessagem],
    ["Fósforo", fertilidade.recomendacaoFosforo],
    ["Potássio", fertilidade.recomendacaoPotassio],
    ["Matéria Orgânica", fertilidade.recomendacaoMateriaOrganica],
  ];

  return (
    <section className="mt-5 rounded-3xl border border-mata/10 bg-white p-5 shadow-card">
      <div className="flex flex-col gap-3 md:flex-row md:items-start md:justify-between">
        <div>
          <h4 className="font-display text-2xl text-mata">Fertilidade do Solo</h4>
          <p className="text-sm text-mata/70">Análise de {formatarData(fertilidade.dataAnalise)}</p>
        </div>
        <span className={`w-fit rounded-full px-4 py-2 text-sm font-semibold ${status.badge}`}>
          {fertilidade.classificacaoIndiceFertilidade}
        </span>
      </div>

      <div className="mt-5">
        <div className="flex items-end justify-between gap-4">
          <div>
            <p className="text-sm uppercase tracking-[0.18em] text-terra">IFS</p>
            <p className="font-display text-5xl text-mata">{nf.format(fertilidade.indiceFertilidade)}</p>
          </div>
          <p className="pb-2 text-sm text-mata/70">0 a 100</p>
        </div>
        <div className="mt-3 h-4 overflow-hidden rounded-full bg-mata/10">
          <div
            className={`h-full rounded-full ${status.bar}`}
            style={{ width: `${Math.max(0, Math.min(100, fertilidade.indiceFertilidade))}%` }}
          />
        </div>
      </div>

      <div className="mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-5">
        {indicadores.map(([titulo, valor, sufixo]) => (
          <div key={titulo} className="rounded-2xl border border-mata/10 p-4">
            <p className="text-xs uppercase tracking-[0.16em] text-terra">{titulo}</p>
            <p className="mt-2 text-2xl font-semibold text-mata">
              {nf.format(Number(valor))}
              {sufixo ?? ""}
            </p>
          </div>
        ))}
      </div>

      <div className="mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-3">
        {classificacoes.map(([titulo, valor]) => (
          <div key={titulo} className="flex items-center justify-between gap-3 rounded-2xl bg-neblina/60 px-4 py-3">
            <span className="text-sm font-semibold text-mata">{titulo}</span>
            <span className="text-right text-sm text-mata/75">{valor}</span>
          </div>
        ))}
      </div>

      <div className="mt-6 grid gap-3 lg:grid-cols-2">
        {recomendacoes.map(([titulo, texto]) => (
          <div key={titulo} className="rounded-2xl border border-mata/10 p-4">
            <p className="font-semibold text-mata">{titulo}</p>
            <p className="mt-2 text-sm leading-6 text-mata/75">{texto}</p>
          </div>
        ))}
      </div>

      <div className={`mt-6 rounded-2xl p-4 ${status.diagnostico}`}>
        <p className="font-semibold">Diagnóstico geral</p>
        <p className="mt-2 text-sm leading-6">{fertilidade.diagnosticoGeral}</p>
      </div>
    </section>
  );
}

function obterStatus(classificacao: string) {
  if (classificacao === "Baixa fertilidade") {
    return {
      badge: "bg-orange-100 text-orange-800",
      bar: "bg-orange-500",
      diagnostico: "bg-orange-50 text-orange-900",
    };
  }
  if (classificacao === "Fertilidade média") {
    return {
      badge: "bg-yellow-100 text-yellow-800",
      bar: "bg-yellow-500",
      diagnostico: "bg-yellow-50 text-yellow-900",
    };
  }
  return {
    badge: "bg-green-100 text-green-800",
    bar: "bg-green-600",
    diagnostico: "bg-green-50 text-green-900",
  };
}

function formatarData(data: string) {
  return new Intl.DateTimeFormat("pt-BR", { timeZone: "UTC" }).format(new Date(data));
}
