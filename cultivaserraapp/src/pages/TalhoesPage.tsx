import { useEffect, useState } from "react";
import { Link, useParams } from "react-router-dom";
import { Aviso, Migalhas, classeBotaoPrimario } from "../components/Formulario";
import { propriedadeService } from "../services/propriedadeService";
import { talhaoService } from "../services/talhaoService";
import type { Propriedade, Talhao } from "../types/domain";

export function TalhoesPage() {
  const { propriedadeId } = useParams();
  const [items, setItems] = useState<Talhao[]>([]);
  const [propriedade, setPropriedade] = useState<Propriedade | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);

  useEffect(() => {
    if (!propriedadeId) return;
    Promise.all([talhaoService.listar(Number(propriedadeId)), propriedadeService.buscar(Number(propriedadeId)).catch(() => null)])
      .then(([talhoes, dadosPropriedade]) => {
        setItems(talhoes);
        setPropriedade(dadosPropriedade);
      })
      .catch(() => setErro("Não foi possível carregar os talhões."))
      .finally(() => setCarregando(false));
  }, [propriedadeId]);

  return (
    <div className="mx-auto max-w-4xl">
      <Migalhas itens={[{ rotulo: "Propriedades", para: "/propriedades" }, { rotulo: propriedade?.nome ?? "Talhões" }]} />
      <div className="mb-5 flex flex-col gap-3 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-xl font-semibold text-mata md:text-2xl">Talhões{propriedade ? ` · ${propriedade.nome}` : ""}</h1>
          <p className="mt-1 text-sm text-mata/60">Cada talhão é uma área de plantio, com solo e plantios próprios.</p>
        </div>
        <Link className={`${classeBotaoPrimario} text-center`} to={`/propriedades/${propriedadeId}/talhoes/novo`}>
          + Novo talhão
        </Link>
      </div>

      {carregando && <div className="h-40 animate-pulse rounded-lg bg-white" />}
      {erro && <Aviso tipo="erro">{erro}</Aviso>}

      {!carregando && !erro && items.length === 0 && (
        <div className="rounded-lg border border-dashed border-black/15 bg-white p-8 text-center text-sm text-mata/65">
          Nenhum talhão nesta propriedade ainda.
        </div>
      )}

      {items.length > 0 && (
        <ul className="divide-y divide-black/10 rounded-lg border border-black/10 bg-white">
          {items.map((item) => (
            <li key={item.id} className="flex flex-col gap-3 p-4 sm:flex-row sm:items-center sm:justify-between">
              <div>
                <p className="font-semibold text-mata">{item.nome}</p>
                <p className="text-sm text-mata/55">
                  {[item.area ? `${String(item.area).replace(".", ",")} ha` : null, item.tipoSoloNome, item.tipoIrrigacaoNome].filter(Boolean).join(" · ") ||
                    "Sem detalhes"}
                </p>
              </div>
              <div className="flex gap-2">
                <Link to={`/talhoes/${item.id}/analises-solo`} className="rounded-full border border-mata/30 px-4 py-2 text-sm font-semibold text-mata hover:bg-mata/5">
                  Análises
                </Link>
                <Link to={`/talhoes/${item.id}/editar`} className="rounded-full px-4 py-2 text-sm font-semibold text-mata/70 hover:bg-black/5">
                  Editar
                </Link>
              </div>
            </li>
          ))}
        </ul>
      )}
    </div>
  );
}
