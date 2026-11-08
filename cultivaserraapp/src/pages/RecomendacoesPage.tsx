import { useEffect, useState } from "react";
import { Link, useSearchParams } from "react-router-dom";
import { propriedadeService } from "../services/propriedadeService";
import { sugestaoPlantioService } from "../services/sugestaoPlantioService";
import { usuarioService } from "../services/usuarioService";
import type { GrupoSugestao, PropriedadeComTalhoes, SugestaoCultura, SugestaoPlantio } from "../types/domain";
import { fotoDaCultura } from "../utils/culturas";
import { formatarData, mensagemDeErro } from "../utils/plantio";

const estiloNivel: Record<SugestaoCultura["nivel"], { chip: string; barra: string }> = {
  "Muito indicada": { chip: "bg-folha text-white", barra: "bg-folha" },
  Indicada: { chip: "bg-[#e3eed6] text-mata", barra: "bg-folha/70" },
  "Possível com cuidados": { chip: "bg-amber-100 text-amber-800", barra: "bg-amber-400" },
  "Não indicada agora": { chip: "bg-red-100 text-red-700", barra: "bg-red-400" },
};

function descreverCiclo(dias?: number) {
  if (!dias) return null;
  if (dias >= 365) return "Cultura perene (vários anos)";
  const meses = Math.round(dias / 30);
  return meses <= 1 ? `Colheita em cerca de ${dias} dias` : `Colheita em cerca de ${meses} meses`;
}

function CartaoSugestao({ sugestao, posicao, talhaoId, destaque }: { sugestao: SugestaoCultura; posicao: number; talhaoId: number; destaque: boolean }) {
  const estilo = estiloNivel[sugestao.nivel];
  const ciclo = descreverCiclo(sugestao.cicloDias);
  const recomendavel = sugestao.nivel !== "Não indicada agora";
  const foto = fotoDaCultura(sugestao.culturaNome);
  return (
    <article
      className={`group flex flex-col overflow-hidden rounded-lg border bg-white transition duration-300 ${
        destaque ? "border-folha/40" : "border-mata/10"
      }`}
    >
      <div className="relative flex min-h-[132px] flex-col justify-between gap-3 overflow-hidden bg-mata p-5">
        {foto && (
          <>
            <img
              src={foto}
              alt=""
              loading="lazy"
              className={`absolute inset-0 h-full w-full object-cover transition-transform duration-700 group-hover:scale-105 ${recomendavel ? "" : "grayscale-[60%]"}`}
            />
            <div className="absolute inset-0 bg-gradient-to-t from-black/75 via-black/30 to-black/10" />
          </>
        )}
        <div className="relative flex items-start justify-between gap-3">
          <span
            className={`flex h-9 w-9 shrink-0 items-center justify-center rounded-full font-semibold text-lg ${destaque ? "bg-white text-mata" : "bg-black/35 text-white backdrop-blur"}`}
          >
            {posicao}
          </span>
          <span className={`shrink-0 rounded-full px-3 py-1 text-xs font-semibold ${estilo.chip}`}>{sugestao.nivel}</span>
        </div>
        <div className="relative">
          <h3 className="font-semibold text-xl text-white">{sugestao.culturaNome}</h3>
          {ciclo && <p className="text-xs text-white/80">{ciclo}</p>}
        </div>
      </div>

      <div className="flex flex-1 flex-col p-5">
      <div>
        <div className="flex justify-between text-xs text-mata/55">
          <span>Compatibilidade com o talhão</span>
          <span className="font-semibold text-mata">{sugestao.pontuacao}%</span>
        </div>
        <div className="mt-1.5 h-2 overflow-hidden rounded-full bg-neblina">
          <div className={`h-full rounded-full transition-all duration-700 ${estilo.barra}`} style={{ width: `${sugestao.pontuacao}%` }} />
        </div>
      </div>

      {sugestao.pontosPositivos.length > 0 && (
        <ul className="mt-4 grid gap-1.5 text-sm text-mata/80">
          {sugestao.pontosPositivos.map((texto) => (
            <li key={texto} className="flex gap-2">
              <span className="text-folha">✓</span>
              {texto}
            </li>
          ))}
        </ul>
      )}
      {sugestao.cuidados.length > 0 && (
        <ul className="mt-3 grid gap-1.5 text-sm text-mata/80">
          {sugestao.cuidados.map((texto) => (
            <li key={texto} className="flex gap-2">
              <span className="text-amber-600">!</span>
              {texto}
            </li>
          ))}
        </ul>
      )}

      {recomendavel && (
        <Link
          to={`/plantios/novo?talhaoId=${talhaoId}&culturaId=${sugestao.culturaId}`}
          className={`mt-5 self-start rounded-full px-5 py-2.5 text-sm font-semibold transition ${
            destaque ? "bg-folha text-white hover:bg-mata" : "border border-mata/20 text-mata hover:bg-neblina"
          }`}
        >
          Planejar este plantio →
        </Link>
      )}
      </div>
    </article>
  );
}

function Contexto({ dados }: { dados: SugestaoPlantio }) {
  const soloAcido = dados.situacaoSolo.toLowerCase().includes("ácido");
  const semAnalise = dados.situacaoSolo.toLowerCase().includes("sem análise");
  const itens = [
    { rotulo: "Município", valor: dados.municipioNome ?? "—" },
    { rotulo: "Irrigação", valor: dados.irrigacao ?? "Não informada" },
    { rotulo: "Plantado antes", valor: dados.ultimaCultura ?? "Nada registrado" },
  ];
  return (
    <div className="grid grid-cols-2 gap-3 lg:grid-cols-4">
      <div className={`col-span-2 rounded-lg border p-4 lg:col-span-1 ${semAnalise ? "border-mata/10 bg-white" : soloAcido ? "border-amber-200 bg-amber-50" : "border-folha/30 bg-[#f1f6ea]"}`}>
        <p className="text-xs font-semibold text-mata/50">Solo</p>
        <p className={`mt-1 font-semibold ${soloAcido ? "text-amber-800" : "text-mata"}`}>{dados.situacaoSolo}</p>
        {dados.dataAnalise && <p className="text-xs text-mata/55">Análise de {formatarData(dados.dataAnalise)}</p>}
      </div>
      {itens.map((item) => (
        <div key={item.rotulo} className="rounded-lg border border-mata/10 bg-white p-4">
          <p className="text-xs font-semibold text-mata/50">{item.rotulo}</p>
          <p className="mt-1 font-semibold text-mata">{item.valor}</p>
        </div>
      ))}
    </div>
  );
}

/**
 * "O que você planta ou consegue plantar?": a pessoa marca as culturas que tem como plantar (muda, mercado, costume).
 * A escolha fica salva na conta e vale para todos os talhões. Com a lista marcada, ela fica recolhida numa linha.
 */
function MinhasCulturas({
  culturas,
  marcadas,
  aberta,
  salvando,
  onAlternar,
  onAbrir,
  onFechar,
}: {
  culturas: SugestaoCultura[];
  marcadas: Set<number>;
  aberta: boolean;
  salvando: boolean;
  onAlternar: (culturaId: number) => void;
  onAbrir: () => void;
  onFechar: () => void;
}) {
  const ordenadas = [...culturas].sort((a, b) => a.culturaNome.localeCompare(b.culturaNome, "pt-BR"));
  const nomesMarcados = ordenadas.filter((c) => marcadas.has(c.culturaId)).map((c) => c.culturaNome);

  if (!aberta) {
    return (
      <div className="flex flex-col gap-3 rounded-lg border border-mata/10 bg-white p-4 sm:flex-row sm:items-center sm:justify-between">
        <p className="text-sm text-mata/75">
          <strong className="text-mata">Você planta:</strong> {nomesMarcados.join(", ")}
        </p>
        <button type="button" onClick={onAbrir} className="self-start rounded-full border border-mata/20 px-4 py-2 text-sm font-semibold text-mata hover:bg-neblina">
          Mudar
        </button>
      </div>
    );
  }

  return (
    <div className="rounded-lg border border-mata/10 bg-white p-5">
      <p className="text-sm text-mata/70">
        Toque nas culturas que você planta ou tem como plantar (tem muda, sabe cuidar e tem para quem vender). Assim as sugestões
        mostram primeiro o que serve para você.
      </p>
      <div className="mt-4 flex flex-wrap gap-2" role="group" aria-label="Culturas que você planta">
        {ordenadas.map((cultura) => {
          const marcada = marcadas.has(cultura.culturaId);
          const foto = fotoDaCultura(cultura.culturaNome);
          return (
            <button
              key={cultura.culturaId}
              type="button"
              aria-pressed={marcada}
              onClick={() => onAlternar(cultura.culturaId)}
              className={`flex items-center gap-2 rounded-full border-2 py-1.5 pl-1.5 pr-4 text-sm font-semibold transition ${
                marcada ? "border-mata bg-mata text-white" : "border-mata/15 bg-white text-mata hover:border-mata/40"
              }`}
            >
              {foto ? (
                <img src={foto} alt="" className="h-8 w-8 rounded-full object-cover" />
              ) : (
                <span className={`flex h-8 w-8 items-center justify-center rounded-full ${marcada ? "bg-white/20" : "bg-neblina"}`}>🌱</span>
              )}
              {marcada && <span aria-hidden="true">✓</span>}
              {cultura.culturaNome}
            </button>
          );
        })}
      </div>
      <div className="mt-4 flex items-center gap-3">
        {marcadas.size > 0 && (
          <button type="button" onClick={onFechar} className="rounded-full bg-mata px-5 py-2.5 text-sm font-semibold text-white hover:bg-folha">
            Pronto
          </button>
        )}
        <span className="text-xs text-mata/55">{salvando ? "Salvando..." : marcadas.size > 0 ? "Salvo na sua conta." : "Nenhuma marcada ainda."}</span>
      </div>
    </div>
  );
}

/**
 * As melhores culturas de uma lista (as que a pessoa planta primeiro), com "ver outras" e as que combinam mas não
 * foram marcadas. Repete uma vez por cultura em andamento no talhão.
 */
function BlocoSugestoes({
  titulo,
  sugestoes,
  marcadas,
  talhaoId,
}: {
  titulo: string;
  sugestoes: SugestaoCultura[];
  marcadas: Set<number>;
  talhaoId: number;
}) {
  const [mostrarTodas, setMostrarTodas] = useState(false);
  const filtrar = marcadas.size > 0;
  const candidatas = filtrar ? sugestoes.filter((s) => marcadas.has(s.culturaId)) : sugestoes;
  const melhores = candidatas.slice(0, 3);
  const demais = candidatas.slice(3);
  const nenhumaVaiBem = filtrar && melhores.length > 0 && melhores[0].nivel === "Não indicada agora";
  const outrasQueCombinam = filtrar
    ? sugestoes.filter((s) => !marcadas.has(s.culturaId) && (s.nivel === "Muito indicada" || s.nivel === "Indicada")).slice(0, 3)
    : [];

  return (
    <>
      <section className="grid gap-4">
        <p className="text-sm font-semibold text-mata">{titulo}</p>
        {nenhumaVaiBem && (
          <p className="rounded-lg bg-amber-50 px-4 py-3 text-sm text-amber-900">
            Nenhuma das culturas que você marcou vai bem aqui agora. A mais próxima é <strong>{melhores[0].culturaNome}</strong>:
            veja abaixo os cuidados para ela dar certo{outrasQueCombinam.length > 0 ? ", ou conheça outras opções mais adiante" : ""}.
          </p>
        )}
        <div className="grid gap-4 lg:grid-cols-3">
          {melhores.map((item, indice) => (
            <CartaoSugestao key={item.culturaId} sugestao={item} posicao={indice + 1} talhaoId={talhaoId} destaque={indice === 0} />
          ))}
        </div>

        {demais.length > 0 && (
          <>
            <button
              type="button"
              onClick={() => setMostrarTodas((atual) => !atual)}
              className="self-start text-sm font-semibold text-terra hover:underline"
            >
              {mostrarTodas ? "Esconder" : filtrar ? `Ver as outras ${demais.length} que você planta` : `Ver outras ${demais.length} opções`}
            </button>
            {mostrarTodas && (
              <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
                {demais.map((item, indice) => (
                  <CartaoSugestao key={item.culturaId} sugestao={item} posicao={indice + 4} talhaoId={talhaoId} destaque={false} />
                ))}
              </div>
            )}
          </>
        )}
      </section>

      {outrasQueCombinam.length > 0 && (
        <section className="grid gap-4">
          <div>
            <p className="text-sm font-semibold text-mata">Outras que combinam</p>
            <p className="mt-1 text-sm text-mata/60">Você não marcou estas, mas elas vão bem aqui. Se conseguir muda e tiver para quem vender, vale conhecer.</p>
          </div>
          <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-3">
            {outrasQueCombinam.map((item, indice) => (
              <CartaoSugestao key={item.culturaId} sugestao={item} posicao={indice + 1} talhaoId={talhaoId} destaque={false} />
            ))}
          </div>
        </section>
      )}
    </>
  );
}

export function RecomendacoesPage() {
  const [parametros, setParametros] = useSearchParams();
  const [propriedades, setPropriedades] = useState<PropriedadeComTalhoes[]>([]);
  const [carregandoTalhoes, setCarregandoTalhoes] = useState(true);
  const [sugestao, setSugestao] = useState<SugestaoPlantio | null>(null);
  const [carregando, setCarregando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);
  const [marcadas, setMarcadas] = useState<Set<number>>(new Set());
  const [listaAberta, setListaAberta] = useState(true);
  const [salvandoCulturas, setSalvandoCulturas] = useState(false);
  // Talhão com mais de uma plantação: qual delas a pessoa escolheu analisar (a primeira, se nenhuma).
  const [culturaEscolhida, setCulturaEscolhida] = useState<string | null>(null);

  const talhaoSelecionado = parametros.get("talhaoId");

  useEffect(() => {
    usuarioService
      .culturasQuePlanto()
      .then((ids) => {
        setMarcadas(new Set(ids));
        setListaAberta(ids.length === 0);
      })
      .catch(() => undefined); // sem a lista, a tela funciona como antes (todas as culturas)
  }, []);

  function alternarCultura(culturaId: number) {
    const nova = new Set(marcadas);
    if (nova.has(culturaId)) nova.delete(culturaId);
    else nova.add(culturaId);
    setMarcadas(nova);
    setSalvandoCulturas(true);
    usuarioService
      .salvarCulturasQuePlanto([...nova])
      .catch(() => setErro("Não foi possível salvar as culturas que você planta. Tente de novo."))
      .finally(() => setSalvandoCulturas(false));
  }

  useEffect(() => {
    propriedadeService
      .listarMinhasComTalhoes()
      .then((dados) => {
        setPropriedades(dados);
        const todos = dados.flatMap((propriedade) => propriedade.talhoes);
        if (!talhaoSelecionado && todos.length === 1) {
          setParametros({ talhaoId: String(todos[0].id) }, { replace: true });
        }
      })
      .catch(() => setErro("Não foi possível carregar seus talhões."))
      .finally(() => setCarregandoTalhoes(false));
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    if (!talhaoSelecionado) {
      setSugestao(null);
      return;
    }
    setCarregando(true);
    setErro(null);
    setCulturaEscolhida(null);
    sugestaoPlantioService
      .sugerir(Number(talhaoSelecionado))
      .then(setSugestao)
      .catch((falha) => setErro(mensagemDeErro(falha, "Não foi possível gerar as sugestões para este talhão.")))
      .finally(() => setCarregando(false));
  }, [talhaoSelecionado]);

  const totalTalhoes = propriedades.reduce((total, propriedade) => total + propriedade.talhoes.length, 0);
  // Com culturas marcadas, as sugestões são entre elas (já vêm da mais para a menos indicada); as outras culturas
  // aparecem à parte, só as bem indicadas. Sem nada marcado, a tela mostra todas, como antes.
  const todas = sugestao?.sugestoes ?? [];
  const filtrar = marcadas.size > 0;
  // Talhão com café e banana juntos: um bloco de "o que plantar depois" para cada cultura.
  const grupos: GrupoSugestao[] = sugestao?.porCultura?.length
    ? sugestao.porCultura
    : [{ culturaAnterior: "", emAndamento: false, sugestoes: todas }];
  const grupoAtual = grupos.find((grupo) => grupo.culturaAnterior === culturaEscolhida) ?? grupos[0];

  return (
    <div className="grid gap-8">
      <div>
        <h1 className="text-xl font-semibold text-mata md:text-2xl">O que plantar?</h1>
        <p className="mt-2 max-w-2xl text-mata/70">
          Escolha um talhão. O sistema compara a acidez do solo com o que cada cultura pede e o que já foi plantado ali para indicar as culturas mais adequadas.
        </p>
      </div>

      <section>
        <p className="mb-3 text-sm font-semibold text-mata">1. Escolha o talhão</p>
        {carregandoTalhoes && <div className="h-28 animate-pulse rounded-lg bg-mata/5" />}

        {!carregandoTalhoes && totalTalhoes === 0 && (
          <div className="rounded-lg border border-dashed border-mata/20 bg-white/80 p-6 text-sm text-mata/70">
            Você ainda não tem talhões cadastrados.{" "}
            <Link to="/propriedades" className="font-semibold text-terra hover:underline">
              Cadastre uma propriedade e seus talhões
            </Link>{" "}
            para receber sugestões.
          </div>
        )}

        <div className="grid gap-5">
          {propriedades
            .filter((propriedade) => propriedade.talhoes.length > 0)
            .map((propriedade) => (
              <div key={propriedade.id}>
                <p className="mb-2 text-xs font-semibold text-mata/50">{propriedade.nome}</p>
                <div className="grid gap-3 sm:grid-cols-2 lg:grid-cols-3 xl:grid-cols-4">
                  {propriedade.talhoes.map((talhao) => {
                    const ativo = String(talhao.id) === talhaoSelecionado;
                    return (
                      <button
                        key={talhao.id}
                        type="button"
                        onClick={() => setParametros({ talhaoId: String(talhao.id) })}
                        aria-pressed={ativo}
                        className={`rounded-lg border-2 p-4 text-left transition duration-200 ${
                          ativo ? "border-mata bg-mata text-white" : "border-mata/10 bg-white text-mata hover:border-folha/50"
                        }`}
                      >
                        <p className="font-semibold">{talhao.nome}</p>
                        <p className={`text-xs ${ativo ? "text-white/70" : "text-mata/55"}`}>
                          {talhao.area ? `${String(talhao.area).replace(".", ",")} ha` : "Área não informada"}
                          {talhao.plantiosAtuais && talhao.plantiosAtuais.length > 0
                            ? ` · com ${talhao.plantiosAtuais.map((p) => p.culturaNome).join(", ")}`
                            : talhao.culturaAtual
                              ? ` · com ${talhao.culturaAtual}`
                              : ""}
                        </p>
                      </button>
                    );
                  })}
                </div>
              </div>
            ))}
        </div>
      </section>

      {erro && <div className="rounded-lg bg-red-50 p-5 text-sm text-red-700">{erro}</div>}

      {carregando && (
        <div className="grid gap-4 md:grid-cols-3">
          {[0, 1, 2].map((item) => (
            <div key={item} className="h-64 animate-pulse rounded-lg bg-mata/5" />
          ))}
        </div>
      )}

      {!carregando && sugestao && (
        <>
          <section className="grid gap-4">
            <p className="text-sm font-semibold text-mata">
              2. Conheça o talhão <span className="font-normal text-mata/60">— {sugestao.talhaoNome}, {sugestao.propriedadeNome}</span>
            </p>
            <Contexto dados={sugestao} />
            {sugestao.culturaEmAndamento && (
              <p className="rounded-lg bg-sky-50 px-4 py-3 text-sm text-sky-900">
                Este talhão está com <strong>{sugestao.culturaEmAndamento}</strong> em andamento.{" "}
                {grupos.length > 1 ? "Escolha abaixo qual plantação quer analisar." : "As sugestões abaixo são para o próximo plantio."}
              </p>
            )}
          </section>

          {sugestao.preparoSolo.length > 0 && (
            <section className="rounded-lg border border-amber-200 bg-amber-50 p-5">
              <p className="font-semibold text-amber-900">Antes de plantar</p>
              <ul className="mt-2 grid gap-1.5 text-sm text-amber-900/90">
                {sugestao.preparoSolo.map((passo) => (
                  <li key={passo} className="flex gap-2">
                    <span>•</span>
                    {passo}
                  </li>
                ))}
              </ul>
              {sugestao.dataAnalise && (
                <Link to={`/talhoes/${sugestao.talhaoId}/fertilidade`} className="mt-3 inline-block text-sm font-semibold text-amber-900 underline">
                  Ver o resultado completo do solo
                </Link>
              )}
            </section>
          )}

          <section className="grid gap-3">
            <p className="text-sm font-semibold text-mata">3. O que você planta ou consegue plantar?</p>
            <MinhasCulturas
              culturas={todas}
              marcadas={marcadas}
              aberta={listaAberta}
              salvando={salvandoCulturas}
              onAlternar={alternarCultura}
              onAbrir={() => setListaAberta(true)}
              onFechar={() => setListaAberta(false)}
            />
          </section>

          {grupos.length > 1 && (
            <section className="grid gap-3">
              <p className="text-sm font-semibold text-mata">4. Qual plantação você quer analisar?</p>
              <div className="flex flex-wrap gap-2" role="group" aria-label="Plantação para analisar">
                {grupos.map((grupo) => {
                  const ativo = grupo.culturaAnterior === grupoAtual.culturaAnterior;
                  const foto = fotoDaCultura(grupo.culturaAnterior);
                  return (
                    <button
                      key={grupo.culturaAnterior}
                      type="button"
                      aria-pressed={ativo}
                      onClick={() => setCulturaEscolhida(grupo.culturaAnterior)}
                      className={`flex items-center gap-2 rounded-full border-2 py-1.5 pl-1.5 pr-4 text-sm font-semibold transition ${
                        ativo ? "border-mata bg-mata text-white" : "border-mata/15 bg-white text-mata hover:border-mata/40"
                      }`}
                    >
                      {foto ? (
                        <img src={foto} alt="" className="h-8 w-8 rounded-full object-cover" />
                      ) : (
                        <span className={`flex h-8 w-8 items-center justify-center rounded-full ${ativo ? "bg-white/20" : "bg-neblina"}`}>🌱</span>
                      )}
                      {grupo.culturaAnterior}
                    </button>
                  );
                })}
              </div>
            </section>
          )}

          <BlocoSugestoes
            key={`${sugestao.talhaoId}-${grupoAtual.culturaAnterior}`}
            titulo={
              grupos.length > 1
                ? `5. O que plantar depois de: ${grupoAtual.culturaAnterior}`
                : filtrar
                  ? "4. Das culturas que você planta, as melhores para este talhão"
                  : "4. Melhores opções para este talhão"
            }
            sugestoes={grupoAtual.sugestoes}
            marcadas={marcadas}
            talhaoId={sugestao.talhaoId}
          />

          <p className="text-xs text-mata/55">
            Sugestões de apoio à decisão, baseadas em regras agronômicas gerais. Para doses de adubo e escolha de variedades, consulte um técnico agrícola.
          </p>
        </>
      )}
    </div>
  );
}
