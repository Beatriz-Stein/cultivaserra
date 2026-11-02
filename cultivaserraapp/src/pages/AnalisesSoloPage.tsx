import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { Aviso, Migalhas, classeBotaoPrimario } from "../components/Formulario";
import { analiseSoloService } from "../services/analiseSoloService";
import { talhaoService } from "../services/talhaoService";
import type { AnaliseSolo, Talhao } from "../types/domain";

type Nivel = "bom" | "atencao" | "ruim";

// Mesmos limites usados no cálculo de fertilidade do backend (FertilidadeSoloService),
// para o mesmo valor ter a mesma cor em todas as telas.
const indicadores: Array<{ chave: keyof AnaliseSolo; rotulo: string; nivel: (valor: number) => Nivel }> = [
  { chave: "ph", rotulo: "pH", nivel: (v) => (v >= 5.5 && v <= 6.5 ? "bom" : v < 5 || v > 7.5 ? "ruim" : "atencao") },
  { chave: "materiaOrganica", rotulo: "Mat. orgânica", nivel: (v) => (v > 3 ? "bom" : v >= 1.5 ? "atencao" : "ruim") },
  { chave: "fosforo", rotulo: "Fósforo", nivel: (v) => (v > 20 ? "bom" : v >= 8 ? "atencao" : "ruim") },
  { chave: "potassio", rotulo: "Potássio", nivel: (v) => (v > 150 ? "bom" : v >= 60 ? "atencao" : "ruim") },
  { chave: "calcio", rotulo: "Cálcio", nivel: (v) => (v > 4 ? "bom" : v >= 1.5 ? "atencao" : "ruim") },
  { chave: "magnesio", rotulo: "Magnésio", nivel: (v) => (v > 1.5 ? "bom" : v >= 0.5 ? "atencao" : "ruim") },
  { chave: "aluminio", rotulo: "Alumínio", nivel: (v) => (v <= 0.5 ? "bom" : v <= 1 ? "atencao" : "ruim") },
];

const corNivel: Record<Nivel, string> = {
  bom: "bg-folha",
  atencao: "bg-amber-500",
  ruim: "bg-red-500",
};

const numero = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 2 });

function formatarData(data: string) {
  const [ano, mes, dia] = data.slice(0, 10).split("-");
  return `${dia}/${mes}/${ano}`;
}

function CartaoAnalise({ analise, maisRecente }: { analise: AnaliseSolo; maisRecente: boolean }) {
  const detalhes = [analise.profundidade && `${analise.profundidade} cm`, analise.textura].filter(Boolean).join(" · ");
  return (
    <article className="rounded-lg border border-black/10 bg-white">
      <header className="flex flex-col gap-3 p-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <div className="flex items-center gap-2">
            <h2 className="font-semibold text-mata">Análise de {formatarData(analise.dataAnalise)}</h2>
            {maisRecente && <span className="rounded-full bg-folha/15 px-2 py-0.5 text-xs font-medium text-mata">Mais recente</span>}
          </div>
          {detalhes && <p className="text-xs text-mata/55">{detalhes}</p>}
        </div>
        <Link to={`/analises-solo/${analise.id}/fertilidade`} className={`${classeBotaoPrimario} text-center`}>
          Ver resultado explicado
        </Link>
      </header>

      <dl className="grid grid-cols-2 gap-px border-t border-black/10 bg-black/10 sm:grid-cols-4 lg:grid-cols-7">
        {indicadores.map((indicador) => {
          const valor = analise[indicador.chave];
          const temValor = typeof valor === "number";
          return (
            <div key={indicador.chave} className="bg-white px-4 py-3">
              <dt className="text-xs text-mata/55">{indicador.rotulo}</dt>
              <dd className="mt-0.5 flex items-center gap-1.5 font-semibold text-mata">
                {temValor && <span className={`h-2 w-2 rounded-full ${corNivel[indicador.nivel(valor)]}`} aria-hidden="true" />}
                {temValor ? numero.format(valor) : "—"}
              </dd>
            </div>
          );
        })}
      </dl>

      <footer className="flex justify-end border-t border-black/10 px-4 py-2">
        <Link to={`/analises-solo/${analise.id}/editar`} className="rounded-full px-3 py-1.5 text-sm font-semibold text-mata/70 hover:bg-black/5 hover:text-mata">
          Editar valores
        </Link>
      </footer>
    </article>
  );
}

export function AnalisesSoloPage() {
  const { talhaoId } = useParams();
  const [items, setItems] = useState<AnaliseSolo[]>([]);
  const [talhao, setTalhao] = useState<Talhao | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);

  useEffect(() => {
    if (!talhaoId) return;

    setCarregando(true);
    Promise.all([analiseSoloService.listar(Number(talhaoId)), talhaoService.buscar(Number(talhaoId)).catch(() => null)])
      .then(([analises, dadosTalhao]) => {
        setItems([...analises].sort((a, b) => b.dataAnalise.localeCompare(a.dataAnalise)));
        setTalhao(dadosTalhao);
        setErro(null);
      })
      .catch(() => {
        setItems([]);
        setErro("Não foi possível carregar as análises de solo.");
      })
      .finally(() => setCarregando(false));
  }, [talhaoId]);

  return (
    <div className="mx-auto max-w-4xl">
      <Migalhas itens={[{ rotulo: "Propriedades", para: "/propriedades" }, { rotulo: talhao?.nome ?? "Talhão" }, { rotulo: "Análises de solo" }]} />
      <div className="mb-5 flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-xl font-semibold text-mata md:text-2xl">Análises de solo{talhao ? ` · ${talhao.nome}` : ""}</h1>
          <p className="mt-1 text-sm text-mata/60">
            Histórico dos laudos deste talhão. <span className="inline-flex items-center gap-1"><span className="h-2 w-2 rounded-full bg-folha" />bom</span>{" "}
            <span className="inline-flex items-center gap-1"><span className="h-2 w-2 rounded-full bg-amber-500" />atenção</span>{" "}
            <span className="inline-flex items-center gap-1"><span className="h-2 w-2 rounded-full bg-red-500" />corrigir</span>
          </p>
        </div>
        <Link className={`${classeBotaoPrimario} text-center`} to={`/talhoes/${talhaoId}/analises-solo/nova`}>
          + Nova análise
        </Link>
      </div>

      {carregando && (
        <div className="grid gap-3">
          <div className="h-36 animate-pulse rounded-lg bg-white" />
          <div className="h-36 animate-pulse rounded-lg bg-white" />
        </div>
      )}

      {!carregando && erro && <Aviso tipo="erro">{erro}</Aviso>}

      {!carregando && !erro && items.length === 0 && (
        <div className="rounded-lg border border-dashed border-black/15 bg-white p-8 text-center">
          <p className="font-semibold text-mata">Nenhuma análise cadastrada</p>
          <p className="mx-auto mt-1 max-w-sm text-sm text-mata/60">
            Cadastre os valores do laudo ou envie o PDF pela tela de Propriedades para o sistema explicar como está a terra.
          </p>
          <Link to={`/talhoes/${talhaoId}/analises-solo/nova`} className={`${classeBotaoPrimario} mt-4 inline-flex`}>
            Cadastrar análise
          </Link>
        </div>
      )}

      <div className="grid gap-3">
        {items.map((item, indice) => (
          <CartaoAnalise key={item.id} analise={item} maisRecente={indice === 0} />
        ))}
      </div>
    </div>
  );
}
