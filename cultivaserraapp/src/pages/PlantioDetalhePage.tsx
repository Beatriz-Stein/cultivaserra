import { useCallback, useEffect, useState, type FormEvent } from "react";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { plantioService } from "../services/plantioService";
import type { Plantio, StatusPlantio, TipoOcorrenciaPlantio } from "../types/domain";
import { fotoDaCultura } from "../utils/culturas";
import {
  corDaOcorrencia,
  estiloStatusPlantio,
  formatarData,
  hojeIso,
  mensagemDeErro,
  situacaoDoPlantio,
  tiposOcorrencia,
} from "../utils/plantio";

const campo = "w-full rounded-lg border border-mata/15 bg-white px-4 py-3 text-mata outline-none transition focus:border-folha focus:ring-2 focus:ring-folha/20";
const rotulo = "mb-1.5 block text-sm font-semibold text-mata";

function Info({ titulo, valor }: { titulo: string; valor: string }) {
  return (
    <div className="rounded-lg bg-[#f3f2ee] p-4">
      <p className="text-xs font-semibold text-mata/50">{titulo}</p>
      <p className="mt-1 font-semibold text-mata">{valor}</p>
    </div>
  );
}

function FormularioOcorrencia({ plantioId, aoRegistrar }: { plantioId: number; aoRegistrar: (mensagem: string) => void }) {
  const [tipo, setTipo] = useState<TipoOcorrenciaPlantio>("OBSERVACAO");
  const [data, setData] = useState(hojeIso());
  const [descricao, setDescricao] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  async function enviar(evento: FormEvent) {
    evento.preventDefault();
    if (!descricao.trim()) {
      setErro("Descreva o que aconteceu.");
      return;
    }
    setEnviando(true);
    setErro(null);
    try {
      await plantioService.registrarOcorrencia(plantioId, { tipo, dataOcorrencia: data, descricao });
      setDescricao("");
      aoRegistrar("Registro adicionado.");
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível salvar o registro."));
    } finally {
      setEnviando(false);
    }
  }

  return (
    <form onSubmit={enviar} className="grid gap-4 rounded-lg bg-[#f3f2ee] p-4" noValidate>
      <div>
        <p className={rotulo}>O que aconteceu?</p>
        <div className="flex flex-wrap gap-2">
          {tiposOcorrencia.map((item) => (
            <button
              key={item.valor}
              type="button"
              onClick={() => setTipo(item.valor)}
              aria-pressed={tipo === item.valor}
              className={`flex items-center gap-2 rounded-full border px-3 py-2 text-sm font-semibold transition ${
                tipo === item.valor ? "border-mata bg-mata text-white" : "border-mata/15 bg-white text-mata hover:border-mata/40"
              }`}
            >
              <span className={`h-2.5 w-2.5 rounded-full ${item.cor}`} />
              {item.rotulo}
            </button>
          ))}
        </div>
      </div>
      <div className="grid gap-4 sm:grid-cols-[180px_1fr]">
        <div>
          <label className={rotulo} htmlFor="dataOcorrencia">
            Data
          </label>
          <input id="dataOcorrencia" type="date" max={hojeIso()} value={data} onChange={(e) => setData(e.target.value)} className={campo} />
        </div>
        <div>
          <label className={rotulo} htmlFor="descricaoOcorrencia">
            Descrição
          </label>
          <input
            id="descricaoOcorrencia"
            value={descricao}
            onChange={(e) => setDescricao(e.target.value)}
            placeholder="Ex.: aplicação de 200 kg de NPK 20-05-20"
            className={campo}
          />
        </div>
      </div>
      {erro && <p className="text-sm text-red-700">{erro}</p>}
      <button
        type="submit"
        disabled={enviando}
        className="justify-self-start rounded-full bg-mata px-5 py-3 text-sm font-semibold text-white transition hover:bg-folha disabled:opacity-60"
      >
        {enviando ? "Salvando..." : "Adicionar registro"}
      </button>
    </form>
  );
}

function FormularioEncerramento({
  plantio,
  aoCancelar,
  aoEncerrar,
}: {
  plantio: Plantio;
  aoCancelar: () => void;
  aoEncerrar: (atualizado: Plantio) => void;
}) {
  const [status, setStatus] = useState<StatusPlantio>("COLHIDO");
  const [data, setData] = useState(hojeIso());
  const [produtividade, setProdutividade] = useState("");
  const [observacoes, setObservacoes] = useState("");
  const [enviando, setEnviando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  async function enviar(evento: FormEvent) {
    evento.preventDefault();
    setEnviando(true);
    setErro(null);
    try {
      const atualizado = await plantioService.encerrar(plantio.id, {
        status,
        dataFim: data,
        produtividade: produtividade ? Number(produtividade.replace(",", ".")) : undefined,
        observacoes: observacoes.trim() || undefined,
      });
      aoEncerrar(atualizado);
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível registrar o encerramento."));
      setEnviando(false);
    }
  }

  return (
    <form onSubmit={enviar} className="grid gap-4 rounded-lg border-2 border-terra/30 bg-white p-6" noValidate>
      <h2 className="font-semibold text-2xl text-mata">Encerrar plantio</h2>
      <div className="grid gap-3 sm:grid-cols-2">
        {[
          { valor: "COLHIDO" as const, titulo: "Colhido", texto: "A colheita foi feita." },
          { valor: "PERDIDO" as const, titulo: "Perdido", texto: "A lavoura foi perdida (clima, praga etc.)." },
        ].map((opcao) => (
          <button
            key={opcao.valor}
            type="button"
            onClick={() => setStatus(opcao.valor)}
            aria-pressed={status === opcao.valor}
            className={`rounded-lg border-2 p-4 text-left transition ${
              status === opcao.valor ? "border-mata bg-mata text-white" : "border-mata/10 bg-[#f3f2ee] text-mata hover:border-mata/30"
            }`}
          >
            <p className="font-semibold">{opcao.titulo}</p>
            <p className={`text-sm ${status === opcao.valor ? "text-white/75" : "text-mata/60"}`}>{opcao.texto}</p>
          </button>
        ))}
      </div>
      <div className="grid gap-4 sm:grid-cols-2">
        <div>
          <label className={rotulo} htmlFor="dataFim">
            {status === "COLHIDO" ? "Data da colheita" : "Data da perda"}
          </label>
          <input id="dataFim" type="date" min={plantio.dataInicio} max={hojeIso()} value={data} onChange={(e) => setData(e.target.value)} className={campo} />
        </div>
        {status === "COLHIDO" && (
          <div>
            <label className={rotulo} htmlFor="produtividade">
              Produtividade <span className="font-normal text-mata/50">(kg/ha, opcional)</span>
            </label>
            <input id="produtividade" inputMode="decimal" value={produtividade} onChange={(e) => setProdutividade(e.target.value)} placeholder="Ex.: 1800" className={campo} />
          </div>
        )}
      </div>
      <div>
        <label className={rotulo} htmlFor="observacoesEncerramento">
          Observações <span className="font-normal text-mata/50">(opcional)</span>
        </label>
        <textarea id="observacoesEncerramento" rows={2} value={observacoes} onChange={(e) => setObservacoes(e.target.value)} className={campo} />
      </div>
      {erro && <p className="text-sm text-red-700">{erro}</p>}
      <div className="flex flex-col-reverse gap-3 sm:flex-row sm:justify-end">
        <button type="button" onClick={aoCancelar} className="rounded-full border border-mata/20 px-5 py-3 text-sm font-semibold text-mata hover:bg-neblina">
          Cancelar
        </button>
        <button type="submit" disabled={enviando} className="rounded-full bg-terra px-5 py-3 text-sm font-semibold text-white transition hover:bg-cafe disabled:opacity-60">
          {enviando ? "Salvando..." : "Confirmar encerramento"}
        </button>
      </div>
    </form>
  );
}

export function PlantioDetalhePage() {
  const { plantioId } = useParams();
  const navigate = useNavigate();
  const location = useLocation();
  const [plantio, setPlantio] = useState<Plantio | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [mensagem, setMensagem] = useState<string | null>((location.state as { mensagem?: string } | null)?.mensagem ?? null);
  const [encerrando, setEncerrando] = useState(false);

  const carregar = useCallback(() => {
    plantioService
      .buscar(Number(plantioId))
      .then((dados) => {
        setPlantio(dados);
        setErro(null);
      })
      .catch((falha) => setErro(mensagemDeErro(falha, "Não foi possível carregar o plantio.")))
      .finally(() => setCarregando(false));
  }, [plantioId]);

  useEffect(() => {
    carregar();
  }, [carregar]);

  useEffect(() => {
    if (!mensagem) return;
    const temporizador = window.setTimeout(() => setMensagem(null), 4000);
    return () => window.clearTimeout(temporizador);
  }, [mensagem]);

  async function excluirPlantio() {
    if (!plantio || !window.confirm(`Excluir o plantio de ${plantio.culturaNome}? Os registros de acompanhamento também serão apagados.`)) return;
    try {
      await plantioService.remover(plantio.id);
      navigate("/plantios");
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível excluir o plantio."));
    }
  }

  async function excluirOcorrencia(ocorrenciaId: number) {
    if (!plantio || !window.confirm("Excluir este registro?")) return;
    try {
      await plantioService.removerOcorrencia(plantio.id, ocorrenciaId);
      setMensagem("Registro excluído.");
      carregar();
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível excluir o registro."));
    }
  }

  if (carregando) {
    return <div className="h-96 animate-pulse rounded-lg bg-mata/5" />;
  }

  if (!plantio) {
    return (
      <div className="rounded-lg bg-red-50 p-6 text-sm text-red-700">
        {erro ?? "Plantio não encontrado."}
        <Link to="/plantios" className="mt-3 block font-semibold underline">
          Voltar para plantios
        </Link>
      </div>
    );
  }

  const encerrado = plantio.status === "COLHIDO" || plantio.status === "PERDIDO";

  return (
    <div className="grid gap-6">
      <nav className="text-sm text-mata/60">
        <Link to="/plantios" className="font-semibold text-terra hover:underline">
          Plantios
        </Link>{" "}
        / {plantio.culturaNome}
      </nav>

      {mensagem && <div className="rounded-lg bg-folha/15 px-5 py-3 text-sm font-semibold text-mata">{mensagem}</div>}
      {erro && <div className="rounded-lg bg-red-50 px-5 py-3 text-sm text-red-700">{erro}</div>}

      <section className="overflow-hidden rounded-lg border border-mata/10 bg-white p-6">
        {fotoDaCultura(plantio.culturaNome) && (
          <div className="relative -mx-6 -mt-6 mb-6 h-36 md:h-48">
            <img src={fotoDaCultura(plantio.culturaNome)} alt={`Foto ilustrativa de ${plantio.culturaNome}`} className="h-full w-full object-cover" />
            <div className="absolute inset-0 bg-gradient-to-t from-black/30 to-transparent" />
          </div>
        )}
        <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
          <div>
            <div className="flex flex-wrap items-center gap-3">
              <h1 className="text-xl font-semibold text-mata md:text-2xl">{plantio.culturaNome}</h1>
              <span className={`rounded-full px-3 py-1 text-xs font-semibold ${estiloStatusPlantio[plantio.status]}`}>{plantio.statusDescricao}</span>
            </div>
            <p className="mt-1 text-sm text-mata/65">
              {plantio.talhaoNome} · {plantio.propriedadeNome}
            </p>
          </div>
          <div className="flex flex-wrap gap-2">
            {!encerrado && plantio.status !== "PLANEJADO" && !encerrando && (
              <button
                type="button"
                onClick={() => setEncerrando(true)}
                className="rounded-full bg-terra px-5 py-3 text-sm font-semibold text-white transition hover:bg-cafe"
              >
                Registrar colheita
              </button>
            )}
            <Link to={`/plantios/${plantio.id}/editar`} className="rounded-full border border-mata/20 px-5 py-3 text-sm font-semibold text-mata transition hover:bg-neblina">
              Editar
            </Link>
            <button type="button" onClick={excluirPlantio} className="rounded-full px-4 py-3 text-sm font-semibold text-red-700 transition hover:bg-red-50">
              Excluir
            </button>
          </div>
        </div>

        {plantio.progresso !== undefined && plantio.progresso !== null && (
          <div className="mt-6">
            <div className="flex justify-between text-xs font-semibold text-mata/50">
              <span>Plantio · {formatarData(plantio.dataInicio)}</span>
              <span>
                {encerrado ? "Encerrado" : "Colheita"} · {formatarData(plantio.dataFim ?? plantio.dataPrevisaoColheita)}
              </span>
            </div>
            <div className="relative mt-2 h-3 overflow-hidden rounded-full bg-neblina">
              <div
                className={`h-full rounded-full transition-all duration-700 ${plantio.colheitaAtrasada ? "bg-amber-400" : plantio.status === "PERDIDO" ? "bg-red-400" : "bg-folha"}`}
                style={{ width: `${plantio.progresso}%` }}
              />
            </div>
            <p className={`mt-2 text-sm font-semibold ${plantio.colheitaAtrasada ? "text-amber-700" : "text-mata"}`}>{situacaoDoPlantio(plantio)}</p>
          </div>
        )}

        <div className="mt-6 grid gap-3 sm:grid-cols-2 lg:grid-cols-4">
          <Info titulo="Dias de lavoura" valor={plantio.diasDesdePlantio >= 0 ? `${plantio.diasDesdePlantio} dias` : "Ainda não plantado"} />
          <Info titulo="Área plantada" valor={plantio.areaPlantada ? `${String(plantio.areaPlantada).replace(".", ",")} ha` : "Não informada"} />
          <Info titulo="Registros" valor={String(plantio.totalOcorrencias)} />
          <Info
            titulo="Produtividade"
            valor={plantio.produtividade !== undefined && plantio.produtividade !== null ? `${plantio.produtividade} kg/ha` : encerrado ? "Não informada" : "Após a colheita"}
          />
        </div>

        {plantio.observacoes && <p className="mt-4 rounded-lg bg-[#f3f2ee] p-4 text-sm text-mata/75">{plantio.observacoes}</p>}
      </section>

      {encerrando && (
        <FormularioEncerramento
          plantio={plantio}
          aoCancelar={() => setEncerrando(false)}
          aoEncerrar={(atualizado) => {
            setPlantio(atualizado);
            setEncerrando(false);
            setMensagem(atualizado.status === "COLHIDO" ? "Colheita registrada!" : "Plantio encerrado.");
          }}
        />
      )}

      <section className="rounded-lg border border-mata/10 bg-white p-6">
        <h2 className="font-semibold text-2xl text-mata">Acompanhamento</h2>
        <p className="mt-1 text-sm text-mata/65">Anote adubações, irrigações, pragas e tudo que acontecer na lavoura.</p>

        <div className="mt-5">
          <FormularioOcorrencia
            plantioId={plantio.id}
            aoRegistrar={(texto) => {
              setMensagem(texto);
              carregar();
            }}
          />
        </div>

        {plantio.ocorrencias.length === 0 ? (
          <p className="mt-6 text-sm text-mata/55">Nenhum registro ainda. O primeiro aparece aqui.</p>
        ) : (
          <ol className="relative mt-6 border-l-2 border-mata/10 pl-6">
            {plantio.ocorrencias.map((ocorrencia) => (
              <li key={ocorrencia.id} className="group relative pb-6 last:pb-0">
                <span className={`absolute -left-[31px] top-1 h-3.5 w-3.5 rounded-full ring-4 ring-white ${corDaOcorrencia(ocorrencia.tipo)}`} />
                <div className="flex items-start justify-between gap-3">
                  <div>
                    <p className="text-xs font-semibold text-mata/50">
                      {formatarData(ocorrencia.dataOcorrencia)} · {ocorrencia.tipoDescricao}
                    </p>
                    <p className="mt-1 text-mata">{ocorrencia.descricao}</p>
                  </div>
                  <button
                    type="button"
                    onClick={() => excluirOcorrencia(ocorrencia.id)}
                    className="shrink-0 rounded-full px-3 py-1 text-xs font-semibold text-red-700 opacity-60 transition hover:bg-red-50 hover:opacity-100 sm:opacity-0 sm:group-hover:opacity-100"
                    aria-label={`Excluir registro de ${ocorrencia.tipoDescricao}`}
                  >
                    Excluir
                  </button>
                </div>
              </li>
            ))}
          </ol>
        )}
      </section>
    </div>
  );
}
