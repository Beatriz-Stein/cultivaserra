import { Link } from "react-router-dom";
import type { AnaliseSolo, FertilidadeSoloResponse } from "../types/domain";

type Props = {
  fertilidade: FertilidadeSoloResponse;
  analise?: AnaliseSolo | null;
};

type Nivel = "bom" | "atencao" | "ruim";

const nf = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 2 });

const estiloNivel: Record<Nivel, { chip: string; barra: string; rotulo: string }> = {
  bom: { chip: "bg-folha/15 text-mata", barra: "bg-folha", rotulo: "Bom" },
  atencao: { chip: "bg-amber-100 text-amber-800", barra: "bg-amber-400", rotulo: "Atenção" },
  ruim: { chip: "bg-red-100 text-red-700", barra: "bg-red-500", rotulo: "Precisa corrigir" },
};

/** Traduz a classificação técnica em bom / atenção / ruim, conforme o indicador. */
function nivelDe(indicador: "ph" | "nutriente" | "aluminio" | "saturacaoAluminio", classificacao: string): Nivel {
  const c = classificacao.toLowerCase();
  if (indicador === "ph") {
    if (c === "adequado") return "bom";
    if (c.startsWith("muito")) return "ruim";
    return "atencao";
  }
  if (indicador === "aluminio") {
    if (c === "ausente" || c === "baixo") return "bom";
    if (c.startsWith("méd")) return "atencao";
    return "ruim";
  }
  if (indicador === "saturacaoAluminio") {
    if (c === "baixa") return "bom";
    if (c === "média") return "atencao";
    return "ruim";
  }
  if (c.startsWith("alt")) return "bom";
  if (c.startsWith("méd")) return "atencao";
  return "ruim";
}

function Semaforo({ nivel }: { nivel: Nivel }) {
  const ordem: Nivel[] = ["ruim", "atencao", "bom"];
  return (
    <div className="flex gap-1" aria-hidden="true">
      {ordem.map((item) => (
        <span key={item} className={`h-1.5 flex-1 rounded-full transition ${item === nivel ? estiloNivel[item].barra : "bg-mata/10"}`} />
      ))}
    </div>
  );
}

function Anel({ valor, nivel }: { valor: number; nivel: Nivel }) {
  const raio = 52;
  const circunferencia = 2 * Math.PI * raio;
  const preenchido = (Math.max(0, Math.min(100, valor)) / 100) * circunferencia;
  const cor = nivel === "bom" ? "text-folha" : nivel === "atencao" ? "text-amber-400" : "text-red-500";
  return (
    <div className="relative h-36 w-36 shrink-0">
      <svg viewBox="0 0 120 120" className="h-full w-full -rotate-90">
        <circle cx="60" cy="60" r={raio} fill="none" strokeWidth="12" className="stroke-mata/10" />
        <circle
          cx="60"
          cy="60"
          r={raio}
          fill="none"
          strokeWidth="12"
          strokeLinecap="round"
          stroke="currentColor"
          className={`${cor} transition-all duration-1000`}
          strokeDasharray={`${preenchido} ${circunferencia}`}
        />
      </svg>
      <div className="absolute inset-0 flex flex-col items-center justify-center">
        <span className="font-semibold text-4xl text-mata">{Math.round(valor)}</span>
        <span className="text-xs text-mata/55">de 100</span>
      </div>
    </div>
  );
}

function formatarData(data: string) {
  const [ano, mes, dia] = data.slice(0, 10).split("-");
  return `${dia}/${mes}/${ano}`;
}

export function FertilidadeSoloCard({ fertilidade, analise }: Props) {
  const geral: Nivel =
    fertilidade.classificacaoIndiceFertilidade === "Boa fertilidade"
      ? "bom"
      : fertilidade.classificacaoIndiceFertilidade === "Fertilidade média"
        ? "atencao"
        : "ruim";

  const frase = {
    bom: "Seu solo está bom para plantar.",
    atencao: "Seu solo é razoável, mas precisa de alguns ajustes.",
    ruim: "Seu solo precisa de correção antes de plantar.",
  }[geral];

  const nivelPh = nivelDe("ph", fertilidade.classificacaoPh);
  const nivelV = nivelDe("nutriente", fertilidade.classificacaoSaturacaoBases);
  const nivelAl = nivelDe("aluminio", fertilidade.classificacaoAluminio);
  const nivelP = nivelDe("nutriente", fertilidade.classificacaoFosforo);
  const nivelK = nivelDe("nutriente", fertilidade.classificacaoPotassio);
  const nivelMo = nivelDe("nutriente", fertilidade.classificacaoMateriaOrganica);
  const nivelCaMg =
    nivelDe("nutriente", fertilidade.classificacaoCalcio) === "ruim" || nivelDe("nutriente", fertilidade.classificacaoMagnesio) === "ruim";

  const acoes: Array<{ titulo: string; porque: string; quando: string }> = [];
  const calagem = fertilidade.necessidadeCalagem;
  const precisaCalcario = calagem !== null ? calagem > 0 : nivelPh !== "bom" || nivelV === "ruim";
  if (precisaCalcario) {
    acoes.push({
      titulo: calagem ? `Aplicar calcário: ${nf.format(calagem)} t/ha` : "Aplicar calcário",
      porque: `O solo está ácido ("azedo"). O calcário corrige a acidez e ajuda a planta a aproveitar os nutrientes.${
        calagem ? ` São cerca de ${nf.format(Math.round(calagem * 100))} g por metro quadrado (calcário PRNT 100%), espalhados e misturados na terra.` : ""
      }${
        nivelCaMg ? " Prefira o calcário dolomítico, que também repõe cálcio e magnésio." : ""
      }`,
      quando: "De 60 a 90 dias antes de plantar.",
    });
  }
  if (nivelAl !== "bom") {
    acoes.push({
      titulo: "Neutralizar o alumínio",
      porque: "O alumínio em excesso queima as raízes. O calcário ajuda a neutralizar; em alguns casos o técnico indica também o gesso agrícola.",
      quando: "Junto com a calagem.",
    });
  }
  if (nivelP === "ruim") {
    acoes.push({
      titulo: "Adubar com fósforo",
      porque: "Falta fósforo, que forma raízes, flores e frutos. Exemplo de adubo: superfosfato simples.",
      quando: "Na cova ou no sulco, na hora do plantio.",
    });
  }
  if (nivelK === "ruim") {
    acoes.push({
      titulo: "Adubar com potássio",
      porque: "Falta potássio, que dá resistência à planta e qualidade aos frutos. Exemplo de adubo: cloreto de potássio.",
      quando: "No plantio e em cobertura, dividido em partes.",
    });
  }
  if (nivelMo === "ruim") {
    acoes.push({
      titulo: "Aumentar a matéria orgânica",
      porque: "O solo tem pouca matéria orgânica. Esterco curtido, composto ou palhada deixam a terra mais fofa e guardam água.",
      quando: "Antes do plantio e sempre que possível.",
    });
  }

  const nutrientes: Array<{
    nome: string;
    sigla?: string;
    valor?: number;
    unidade: string;
    classificacao: string;
    nivel: Nivel;
    serve: string;
    /** Faixa boa, com os mesmos limites da classificação do backend (FertilidadeSoloService). */
    referencia: string;
  }> = [
    { nome: "Acidez do solo", sigla: "pH", valor: analise?.ph, unidade: "", classificacao: fertilidade.classificacaoPh, nivel: nivelPh, serve: "Mostra se o solo está ácido.", referencia: "de 6,0 a 7,0" },
    { nome: "Matéria orgânica", sigla: "MO", valor: analise?.materiaOrganica, unidade: "dag/kg", classificacao: fertilidade.classificacaoMateriaOrganica, nivel: nivelMo, serve: "Restos de plantas e esterco. Deixa o solo fofo e guarda água.", referencia: "acima de 3 dag/kg" },
    { nome: "Fósforo", sigla: "P", valor: analise?.fosforo, unidade: "mg/dm³", classificacao: fertilidade.classificacaoFosforo, nivel: nivelP, serve: "Forma raízes, flores e frutos.", referencia: fertilidade.referenciaFosforo },
    { nome: "Potássio", sigla: "K", valor: analise?.potassio, unidade: "mg/dm³", classificacao: fertilidade.classificacaoPotassio, nivel: nivelK, serve: "Dá resistência à planta e qualidade aos frutos.", referencia: fertilidade.referenciaPotassio },
    { nome: "Cálcio", sigla: "Ca", valor: analise?.calcio, unidade: "cmolc/dm³", classificacao: fertilidade.classificacaoCalcio, nivel: nivelDe("nutriente", fertilidade.classificacaoCalcio), serve: "Fortalece as raízes e a estrutura da planta.", referencia: "acima de 4 cmolc/dm³" },
    { nome: "Magnésio", sigla: "Mg", valor: analise?.magnesio, unidade: "cmolc/dm³", classificacao: fertilidade.classificacaoMagnesio, nivel: nivelDe("nutriente", fertilidade.classificacaoMagnesio), serve: "Deixa as folhas verdes e ajuda a planta a se alimentar da luz.", referencia: "acima de 1 cmolc/dm³" },
    { nome: "Alumínio", sigla: "Al", valor: analise?.aluminio, unidade: "cmolc/dm³", classificacao: fertilidade.classificacaoAluminio, nivel: nivelAl, serve: "É tóxico: prejudica as raízes. Quanto menos, melhor.", referencia: "abaixo de 0,3 cmolc/dm³" },
  ];

  const tecnicos = [
    { titulo: "Saturação por bases (V%)", valor: `${nf.format(fertilidade.saturacaoBases)}%`, explica: `Quanto do solo está ocupado por nutrientes bons. Para esta cultura, o ideal é chegar a ${nf.format(fertilidade.saturacaoBasesDesejada)}%.` },
    { titulo: "Saturação por alumínio (m%)", valor: `${nf.format(fertilidade.saturacaoAluminio)}%`, explica: "Quanto do solo está ocupado por alumínio. Quanto menor, melhor: abaixo de 20% é baixa." },
    { titulo: "CTC total", valor: nf.format(fertilidade.ctcTotal), explica: "Capacidade do solo de segurar nutrientes, como uma 'caixa d'água' de adubo." },
    { titulo: "Soma de bases (SB)", valor: nf.format(fertilidade.somaBases), explica: "Total de cálcio, magnésio, potássio e sódio no solo." },
  ];

  return (
    <div className="grid gap-6">
      {/* Resumo */}
      <section className="flex flex-col items-center gap-6 rounded-lg border border-mata/10 bg-white p-6 text-center sm:flex-row sm:text-left md:p-8">
        <Anel valor={fertilidade.indiceFertilidade} nivel={geral} />
        <div>
          <span className={`inline-flex rounded-full px-3 py-1 text-xs font-semibold ${estiloNivel[geral].chip}`}>
            {fertilidade.classificacaoIndiceFertilidade}
          </span>
          <h2 className="mt-3 text-xl font-semibold text-mata md:text-2xl">{frase}</h2>
          <p className="mt-2 text-sm text-mata/65">
            Nota de fertilidade calculada a partir da análise de {formatarData(fertilidade.dataAnalise)}
            {analise?.profundidade ? `, amostra de ${analise.profundidade} cm de profundidade` : ""}. Quanto mais perto de 100, melhor.
          </p>
        </div>
      </section>

      {/* O que fazer */}
      <section className="rounded-lg border border-mata/10 bg-white p-6 md:p-8">
        <h2 className="font-semibold text-2xl text-mata">O que fazer antes de plantar</h2>
        {acoes.length === 0 ? (
          <div className="mt-4 flex items-center gap-3 rounded-lg bg-folha/10 p-5 text-mata">
            <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-full bg-mata text-white">✓</span>
            Nenhuma correção urgente. Mantenha a adubação de manutenção indicada para a cultura.
          </div>
        ) : (
          <ol className="mt-5 grid gap-3 md:grid-cols-2">
            {acoes.map((acao, indice) => (
              <li
                key={acao.titulo}
                className="flex gap-4 rounded-lg border border-mata/10 bg-[#f3f2ee] p-5 transition duration-300 hover:border-folha/40 hover:bg-white"
              >
                <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-terra font-semibold text-white">{indice + 1}</span>
                <div>
                  <p className="font-semibold text-mata">{acao.titulo}</p>
                  <p className="mt-1 text-sm leading-6 text-mata/75">{acao.porque}</p>
                  <p className="mt-2 text-xs font-semibold text-terra">Quando: {acao.quando}</p>
                </div>
              </li>
            ))}
          </ol>
        )}
        <p className="mt-4 text-xs text-mata/55">
          As quantidades de calcário e adubo dependem da cultura. Confirme as doses com um técnico agrícola ou com o Incaper.
        </p>
      </section>

      {/* Nutrientes */}
      <section className="rounded-lg border border-mata/10 bg-white p-6 md:p-8">
        <div className="flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
          <div>
            <h2 className="font-semibold text-2xl text-mata">Como está cada item do solo</h2>
            <p className="mt-1 text-sm text-mata/60">Verde está bom, amarelo merece atenção e vermelho precisa de correção.</p>
            <p className="mt-1 text-sm text-mata/60">{fertilidade.baseInterpretacao}</p>
          </div>
          <div className="flex gap-3 text-xs text-mata/60">
            {(["bom", "atencao", "ruim"] as Nivel[]).map((nivel) => (
              <span key={nivel} className="flex items-center gap-1.5">
                <span className={`h-2.5 w-2.5 rounded-full ${estiloNivel[nivel].barra}`} />
                {estiloNivel[nivel].rotulo}
              </span>
            ))}
          </div>
        </div>
        <div className="mt-5 grid gap-3 sm:grid-cols-2 xl:grid-cols-3">
          {nutrientes.map((item) => (
            <article
              key={item.nome}
              className="group rounded-lg border border-mata/10 bg-white p-4 transition duration-300"
            >
              <div className="flex items-start justify-between gap-3">
                <div>
                  <p className="font-semibold text-mata">
                    {item.nome} {item.sigla && <span className="font-normal text-mata/45">({item.sigla})</span>}
                  </p>
                  {item.valor !== undefined && item.valor !== null && (
                    <p className="text-sm text-mata/60">
                      {nf.format(item.valor)} {item.unidade}
                    </p>
                  )}
                </div>
                <span className={`shrink-0 rounded-full px-2.5 py-1 text-xs font-semibold ${estiloNivel[item.nivel].chip}`}>{item.classificacao}</span>
              </div>
              <div className="mt-3">
                <Semaforo nivel={item.nivel} />
              </div>
              <p className="mt-2 text-xs font-semibold text-mata/70">
                Bom: <span className="font-normal">{item.referencia}</span>
              </p>
              <p className="mt-1 text-sm leading-6 text-mata/70">{item.serve}</p>
            </article>
          ))}
        </div>
      </section>

      {/* Detalhes técnicos */}
      <details className="group rounded-lg border border-mata/10 bg-white/80 p-6">
        <summary className="flex cursor-pointer list-none items-center justify-between font-semibold text-mata">
          Ver detalhes técnicos (para o agrônomo)
          <span className="transition-transform group-open:rotate-180">⌄</span>
        </summary>
        <div className="mt-5 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          {tecnicos.map((item) => (
            <div key={item.titulo} className="rounded-lg bg-[#f3f2ee] p-4">
              <p className="text-xs font-semibold text-terra">{item.titulo}</p>
              <p className="mt-1 font-semibold text-2xl text-mata">{item.valor}</p>
              <p className="mt-1 text-xs leading-5 text-mata/60">{item.explica}</p>
            </div>
          ))}
        </div>
        <div className="mt-4 grid gap-2 text-sm leading-6 text-mata/75">
          <p><strong>Calagem:</strong> {fertilidade.recomendacaoCalagem}</p>
          <p><strong>Gessagem:</strong> {fertilidade.recomendacaoGessagem}</p>
          <p><strong>Fósforo:</strong> {fertilidade.recomendacaoFosforo}</p>
          <p><strong>Potássio:</strong> {fertilidade.recomendacaoPotassio}</p>
          <p><strong>Matéria orgânica:</strong> {fertilidade.recomendacaoMateriaOrganica}</p>
        </div>
        <p className="mt-4 text-xs leading-5 text-mata/55">
          Faixas e cálculos: {fertilidade.fonte} O índice de 0 a 100 é uma nota do CultivaSerra que combina essas classes.
        </p>
      </details>

      {/* Próximo passo */}
      <Link
        to={`/recomendacoes?talhaoId=${fertilidade.talhaoId}`}
        className="group flex flex-col items-start justify-between gap-4 rounded-lg bg-mata p-6 text-white transition hover:bg-folha sm:flex-row sm:items-center md:p-8"
      >
        <div>
          <p className="text-xs font-semibold text-white/60">Próximo passo</p>
          <p className="mt-1 font-semibold text-2xl">Descubra o que plantar neste talhão</p>
          <p className="mt-1 text-sm text-white/75">Com base neste resultado, na altitude e no que já foi plantado.</p>
        </div>
        <span className="rounded-full bg-white px-5 py-3 text-sm font-semibold text-mata transition group-hover:translate-x-1">Ver sugestões →</span>
      </Link>
    </div>
  );
}
