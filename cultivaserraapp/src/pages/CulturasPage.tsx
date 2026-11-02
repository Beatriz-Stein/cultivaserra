import { useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { culturaService } from "../services/culturaService";
import type { Cultura } from "../types/domain";
import { fotoDaCultura, normalizar } from "../utils/culturas";

type Filtro = "todas" | "curto" | "perene" | "melhora";

const filtros: Array<{ valor: Filtro; rotulo: string; aceita: (cultura: Cultura) => boolean }> = [
  { valor: "todas", rotulo: "Todas", aceita: () => true },
  { valor: "curto", rotulo: "Colheita rápida", aceita: (c) => !!c.cicloDias && c.cicloDias <= 120 },
  { valor: "perene", rotulo: "Perenes", aceita: (c) => !!c.cicloDias && c.cicloDias >= 365 },
  { valor: "melhora", rotulo: "Melhoram o solo", aceita: (c) => melhoraSolo(c) },
];

const explicacaoFamilia: Record<string, string> = {
  fabaceae: "Leguminosa: devolve nitrogênio ao solo. Ótima para rotação.",
  poaceae: "Gramínea: raízes que soltam a terra e deixam muita palhada.",
  solanaceae: "Família do tomate e da batata: evite plantar uma depois da outra.",
  brassicaceae: "Família da couve e do repolho: evite repetir no mesmo canteiro.",
  asteraceae: "Família da alface: ciclo curto, bom para alternar com outras.",
  rubiaceae: "Família do café: cultura de vários anos.",
  diversas: "Mistura de espécies que protegem e alimentam o solo.",
  musaceae: "Família da banana: não plante uma variedade de banana logo depois da outra no mesmo talhão.",
  zingiberaceae: "Família do gengibre: espere de 3 a 4 anos para voltar à mesma área.",
  piperaceae: "Família da pimenta-do-reino: cultura de vários anos, precisa de tutor.",
  euphorbiaceae: "Família da mandioca: rústica, aguenta solo fraco e pouca chuva.",
  araceae: "Família do inhame: gosta de solo úmido e rico em matéria orgânica.",
};

function melhoraSolo(cultura: Cultura) {
  const impacto = normalizar(cultura.impactoSolo);
  return impacto.includes("melhora") || impacto.includes("protecao") || normalizar(cultura.familiaBotanica) === "fabaceae";
}

function descreverCiclo(dias?: number) {
  if (!dias) return "Ciclo não informado";
  if (dias >= 365) return "Perene: produz por vários anos";
  const meses = Math.round(dias / 30);
  return meses <= 2 ? `Colheita em ~${dias} dias` : `Colheita em ~${meses} meses`;
}

function Medidor({ rotulo, valor }: { rotulo: string; valor?: string }) {
  const nivel = normalizar(valor).startsWith("alt") ? 3 : normalizar(valor).startsWith("med") ? 2 : normalizar(valor).startsWith("baix") ? 1 : 0;
  return (
    <div className="rounded-md bg-[#f3f2ee] px-3 py-2">
      <p className="text-[11px] font-semibold text-mata/50">{rotulo}</p>
      <div className="mt-1 flex items-center gap-2">
        <div className="flex gap-1" aria-hidden="true">
          {[1, 2, 3].map((ponto) => (
            <span key={ponto} className={`h-2 w-5 rounded-full ${ponto <= nivel ? "bg-folha" : "bg-mata/10"}`} />
          ))}
        </div>
        <span className="text-sm font-semibold text-mata">{valor ?? "—"}</span>
      </div>
    </div>
  );
}

function CartaoCultura({ cultura }: { cultura: Cultura }) {
  const familia = explicacaoFamilia[normalizar(cultura.familiaBotanica)];
  const bom = melhoraSolo(cultura);
  const foto = fotoDaCultura(cultura.nome);
  return (
    <article className="group flex flex-col overflow-hidden rounded-lg border border-mata/10 bg-white transition duration-300 hover:border-folha/40">
      <div className={`relative overflow-hidden bg-mata px-5 pb-5 text-white ${foto ? "flex min-h-[176px] flex-col justify-end pt-16" : "pt-6"}`}>
        {foto ? (
          <>
            <img
              src={foto}
              alt=""
              loading="lazy"
              className="absolute inset-0 h-full w-full object-cover transition-transform duration-700 group-hover:scale-105"
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/75 via-black/35 to-black/5" />
          </>
        ) : (
          <svg
            className="pointer-events-none absolute -right-4 -top-4 h-28 w-28 text-white/10 transition-transform duration-500 group-hover:rotate-12 group-hover:scale-110"
            viewBox="0 0 24 24"
            fill="none"
            aria-hidden="true"
          >
            <path d="M12 21V10m0 0C8 10 5 8 4 4c4 0 7 2 8 6Zm0 0c4 0 7-2 8-6-4 0-7 2-8 6Z" stroke="currentColor" strokeWidth="1.4" strokeLinecap="round" strokeLinejoin="round" />
          </svg>
        )}
        <h3 className="relative font-semibold text-2xl">{cultura.nome}</h3>
        {cultura.nomeCientifico && <p className="relative text-sm italic text-white/65">{cultura.nomeCientifico}</p>}
        <p className="relative mt-3 inline-flex self-start rounded-full bg-white/15 backdrop-blur px-3 py-1 text-xs font-semibold">{descreverCiclo(cultura.cicloDias)}</p>
      </div>

      <div className="flex flex-1 flex-col gap-4 p-5">
        <div className="grid grid-cols-2 gap-2">
          <Medidor rotulo="Precisa de água" valor={cultura.exigenciaHidrica} />
          <Medidor rotulo="Precisa de adubo" valor={cultura.exigenciaNutricional} />
        </div>

        {cultura.impactoSolo && (
          <p className={`rounded-md px-3 py-2 text-sm ${bom ? "bg-folha/10 text-mata" : "bg-[#f3f2ee] text-mata/80"}`}>
            <strong>Efeito no solo:</strong> {cultura.impactoSolo}
          </p>
        )}

        {cultura.descricao && <p className="text-sm leading-6 text-mata/70">{cultura.descricao}</p>}
        {familia && <p className="text-xs leading-5 text-mata/55">{familia}</p>}

        <Link
          to={`/plantios/novo?culturaId=${cultura.id}`}
          className="mt-auto self-start rounded-full border border-mata/20 px-4 py-2 text-sm font-semibold text-mata transition hover:border-mata hover:bg-mata hover:text-white"
        >
          Planejar plantio
        </Link>
      </div>
    </article>
  );
}

export function CulturasPage() {
  const [culturas, setCulturas] = useState<Cultura[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [busca, setBusca] = useState("");
  const [filtro, setFiltro] = useState<Filtro>("todas");

  useEffect(() => {
    culturaService
      .listar()
      .then((dados) => setCulturas([...dados].sort((a, b) => a.nome.localeCompare(b.nome))))
      .catch(() => setErro("Não foi possível carregar as culturas."))
      .finally(() => setCarregando(false));
  }, []);

  const visiveis = useMemo(() => {
    const termo = normalizar(busca.trim());
    const regra = filtros.find((item) => item.valor === filtro)!;
    return culturas.filter((cultura) => regra.aceita(cultura) && (!termo || normalizar(cultura.nome).includes(termo)));
  }, [culturas, busca, filtro]);

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-4 lg:flex-row lg:items-end lg:justify-between">
        <div>
          <h1 className="text-xl font-semibold text-mata md:text-2xl">Culturas</h1>
          <p className="mt-2 max-w-2xl text-mata/70">Conheça cada cultura: quanto tempo leva, quanto precisa de água e adubo e como ela afeta o solo.</p>
        </div>
        <Link to="/recomendacoes" className="self-start rounded-full bg-mata px-5 py-3 text-sm font-semibold text-white transition hover:bg-folha lg:self-auto">
          Não sabe qual escolher? Veja sugestões →
        </Link>
      </div>

      <div className="flex flex-col gap-3 md:flex-row md:items-center">
        <input
          type="search"
          value={busca}
          onChange={(evento) => setBusca(evento.target.value)}
          placeholder="Buscar cultura..."
          aria-label="Buscar cultura"
          className="w-full rounded-full border border-mata/15 bg-white px-5 py-3 text-mata outline-none transition hover:border-mata/30 focus:border-folha focus:ring-4 focus:ring-folha/15 md:max-w-xs"
        />
        <div className="flex flex-wrap gap-2">
          {filtros.map((item) => (
            <button
              key={item.valor}
              type="button"
              onClick={() => setFiltro(item.valor)}
              aria-pressed={filtro === item.valor}
              className={`rounded-full px-4 py-2 text-sm font-semibold transition ${
                filtro === item.valor ? "bg-mata text-white" : "bg-white text-mata/70 hover:bg-[#f3f2ee] hover:text-mata"
              }`}
            >
              {item.rotulo}
            </button>
          ))}
        </div>
      </div>

      {carregando && (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {[0, 1, 2].map((item) => (
            <div key={item} className="h-80 animate-pulse rounded-lg bg-mata/5" />
          ))}
        </div>
      )}

      {erro && <div className="rounded-lg bg-red-50 p-5 text-sm text-red-700">{erro}</div>}

      {!carregando && !erro && visiveis.length === 0 && (
        <p className="rounded-lg border border-mata/10 bg-white/80 p-6 text-sm text-mata/65">Nenhuma cultura encontrada com esse filtro.</p>
      )}

      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
        {visiveis.map((cultura) => (
          <CartaoCultura key={cultura.id} cultura={cultura} />
        ))}
      </div>
    </div>
  );
}
