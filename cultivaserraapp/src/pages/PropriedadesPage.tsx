import { ChangeEvent, useEffect, useRef, useState } from "react";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { analiseSoloService } from "../services/analiseSoloService";
import { propriedadeService } from "../services/propriedadeService";
import { talhaoService } from "../services/talhaoService";
import type { PropriedadeComTalhoes, TalhaoResumo } from "../types/domain";
import { tiposDeLaudo } from "../utils/laudo";
import { fotoDaPropriedade } from "../utils/propriedades";
import { mensagemDeErro } from "../utils/plantio";

type TalhaoParaExclusao = {
  propriedadeId: number;
  talhao: TalhaoResumo;
};

export function PropriedadesPage() {
  const navigate = useNavigate();
  const mensagemDaEdicao = (useLocation().state as { mensagem?: string } | null)?.mensagem;
  const [items, setItems] = useState<PropriedadeComTalhoes[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [talhaoParaExclusao, setTalhaoParaExclusao] = useState<TalhaoParaExclusao | null>(null);
  const [propriedadeParaExclusao, setPropriedadeParaExclusao] = useState<PropriedadeComTalhoes | null>(null);
  const [aviso, setAviso] = useState<{ tipo: "sucesso" | "erro"; texto: string } | null>(null);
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

    const timer = window.setTimeout(() => setMensagensSucesso({}), 4000);
    return () => window.clearTimeout(timer);
  }, [mensagensSucesso]);

  async function confirmarExclusaoPropriedade() {
    if (!propriedadeParaExclusao) return;
    const { id, nome } = propriedadeParaExclusao;
    setExcluindo(true);
    try {
      await propriedadeService.remover(id);
      setItems((propriedades) => propriedades.filter((propriedade) => propriedade.id !== id));
      setAviso({ tipo: "sucesso", texto: `A propriedade ${nome} foi excluída.` });
    } catch {
      setAviso({ tipo: "erro", texto: `Não foi possível excluir ${nome}. Tente de novo.` });
    } finally {
      setExcluindo(false);
      setPropriedadeParaExclusao(null);
    }
  }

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
      setMensagensSucesso({ [propriedadeId]: `O talhão ${talhao.nome} foi excluído.` });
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
      const lida = await analiseSoloService.importar(propriedadeId, talhao.id, arquivo);
      // A IA pode errar: a pessoa confere os valores lidos antes de ver o resultado.
      navigate(`/analises-solo/${lida.analiseId}/editar`, { state: { conferirLeitura: true, avisos: lida.avisos ?? [] } });
    } catch (falha) {
      setMensagensErro({
        [propriedadeId]: mensagemDeErro(falha, `Não foi possível ler o laudo do ${talhao.nome}. Envie o PDF do laboratório ou uma foto nítida do laudo.`),
      });
    } finally {
      setLoadingImportacaoPorTalhao((loading) => ({ ...loading, [talhao.id]: false }));
    }
  }

  return (
    <div className="grid gap-6">
      <div className="flex flex-col gap-4 sm:flex-row sm:items-end sm:justify-between">
        <div>
          <h1 className="text-xl font-semibold text-mata md:text-2xl">Propriedades</h1>
          <p className="mt-1 text-sm text-mata/60">Seus sítios e fazendas, com as áreas de plantio (talhões) de cada um.</p>
        </div>
        <Link
          className="inline-flex items-center justify-center rounded-full bg-mata px-5 py-3 text-sm font-semibold text-white transition hover:bg-folha"
          to="/propriedades/nova"
        >
          + Nova propriedade
        </Link>
      </div>

      {carregando && (
        <div className="grid gap-4">
          <div className="h-40 animate-pulse rounded-lg bg-white/70" />
          <div className="h-40 animate-pulse rounded-lg bg-white/70" />
        </div>
      )}

      {mensagemDaEdicao && (
        <div className="rounded-lg border border-folha/30 bg-folha/10 px-4 py-3 text-sm font-medium text-mata" role="status">
          {mensagemDaEdicao}
        </div>
      )}

      {aviso && (
        <div
          className={`rounded-lg border px-4 py-3 text-sm font-medium ${aviso.tipo === "sucesso" ? "border-folha/30 bg-folha/10 text-mata" : "border-red-200 bg-red-50 text-red-700"}`}
          role="status"
        >
          {aviso.texto}
        </div>
      )}

      {!carregando && erro && <div className="rounded-lg border border-red-200 bg-red-50 p-4 text-sm text-red-700">{erro}</div>}

      {!carregando && !erro && items.length === 0 && (
        <div className="rounded-lg border border-dashed border-mata/20 bg-white p-8 text-center">
          <p className="font-semibold text-xl text-mata">Nenhuma propriedade cadastrada</p>
          <p className="mx-auto mt-2 max-w-sm text-sm text-mata/60">Comece cadastrando seu sítio ou fazenda. Depois você divide em talhões.</p>
          <Link to="/propriedades/nova" className="mt-5 inline-flex rounded-full bg-mata px-5 py-3 text-sm font-semibold text-white hover:bg-folha">
            Cadastrar propriedade
          </Link>
        </div>
      )}

      {items.map((item) => (
        <section key={item.id} className="rounded-lg border border-mata/10 bg-white">
          <CapaPropriedade nome={item.nome} foto={item.foto} propriedadeId={item.id} />
          <header className="flex flex-col gap-3 border-b border-mata/10 p-5 sm:flex-row sm:items-center sm:justify-between">
            <div>
              <h2 className="font-semibold text-xl text-mata">{item.nome}</h2>
              <p className="mt-0.5 text-sm text-mata/60">
                {item.municipioNome}
                {item.regiaoAgricolaNome ? ` · ${formatarRegiao(item.regiaoAgricolaNome)}` : ""}
                {item.areaTotal ? ` · ${formatarArea(item.areaTotal)}` : ""}
              </p>
            </div>
            <div className="flex flex-wrap gap-2">
              <button
                type="button"
                onClick={() => setPropriedadeParaExclusao(item)}
                className="inline-flex items-center justify-center rounded-full px-4 py-2 text-sm font-semibold text-red-700 transition hover:bg-red-50"
              >
                Excluir
              </button>
              <Link
                className="inline-flex items-center justify-center rounded-full px-4 py-2 text-sm font-semibold text-mata/70 transition hover:bg-black/5 hover:text-mata"
                to={`/propriedades/${item.id}/editar`}
              >
                Editar
              </Link>
              <Link
                className="inline-flex items-center justify-center rounded-full border border-mata/15 px-4 py-2 text-sm font-semibold text-mata transition hover:border-mata/40 hover:bg-mata/5"
                to={`/propriedades/${item.id}/talhoes/novo`}
              >
                + Novo talhão
              </Link>
            </div>
          </header>

          <div className="p-5">
            {mensagensSucesso[item.id] && (
              <div className="mb-3 rounded-md border border-folha/30 bg-folha/10 px-4 py-3 text-sm font-medium text-mata">{mensagensSucesso[item.id]}</div>
            )}
            {mensagensErro[item.id] && (
              <div className="mb-3 rounded-md border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">{mensagensErro[item.id]}</div>
            )}

            {item.talhoes.length === 0 ? (
              <div className="rounded-md bg-[#f3f2ee] p-4 text-sm text-mata/70">
                Nenhum talhão ainda. Talhão é cada área de plantio da propriedade, por exemplo "Terreno de cima" ou "Baixada".
              </div>
            ) : (
              <ul className="grid gap-3">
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
              </ul>
            )}
          </div>
        </section>
      ))}

      {propriedadeParaExclusao && (
        <ConfirmarExclusaoModal
          titulo={`Excluir ${propriedadeParaExclusao.nome}?`}
          texto={textoExclusaoPropriedade(propriedadeParaExclusao.talhoes.length)}
          excluindo={excluindo}
          onCancelar={() => setPropriedadeParaExclusao(null)}
          onConfirmar={confirmarExclusaoPropriedade}
        />
      )}

      {talhaoParaExclusao && (
        <ConfirmarExclusaoModal
          titulo={`Excluir ${talhaoParaExclusao.talhao.nome}?`}
          texto="As análises de solo e os plantios deste talhão também serão apagados. Não é possível desfazer."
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
  const menuRef = useRef<HTMLDivElement | null>(null);
  const [menuAberto, setMenuAberto] = useState(false);
  const [abrirParaCima, setAbrirParaCima] = useState(false);

  useEffect(() => {
    if (!menuAberto) return;
    function fechar(evento: MouseEvent) {
      if (menuRef.current && !menuRef.current.contains(evento.target as Node)) setMenuAberto(false);
    }
    document.addEventListener("mousedown", fechar);
    return () => document.removeEventListener("mousedown", fechar);
  }, [menuAberto]);

  function selecionarArquivo(event: ChangeEvent<HTMLInputElement>) {
    const arquivo = event.target.files?.[0];
    event.target.value = "";

    if (!arquivo) {
      return;
    }

    onImportar(propriedadeId, talhao, arquivo);
  }

  const itemMenu = "flex w-full items-center rounded-lg px-3 py-2 text-left text-sm text-mata transition hover:bg-mata/5";
  const detalhes = [talhao.area ? formatarArea(talhao.area) : null, talhao.tipoSoloNome, talhao.tipoIrrigacaoNome].filter(Boolean).join(" · ");
  const plantiosAtuais = talhao.plantiosAtuais ?? [];

  return (
    <li className="flex flex-col gap-3 rounded-md border border-mata/10 p-4 transition hover:border-mata/20 hover:bg-[#f3f2ee] md:flex-row md:items-center md:justify-between">
      <div className="min-w-0">
        <div className="flex flex-wrap items-center gap-2">
          <p className="font-semibold text-mata">{talhao.nome}</p>
        </div>
        {/* O plantio em andamento precisa ficar evidente: uma etiqueta pequena com só o nome da cultura passava despercebida. */}
        {/* Um talhão pode ter mais de uma cultura ao mesmo tempo (ex.: café e banana): uma etiqueta para cada plantio. */}
        {plantiosAtuais.length > 0 ? (
          <div className="mt-1.5 flex flex-wrap items-center gap-2">
            <span className="text-sm text-mata/60">Plantado agora:</span>
            {plantiosAtuais.map((plantio) => (
              <Link
                key={plantio.id}
                to={`/plantios/${plantio.id}`}
                className="inline-flex items-center gap-1.5 rounded-full bg-folha/15 px-3 py-1 text-sm font-semibold text-mata transition hover:bg-folha/25"
              >
                <span aria-hidden="true">🌱</span>
                {plantio.culturaNome}
                <span aria-hidden="true" className="text-mata/50">›</span>
              </Link>
            ))}
          </div>
        ) : (
          <p className="mt-1 text-sm text-mata/55">Nada plantado no momento.</p>
        )}
        <p className="mt-0.5 text-sm text-mata/55">{detalhes || "Sem detalhes"}</p>
        {importando && <p className="mt-1 text-xs font-medium text-folha">Lendo o laudo, aguarde...</p>}
      </div>

      <div className="flex items-center gap-2">
        <input ref={inputArquivoRef} type="file" className="hidden" accept={tiposDeLaudo} onChange={selecionarArquivo} />
        <Link
          className="flex-1 whitespace-nowrap rounded-full border border-mata/15 px-3 py-2 text-center text-sm font-semibold text-mata transition hover:border-mata/40 hover:bg-mata/5 md:flex-none"
          to={`/talhoes/${talhao.id}/fertilidade`}
        >
          Ver solo
        </Link>
        <Link
          className="flex-1 whitespace-nowrap rounded-full bg-mata px-3 py-2 text-center text-sm font-semibold text-white transition hover:bg-folha md:flex-none"
          to={`/plantios/novo?talhaoId=${talhao.id}`}
        >
          Novo plantio
        </Link>
        <div className="relative" ref={menuRef}>
          <button
            type="button"
            onClick={(evento) => {
              // O menu tem cerca de 200 px; no celular a barra de abas do rodapé também ocupa espaço.
              const abas = document.querySelector<HTMLElement>("nav.fixed");
              const alturaAbas = abas && abas.offsetParent !== null ? abas.offsetHeight : 0;
              const espacoAbaixo = window.innerHeight - alturaAbas - evento.currentTarget.getBoundingClientRect().bottom;
              setAbrirParaCima(espacoAbaixo < 230);
              setMenuAberto((aberto) => !aberto);
            }}
            className="flex h-9 w-9 items-center justify-center rounded-full border border-mata/15 text-lg leading-none text-mata transition hover:bg-mata/5"
            aria-label={`Mais opções do ${talhao.nome}`}
            aria-expanded={menuAberto}
          >
            ⋯
          </button>
          {menuAberto && (
            <div
              className={`absolute right-0 z-30 w-60 rounded-md border border-mata/10 bg-white p-1.5 shadow-lg ${abrirParaCima ? "bottom-full mb-2" : "top-full mt-2"}`}
            >
              <button
                type="button"
                className={itemMenu}
                disabled={importando}
                onClick={() => {
                  setMenuAberto(false);
                  inputArquivoRef.current?.click();
                }}
              >
                {importando ? "Lendo laudo..." : "Enviar laudo de solo (PDF ou foto)"}
              </button>
              <Link className={itemMenu} to={`/talhoes/${talhao.id}/analises-solo`}>
                Análises de solo
              </Link>
              <Link className={itemMenu} to={`/recomendacoes?talhaoId=${talhao.id}`}>
                O que plantar aqui
              </Link>
              <Link className={itemMenu} to={`/talhoes/${talhao.id}/editar`}>
                Editar talhão
              </Link>
              <button
                type="button"
                className={`${itemMenu} text-red-700 hover:bg-red-50`}
                onClick={() => {
                  setMenuAberto(false);
                  onExcluir({ propriedadeId, talhao });
                }}
              >
                Excluir talhão
              </button>
            </div>
          )}
        </div>
      </div>
    </li>
  );
}

function textoExclusaoPropriedade(quantidadeTalhoes: number) {
  if (quantidadeTalhoes === 0) return "A propriedade será apagada. Não é possível desfazer.";
  const talhoes = quantidadeTalhoes === 1 ? "O talhão" : `Os ${quantidadeTalhoes} talhões`;
  return `${talhoes} desta propriedade, com as análises de solo e os plantios, também serão apagados. Não é possível desfazer.`;
}

function ConfirmarExclusaoModal({
  titulo,
  texto,
  excluindo,
  onCancelar,
  onConfirmar,
}: {
  titulo: string;
  texto: string;
  excluindo: boolean;
  onCancelar: () => void;
  onConfirmar: () => void;
}) {
  return (
    <div className="fixed inset-0 z-50 flex items-end justify-center bg-mata/40 p-4 sm:items-center" role="dialog" aria-modal="true">
      <div className="w-full max-w-md rounded-lg bg-white p-6 shadow-xl">
        <p className="font-semibold text-xl text-mata">{titulo}</p>
        <p className="mt-2 text-sm text-mata/65">{texto}</p>
        <div className="mt-6 flex flex-col-reverse gap-2 sm:flex-row sm:justify-end">
          <button
            type="button"
            className="rounded-full border border-mata/15 px-5 py-2.5 text-sm font-semibold text-mata hover:bg-mata/5"
            disabled={excluindo}
            onClick={onCancelar}
          >
            Cancelar
          </button>
          <button
            type="button"
            className="rounded-full bg-red-600 px-5 py-2.5 text-sm font-semibold text-white hover:bg-red-700 disabled:opacity-60"
            disabled={excluindo}
            onClick={onConfirmar}
          >
            {excluindo ? "Excluindo..." : "Excluir"}
          </button>
        </div>
      </div>
    </div>
  );
}

/** Faixa com a foto da propriedade; sem foto, convida a escolher uma em vez de mostrar só a letra. */
function CapaPropriedade({ nome, foto, propriedadeId }: { nome: string; foto?: string | null; propriedadeId: number }) {
  const imagem = fotoDaPropriedade(foto);
  if (imagem) {
    return <img src={imagem} alt={`Foto de ${nome}`} className="h-32 w-full rounded-t-lg object-cover md:h-40" />;
  }
  return (
    <Link
      to={`/propriedades/${propriedadeId}/editar`}
      className="flex h-20 items-center justify-center gap-2 rounded-t-lg bg-[#f3f2ee] text-sm font-semibold text-mata/60 transition hover:bg-folha/10 hover:text-mata"
    >
      <svg className="h-5 w-5" viewBox="0 0 24 24" fill="none" aria-hidden="true">
        <path d="M4 8h3l2-3h6l2 3h3v11H4V8Zm8 9a4 4 0 1 0 0-8 4 4 0 0 0 0 8Z" stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
      Adicionar uma foto da propriedade
    </Link>
  );
}

function formatarArea(valor?: number) {
  if (valor === undefined || valor === null) {
    return "-";
  }
  return `${String(valor).replace(".", ",")} ha`;
}

function formatarRegiao(nome: string) {
  return nome
    .toLowerCase()
    .split("_")
    .map((parte) => parte.charAt(0).toUpperCase() + parte.slice(1))
    .join(" ");
}
