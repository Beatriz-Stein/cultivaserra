import { useCallback, useEffect, useMemo, useState } from "react";
import { Link } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { plantioService } from "../services/plantioService";
import type { Plantio } from "../types/domain";
import { fotoDaCultura } from "../utils/culturas";
import { estiloStatusPlantio, formatarData, situacaoDoPlantio } from "../utils/plantio";

type Filtro = "ATIVOS" | "PLANEJADO" | "ENCERRADOS" | "TODOS";

const filtros: Array<{ valor: Filtro; rotulo: string; aceita: (plantio: Plantio) => boolean }> = [
  { valor: "ATIVOS", rotulo: "Em andamento", aceita: (plantio) => plantio.status === "EM_ANDAMENTO" },
  { valor: "PLANEJADO", rotulo: "Planejados", aceita: (plantio) => plantio.status === "PLANEJADO" },
  { valor: "ENCERRADOS", rotulo: "Encerrados", aceita: (plantio) => plantio.status === "COLHIDO" || plantio.status === "PERDIDO" },
  { valor: "TODOS", rotulo: "Todos", aceita: () => true },
];

function CartaoPlantio({ plantio }: { plantio: Plantio }) {
  const atrasado = plantio.colheitaAtrasada;
  const foto = fotoDaCultura(plantio.culturaNome);
  return (
    <Link
      to={`/plantios/${plantio.id}`}
      className="group flex flex-col overflow-hidden rounded-lg border border-mata/10 bg-white transition duration-300 hover:border-folha/40"
    >
      <div className="relative flex min-h-[132px] items-end justify-between gap-3 overflow-hidden bg-mata p-5 pt-10">
        {foto && (
          <>
            <img src={foto} alt="" loading="lazy" className="absolute inset-0 h-full w-full object-cover transition-transform duration-700 group-hover:scale-105" />
            <div className="absolute inset-0 bg-gradient-to-t from-black/75 via-black/30 to-black/0" />
          </>
        )}
        <div className="relative min-w-0">
          <h3 className="font-semibold text-2xl text-white">{plantio.culturaNome}</h3>
          <p className="truncate text-sm text-white/80">
            {plantio.talhaoNome} · {plantio.propriedadeNome}
          </p>
        </div>
        <span className={`relative shrink-0 rounded-full px-3 py-1 text-xs font-semibold ${estiloStatusPlantio[plantio.status]}`}>
          {plantio.statusDescricao}
        </span>
      </div>

      <div className="flex flex-1 flex-col p-5 pt-0">

      {plantio.progresso !== undefined && plantio.progresso !== null && (
        <div className="mt-5">
          <div className="h-2.5 overflow-hidden rounded-full bg-neblina">
            <div
              className={`h-full rounded-full transition-all duration-700 ${atrasado ? "bg-amber-400" : plantio.status === "PERDIDO" ? "bg-red-400" : "bg-folha"}`}
              style={{ width: `${plantio.progresso}%` }}
            />
          </div>
          <div className="mt-2 flex justify-between text-xs text-mata/55">
            <span>Plantio {formatarData(plantio.dataInicio)}</span>
            <span>Colheita {formatarData(plantio.dataFim ?? plantio.dataPrevisaoColheita)}</span>
          </div>
        </div>
      )}

      <p className={`mt-4 text-sm font-semibold ${atrasado ? "text-amber-700" : "text-mata"}`}>{situacaoDoPlantio(plantio)}</p>

      <p className="mt-1 text-xs text-mata/55">
        {plantio.ultimaOcorrencia
          ? `Último registro: ${plantio.ultimaOcorrencia.tipoDescricao.toLowerCase()} em ${formatarData(plantio.ultimaOcorrencia.dataOcorrencia)}`
          : "Nenhum registro de acompanhamento ainda"}
      </p>

      <span className="mt-4 text-sm font-semibold text-terra transition group-hover:translate-x-1">Acompanhar →</span>
      </div>
    </Link>
  );
}

export function PlantiosPage() {
  const [plantios, setPlantios] = useState<Plantio[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [filtro, setFiltro] = useState<Filtro>("ATIVOS");

  const carregar = useCallback(() => {
    setCarregando(true);
    setErro(null);
    plantioService
      .listar()
      .then((dados) => {
        setPlantios(dados);
        // Se não há nada em andamento, abre direto na aba que tem conteúdo
        if (!dados.some((plantio) => plantio.status === "EM_ANDAMENTO") && dados.length > 0) {
          setFiltro("TODOS");
        }
      })
      .catch(() => setErro("Não foi possível carregar os plantios."))
      .finally(() => setCarregando(false));
  }, []);

  useEffect(() => {
    carregar();
  }, [carregar]);

  const filtroAtual = filtros.find((item) => item.valor === filtro)!;
  const visiveis = useMemo(() => plantios.filter(filtroAtual.aceita), [plantios, filtroAtual]);

  return (
    <div>
      <PageHeader title="Plantios" subtitle="Acompanhe cada cultura do plantio até a colheita." />

      <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div className="flex flex-wrap gap-2" role="tablist" aria-label="Filtrar plantios">
          {filtros.map((item) => {
            const ativo = item.valor === filtro;
            const quantidade = plantios.filter(item.aceita).length;
            return (
              <button
                key={item.valor}
                type="button"
                role="tab"
                aria-selected={ativo}
                onClick={() => setFiltro(item.valor)}
                className={`rounded-full px-4 py-2 text-sm font-semibold transition ${
                  ativo ? "bg-mata text-white" : "bg-white text-mata/70 hover:bg-[#f3f2ee] hover:text-mata"
                }`}
              >
                {item.rotulo} <span className={ativo ? "text-white/70" : "text-mata/40"}>({quantidade})</span>
              </button>
            );
          })}
        </div>
        <Link
          to="/plantios/novo"
          className="rounded-full bg-mata px-5 py-3 text-center text-sm font-semibold text-white transition hover:bg-folha"
        >
          + Novo plantio
        </Link>
      </div>

      {carregando && (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {[0, 1, 2].map((item) => (
            <div key={item} className="h-56 animate-pulse rounded-lg bg-mata/5" />
          ))}
        </div>
      )}

      {!carregando && erro && (
        <div className="flex flex-col items-start gap-3 rounded-lg bg-red-50 p-5 text-sm text-red-700">
          {erro}
          <button type="button" onClick={carregar} className="rounded-full bg-red-700 px-4 py-2 font-semibold text-white">
            Tentar novamente
          </button>
        </div>
      )}

      {!carregando && !erro && plantios.length === 0 && (
        <div className="rounded-lg border border-dashed border-mata/20 bg-white p-8 text-center">
          <h2 className="font-semibold text-2xl text-mata">Nenhum plantio registrado</h2>
          <p className="mx-auto mt-2 max-w-md text-sm text-mata/65">
            Registre o que foi plantado em cada talhão para acompanhar o crescimento, anotar adubações, irrigações e pragas, e saber quando colher.
          </p>
          <Link to="/plantios/novo" className="mt-5 inline-flex rounded-full bg-mata px-6 py-3 text-sm font-semibold text-white hover:bg-folha">
            Registrar primeiro plantio
          </Link>
        </div>
      )}

      {!carregando && !erro && plantios.length > 0 && visiveis.length === 0 && (
        <p className="rounded-lg border border-mata/10 bg-white p-6 text-sm text-mata/65">Nenhum plantio nesta categoria.</p>
      )}

      {!carregando && !erro && visiveis.length > 0 && (
        <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
          {visiveis.map((plantio) => (
            <CartaoPlantio key={plantio.id} plantio={plantio} />
          ))}
        </div>
      )}
    </div>
  );
}
