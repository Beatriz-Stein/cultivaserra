import { ChangeEvent, useEffect, useRef, useState } from "react";
import { Link } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { analiseSoloService } from "../services/analiseSoloService";
import { propriedadeService } from "../services/propriedadeService";
import { talhaoService } from "../services/talhaoService";
import type { PropriedadeComTalhoes, TalhaoResumo } from "../types/domain";

type TalhaoParaExclusao = {
  propriedadeId: number;
  talhao: TalhaoResumo;
};

export function PropriedadesPage() {
  const [items, setItems] = useState<PropriedadeComTalhoes[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [talhaoParaExclusao, setTalhaoParaExclusao] = useState<TalhaoParaExclusao | null>(null);
  const [excluindo, setExcluindo] = useState(false);
  const [loadingImportacaoPorTalhao, setLoadingImportacaoPorTalhao] = useState<Record<number, boolean>>({});
  const [mensagensSucesso, setMensagensSucesso] = useState<Record<number, string>>({});
  const [mensagensErro, setMensagensErro] = useState<Record<number, string>>({});

  useEffect(() => {
    propriedadeService
      .listarMinhasComTalhoes()
      .then((data) => {
        setItems(data);
        setErro(null);
      })
      .catch(() => {
        setItems([]);
        setErro("Não foi possível carregar suas propriedades.");
      })
      .finally(() => setCarregando(false));
  }, []);

  useEffect(() => {
    const propriedadesComMensagem = Object.keys(mensagensSucesso);
    if (propriedadesComMensagem.length === 0) return;

    const timer = window.setTimeout(() => setMensagensSucesso({}), 3000);
    return () => window.clearTimeout(timer);
  }, [mensagensSucesso]);

  async function confirmarExclusao() {
    if (!talhaoParaExclusao) return;

    const { propriedadeId, talhao } = talhaoParaExclusao;
    setExcluindo(true);

    try {
      await talhaoService.remover(talhao.id);
      setItems((propriedades) =>
        propriedades.map((propriedade) =>
          propriedade.id === propriedadeId
            ? { ...propriedade, talhoes: propriedade.talhoes.filter((item) => item.id !== talhao.id) }
            : propriedade,
        ),
      );
      setMensagensErro((mensagens) => {
        const novasMensagens = { ...mensagens };
        delete novasMensagens[propriedadeId];
        return novasMensagens;
      });
      setMensagensSucesso({ [propriedadeId]: `O talhão ${talhao.nome} foi excluído com sucesso!` });
      setTalhaoParaExclusao(null);
    } catch {
      setMensagensErro({ [propriedadeId]: "Não foi possível excluir o talhão." });
      setTalhaoParaExclusao(null);
    } finally {
      setExcluindo(false);
    }
  }

  async function importarAnalise(propriedadeId: number, talhao: TalhaoResumo, arquivo: File) {
    setLoadingImportacaoPorTalhao((loading) => ({ ...loading, [talhao.id]: true }));
    setMensagensSucesso((mensagens) => {
      const novasMensagens = { ...mensagens };
      delete novasMensagens[propriedadeId];
      return novasMensagens;
    });
    setMensagensErro((mensagens) => {
      const novasMensagens = { ...mensagens };
      delete novasMensagens[propriedadeId];
      return novasMensagens;
    });

    try {
      await analiseSoloService.importar(propriedadeId, talhao.id, arquivo);
      setMensagensSucesso({
        [propriedadeId]: `Análise de solo importada com sucesso para o talhão ${talhao.nome}.`,
      });
    } catch {
      setMensagensErro({
        [propriedadeId]: `Não foi possível importar a análise de solo do talhão ${talhao.nome}.`,
      });
    } finally {
      setLoadingImportacaoPorTalhao((loading) => ({ ...loading, [talhao.id]: false }));
    }
  }

  return (
    <div>
      <PageHeader title="Propriedades" subtitle="Gerencie as propriedades rurais acompanhadas no sistema." />
      <div className="mb-4 flex justify-end">
        <Link className="rounded-full bg-folha px-5 py-3 text-sm font-semibold text-white" to="/propriedades/nova">
          Nova propriedade
        </Link>
      </div>

      {carregando && <div className="rounded-3xl border border-mata/10 p-5 text-sm text-mata/70">Carregando propriedades...</div>}

      {!carregando && erro && <div className="rounded-3xl bg-red-50 p-5 text-sm text-red-700">{erro}</div>}

      {!carregando && !erro && items.length === 0 && (
        <div className="rounded-3xl border border-mata/10 p-5 text-sm text-mata/70">Nenhuma propriedade cadastrada.</div>
      )}

      <div className="grid gap-4">
        {items.map((item) => (
          <div key={item.id} className="rounded-3xl border border-mata/10 p-5">
            <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
              <div>
                <h3 className="font-display text-2xl text-mata">{item.nome}</h3>
                <p className="text-sm text-mata/70">
                  {item.municipioNome}
                  {item.regiaoAgricolaNome ? ` · ${item.regiaoAgricolaNome}` : ""}
                </p>
                <p className="mt-1 text-sm text-mata/70">
                  Área total: {formatarArea(item.areaTotal)} | Área cultivável: {formatarArea(item.areaCultivavel)}
                </p>
              </div>
            </div>

            <div className="mt-5 border-t border-mata/10 pt-4">
              <div className="mb-3 flex items-center justify-between gap-3">
                <h4 className="font-display text-xl text-mata">Talhões</h4>
                <Link className="rounded-full border border-terra bg-terra px-4 py-2 text-sm font-semibold text-white" to={`/propriedades/${item.id}/talhoes/novo`}>
                  Novo talhão
                </Link>
              </div>

              {mensagensSucesso[item.id] && (
                <div className="mb-3 rounded-2xl bg-green-600 px-5 py-3 text-sm font-semibold text-white">{mensagensSucesso[item.id]}</div>
              )}

              {mensagensErro[item.id] && <div className="mb-3 rounded-2xl bg-red-50 px-5 py-3 text-sm text-red-700">{mensagensErro[item.id]}</div>}

              {item.talhoes.length === 0 ? (
                <p className="rounded-2xl bg-folha/5 p-4 text-sm text-mata/70">Nenhum talhão cadastrado para esta propriedade.</p>
              ) : (
                <div className="grid gap-3">
                  {item.talhoes.map((talhao) => (
                    <TalhaoItem
                      key={talhao.id}
                      propriedadeId={item.id}
                      talhao={talhao}
                      importando={Boolean(loadingImportacaoPorTalhao[talhao.id])}
                      onImportar={importarAnalise}
                      onExcluir={setTalhaoParaExclusao}
                    />
                  ))}
                </div>
              )}
            </div>
          </div>
        ))}
      </div>

      {talhaoParaExclusao && (
        <ConfirmarExclusaoModal
          nomeTalhao={talhaoParaExclusao.talhao.nome}
          excluindo={excluindo}
          onCancelar={() => setTalhaoParaExclusao(null)}
          onConfirmar={confirmarExclusao}
        />
      )}
    </div>
  );
}

function TalhaoItem({
  propriedadeId,
  talhao,
  importando,
  onImportar,
  onExcluir,
}: {
  propriedadeId: number;
  talhao: TalhaoResumo;
  importando: boolean;
  onImportar: (propriedadeId: number, talhao: TalhaoResumo, arquivo: File) => void;
  onExcluir: (value: TalhaoParaExclusao) => void;
}) {
  const inputArquivoRef = useRef<HTMLInputElement | null>(null);

  function selecionarArquivo(event: ChangeEvent<HTMLInputElement>) {
    const arquivo = event.target.files?.[0];
    event.target.value = "";

    if (!arquivo) {
      return;
    }

    onImportar(propriedadeId, talhao, arquivo);
  }

  return (
    <div className="rounded-2xl bg-mata/5 p-4">
      <div className="flex flex-col gap-4 lg:flex-row lg:items-center lg:justify-between">
        <div>
          <h5 className="font-semibold text-mata">{talhao.nome}</h5>
          <p className="mt-1 text-sm text-mata/70">
            Área: {formatarArea(talhao.area)}
            {talhao.culturaAtual ? ` | Cultura atual: ${talhao.culturaAtual}` : ""}
          </p>
          <p className="mt-1 text-sm text-mata/70">
            Solo: {talhao.tipoSoloNome ?? "-"} | Irrigação: {talhao.tipoIrrigacaoNome ?? "-"}
          </p>
          {talhao.observacoes && <p className="mt-1 text-sm text-mata/60">{talhao.observacoes}</p>}
        </div>
        <div className="flex flex-wrap gap-2">
          <input ref={inputArquivoRef} type="file" className="hidden" accept="application/pdf,.pdf" onChange={selecionarArquivo} />
          <button
            type="button"
            className="rounded-full border border-terra px-4 py-2 text-sm font-semibold text-terra disabled:cursor-not-allowed disabled:opacity-60"
            disabled={importando}
            onClick={() => inputArquivoRef.current?.click()}
          >
            {importando ? "Importando..." : "Importar análise"}
          </button>
          <Link className="rounded-full border border-terra px-4 py-2 text-sm font-semibold text-terra" to={`/talhoes/${talhao.id}/analises-solo`}>
            Ver análise
          </Link>
          <Link className="rounded-full bg-folha px-4 py-2 text-sm font-semibold text-white" to={`/talhoes/${talhao.id}/fertilidade`}>
            Ver fertilidade
          </Link>
          <Link className="rounded-full border border-folha px-4 py-2 text-sm font-semibold text-mata" to={`/plantios/novo?talhaoId=${talhao.id}`}>
            Novo plantio
          </Link>
          <Link className="rounded-full bg-mata px-4 py-2 text-sm font-semibold text-white" to={`/talhoes/${talhao.id}/editar`}>
            Editar
          </Link>
          <button
            type="button"
            className="rounded-full bg-red-600 px-4 py-2 text-sm font-semibold text-white"
            onClick={() => onExcluir({ propriedadeId, talhao })}
          >
            Excluir
          </button>
        </div>
      </div>
    </div>
  );
}

function ConfirmarExclusaoModal({
  nomeTalhao,
  excluindo,
  onCancelar,
  onConfirmar,
}: {
  nomeTalhao: string;
  excluindo: boolean;
  onCancelar: () => void;
  onConfirmar: () => void;
}) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-mata/40 p-4">
      <div className="w-full max-w-md rounded-3xl bg-white p-6 shadow-xl">
        <p className="text-base font-semibold text-mata">Deseja realmente excluir o talhão {nomeTalhao}?</p>
        <div className="mt-6 flex justify-end gap-3">
          <button type="button" className="rounded-full border border-mata px-5 py-2 text-sm font-semibold text-mata" disabled={excluindo} onClick={onCancelar}>
            Cancelar
          </button>
          <button type="button" className="rounded-full bg-red-600 px-5 py-2 text-sm font-semibold text-white" disabled={excluindo} onClick={onConfirmar}>
            Ok
          </button>
        </div>
      </div>
    </div>
  );
}

function formatarArea(valor?: number) {
  if (valor === undefined || valor === null) {
    return "-";
  }
  return `${valor} ha`;
}
