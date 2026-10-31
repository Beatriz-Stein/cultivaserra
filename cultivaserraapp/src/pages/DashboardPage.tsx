import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { dashboardService } from "../services/dashboardService";
import type { Dashboard, DashboardAlerta, DashboardTalhao } from "../types/domain";

const LIMITE_ALERTAS = 5;

const formatoNumero = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 1 });

function formatarNumero(valor?: number | null) {
  return valor === undefined || valor === null ? "—" : formatoNumero.format(valor);
}

function formatarData(data?: string | null) {
  if (!data) return "—";
  const [ano, mes, dia] = data.slice(0, 10).split("-");
  return `${dia}/${mes}/${ano}`;
}

function acaoDoAlerta(alerta: DashboardAlerta, dashboard: Dashboard) {
  switch (alerta.tipo) {
    case "SEM_ANALISE":
    case "ANALISE_ANTIGA":
      return { rotulo: "Registrar análise", destino: `/talhoes/${alerta.talhaoId}/analises-solo/nova` };
    case "CALAGEM":
    case "ALUMINIO": {
      const talhao = dashboard.talhoes.find((item) => item.talhaoId === alerta.talhaoId);
      return talhao?.ultimaAnaliseId
        ? { rotulo: "Ver o solo", destino: `/analises-solo/${talhao.ultimaAnaliseId}/fertilidade` }
        : { rotulo: "Ver análises", destino: `/talhoes/${alerta.talhaoId}/analises-solo` };
    }
    case "EROSAO":
      return { rotulo: "Revisar talhão", destino: `/talhoes/${alerta.talhaoId}/editar` };
    case "COLHEITA_ATRASADA":
      return { rotulo: "Registrar colheita", destino: `/plantios/${alerta.plantioId}` };
  }
}

/** Situação do solo do talhão em linguagem simples. */
function estadoDoSolo(talhao: DashboardTalhao) {
  if (talhao.situacao === "SEM_ANALISE") {
    return { rotulo: "Sem análise", classe: "bg-mata/10 text-mata/70", explicacao: "Ainda não sabemos como está a terra. Cadastre a análise de solo." };
  }
  const acido = (talhao.ph != null && talhao.ph < 5.5) || (talhao.saturacaoBases != null && talhao.saturacaoBases < 50);
  if (acido) {
    return { rotulo: "Solo ácido", classe: "bg-amber-100 text-amber-800", explicacao: "Precisa de calcário antes do próximo plantio." };
  }
  if (talhao.situacao === "ATENCAO") {
    return { rotulo: "Atenção", classe: "bg-amber-100 text-amber-800", explicacao: "Há avisos para este talhão. Veja a lista acima." };
  }
  return { rotulo: "Solo bom", classe: "bg-folha/15 text-mata", explicacao: "A terra está em boas condições para plantar." };
}

function ProximosPassos({ dashboard }: { dashboard: Dashboard }) {
  const passos = [
    { titulo: "Propriedade", feito: dashboard.totalPropriedades > 0, acao: "Cadastrar", destino: "/propriedades/nova" },
    { titulo: "Talhões", feito: dashboard.totalTalhoes > 0, acao: "Dividir em talhões", destino: "/propriedades" },
    { titulo: "Análise de solo", feito: dashboard.totalAnalises > 0, acao: "Enviar laudo", destino: "/propriedades" },
    { titulo: "O que plantar", feito: dashboard.totalPlantiosAtivos > 0, acao: "Ver sugestões", destino: "/recomendacoes" },
    { titulo: "Plantio", feito: dashboard.totalPlantiosAtivos > 0, acao: "Registrar plantio", destino: "/plantios/novo" },
  ];
  const proximo = passos.findIndex((passo) => !passo.feito);
  if (proximo === -1) return null;

  return (
    <section className="rounded-3xl border border-folha/30 bg-white/90 p-5 md:p-6">
      <div className="flex flex-col gap-1 sm:flex-row sm:items-baseline sm:justify-between">
        <h2 className="font-display text-xl text-mata">Seus próximos passos</h2>
        <p className="text-sm text-mata/60">
          {proximo} de {passos.length} concluídos
        </p>
      </div>
      <ol className="mt-4 grid gap-2 sm:grid-cols-5">
        {passos.map((passo, indice) => {
          const atual = indice === proximo;
          return (
            <li key={passo.titulo}>
              <Link
                to={passo.destino}
                className={`flex h-full flex-col gap-2 rounded-2xl border-2 p-3 transition duration-200 hover:-translate-y-0.5 ${
                  passo.feito
                    ? "border-transparent bg-folha/10 text-mata"
                    : atual
                      ? "border-folha bg-white text-mata shadow-card"
                      : "border-transparent bg-neblina/50 text-mata/50 hover:text-mata"
                }`}
              >
                <span
                  className={`flex h-7 w-7 items-center justify-center rounded-full text-xs font-semibold ${
                    passo.feito ? "bg-folha text-white" : atual ? "bg-mata text-white" : "bg-mata/10"
                  }`}
                >
                  {passo.feito ? "✓" : indice + 1}
                </span>
                <span className="text-sm font-semibold">{passo.titulo}</span>
                {atual && <span className="text-xs font-semibold text-folha">{passo.acao} →</span>}
              </Link>
            </li>
          );
        })}
      </ol>
    </section>
  );
}

function Indicador({
  titulo,
  valor,
  detalhe,
  destino,
  destaque = false,
}: {
  titulo: string;
  valor: string;
  detalhe: string;
  destino: string;
  destaque?: boolean;
}) {
  return (
    <Link
      to={destino}
      className="group rounded-3xl border border-mata/10 bg-white/90 p-5 shadow-card transition duration-300 hover:-translate-y-1 hover:border-folha/40"
    >
      <p className="text-xs font-semibold uppercase tracking-[0.2em] text-terra">{titulo}</p>
      <p className="mt-3 font-display text-4xl text-mata">{valor}</p>
      <p className={`mt-2 text-sm ${destaque ? "font-semibold text-amber-700" : "text-mata/65"}`}>{detalhe}</p>
      <p className="mt-3 text-xs font-semibold text-folha opacity-0 transition group-hover:opacity-100">Abrir →</p>
    </Link>
  );
}

function Carregando() {
  return (
    <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4" aria-busy="true" aria-label="Carregando painel">
      {[0, 1, 2, 3].map((item) => (
        <div key={item} className="h-36 animate-pulse rounded-3xl bg-mata/5" />
      ))}
      <div className="h-64 animate-pulse rounded-3xl bg-mata/5 md:col-span-2 xl:col-span-4" />
    </div>
  );
}

function PrimeirosPassos() {
  const passos = [
    { titulo: "Cadastre sua propriedade", texto: "Informe o nome e o município.", destino: "/propriedades/nova" },
    { titulo: "Divida em talhões", texto: "Cada área de plantio vira um talhão.", destino: "/propriedades" },
    { titulo: "Envie a análise de solo", texto: "Pode ser o PDF do laboratório.", destino: "/propriedades" },
  ];

  return (
    <div className="rounded-3xl border border-folha/30 bg-folha/5 p-6 md:p-8">
      <h2 className="font-display text-2xl text-mata">Vamos começar?</h2>
      <p className="mt-2 text-sm text-mata/70">Em três passos o painel passa a mostrar a situação de cada área da sua propriedade.</p>
      <ol className="mt-6 grid gap-4 md:grid-cols-3">
        {passos.map((passo, index) => (
          <li key={passo.titulo} className="rounded-2xl bg-white p-5">
            <span className="flex h-8 w-8 items-center justify-center rounded-full bg-mata text-sm font-semibold text-white">{index + 1}</span>
            <p className="mt-3 font-semibold text-mata">{passo.titulo}</p>
            <p className="mt-1 text-sm text-mata/65">{passo.texto}</p>
          </li>
        ))}
      </ol>
      <Link
        to="/propriedades/nova"
        className="mt-6 inline-flex rounded-full bg-folha px-6 py-3 text-sm font-semibold text-white transition hover:bg-mata"
      >
        Cadastrar minha propriedade
      </Link>
    </div>
  );
}

export function DashboardPage() {
  const [dashboard, setDashboard] = useState<Dashboard | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [mostrarTodosAlertas, setMostrarTodosAlertas] = useState(false);

  const carregar = useCallback(() => {
    setCarregando(true);
    setErro(null);
    dashboardService
      .obter()
      .then(setDashboard)
      .catch(() => setErro("Não foi possível carregar o painel. Verifique sua conexão e tente novamente."))
      .finally(() => setCarregando(false));
  }, []);

  useEffect(() => {
    carregar();
  }, [carregar]);

  return (
    <div>
      <PageHeader title="Painel" subtitle="Resumo das suas áreas de plantio e do que precisa da sua atenção." />

      {carregando && <Carregando />}

      {!carregando && erro && (
        <div className="flex flex-col items-start gap-3 rounded-3xl bg-red-50 p-5 text-sm text-red-700">
          {erro}
          <button type="button" onClick={carregar} className="rounded-full bg-red-700 px-4 py-2 font-semibold text-white">
            Tentar novamente
          </button>
        </div>
      )}

      {!carregando && dashboard && dashboard.totalPropriedades === 0 && <PrimeirosPassos />}

      {!carregando && dashboard && dashboard.totalPropriedades > 0 && (
        <div className="grid gap-6">
          <ProximosPassos dashboard={dashboard} />

          <div className="grid gap-4 sm:grid-cols-2 xl:grid-cols-5">
            <Indicador
              titulo="Plantios ativos"
              valor={String(dashboard.totalPlantiosAtivos)}
              detalhe={
                dashboard.proximasColheitas.length > 0
                  ? `${dashboard.proximasColheitas.length} ${dashboard.proximasColheitas.length === 1 ? "colheita" : "colheitas"} nos próximos 30 dias`
                  : "Acompanhe até a colheita"
              }
              destino="/plantios"
            />
            <Indicador
              titulo="Propriedades"
              valor={String(dashboard.totalPropriedades)}
              detalhe="Cadastradas na sua conta"
              destino="/propriedades"
            />
            <Indicador
              titulo="Talhões"
              valor={String(dashboard.totalTalhoes)}
              detalhe={dashboard.areaTotalTalhoes > 0 ? `${formatarNumero(dashboard.areaTotalTalhoes)} ha mapeados` : "Área não informada"}
              destino="/propriedades"
            />
            <Indicador
              titulo="Análises de solo"
              valor={String(dashboard.totalAnalises)}
              detalhe={
                dashboard.talhoesSemAnalise > 0
                  ? `${dashboard.talhoesSemAnalise} ${dashboard.talhoesSemAnalise === 1 ? "talhão sem análise" : "talhões sem análise"}`
                  : "Todos os talhões analisados"
              }
              destaque={dashboard.talhoesSemAnalise > 0}
              destino="/propriedades"
            />
            <Indicador
              titulo="Próxima colheita"
              valor={dashboard.proximasColheitas.length > 0 ? `${dashboard.proximasColheitas[0].diasParaColheita}d` : "—"}
              detalhe={
                dashboard.proximasColheitas.length > 0
                  ? `${dashboard.proximasColheitas[0].culturaNome} em ${formatarData(dashboard.proximasColheitas[0].dataPrevisaoColheita)}`
                  : "Nenhuma nos próximos 30 dias"
              }
              destino={dashboard.proximasColheitas.length > 0 ? `/plantios/${dashboard.proximasColheitas[0].plantioId}` : "/plantios"}
            />
          </div>

          <div className="grid gap-6 lg:grid-cols-[1.5fr_1fr]">
            <section className="rounded-3xl border border-mata/10 bg-white/90 p-6">
              <div className="flex items-center justify-between gap-3">
                <h2 className="font-display text-2xl text-mata">Precisa de atenção</h2>
                {dashboard.alertas.length > 0 && (
                  <span className="rounded-full bg-amber-100 px-3 py-1 text-xs font-semibold text-amber-800">
                    {dashboard.alertas.length} {dashboard.alertas.length === 1 ? "aviso" : "avisos"}
                  </span>
                )}
              </div>

              {dashboard.alertas.length === 0 ? (
                <div className="mt-5 flex items-center gap-3 rounded-2xl bg-folha/10 p-5 text-sm text-mata">
                  <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-folha text-white">✓</span>
                  Tudo em dia! Nenhum talhão precisa de cuidado especial agora.
                </div>
              ) : (
                <ul className="mt-5 grid gap-3">
                  {(mostrarTodosAlertas ? dashboard.alertas : dashboard.alertas.slice(0, LIMITE_ALERTAS)).map((alerta, index) => {
                    const acao = acaoDoAlerta(alerta, dashboard);
                    const alta = alerta.severidade === "ALTA";
                    return (
                      <li
                        key={`${alerta.tipo}-${alerta.talhaoId}-${index}`}
                        className={`flex flex-col gap-3 rounded-2xl border-l-4 bg-neblina/50 p-4 transition hover:bg-neblina sm:flex-row sm:items-center sm:justify-between ${
                          alta ? "border-terra" : "border-amber-400"
                        }`}
                      >
                        <div>
                          <p className="font-semibold text-mata">{alerta.titulo}</p>
                          <p className="text-xs font-semibold uppercase tracking-[0.12em] text-mata/50">
                            {alerta.talhaoNome} · {alerta.propriedadeNome}
                          </p>
                          <p className="mt-1 text-sm text-mata/70">{alerta.mensagem}</p>
                        </div>
                        <Link
                          to={acao.destino}
                          className="shrink-0 rounded-full border border-mata/20 bg-white px-4 py-2 text-center text-sm font-semibold text-mata transition hover:border-mata hover:bg-mata hover:text-white"
                        >
                          {acao.rotulo}
                        </Link>
                      </li>
                    );
                  })}
                </ul>
              )}

              {dashboard.alertas.length > LIMITE_ALERTAS && (
                <button
                  type="button"
                  onClick={() => setMostrarTodosAlertas((atual) => !atual)}
                  className="mt-4 text-sm font-semibold text-terra hover:underline"
                >
                  {mostrarTodosAlertas ? "Mostrar menos" : `Ver todos os ${dashboard.alertas.length} avisos`}
                </button>
              )}
            </section>

            <div className="grid content-start gap-6">
              <section className="rounded-3xl border border-mata/10 bg-white/90 p-6">
                <h2 className="font-display text-2xl text-mata">Próximas colheitas</h2>
                {dashboard.proximasColheitas.length === 0 ? (
                  <p className="mt-3 text-sm text-mata/65">
                    Nenhuma colheita prevista para os próximos 30 dias.{" "}
                    <Link to="/plantios/novo" className="font-semibold text-terra hover:underline">
                      Registrar plantio
                    </Link>
                  </p>
                ) : (
                  <ul className="mt-4 grid gap-2">
                    {dashboard.proximasColheitas.slice(0, 4).map((colheita) => (
                      <li key={colheita.plantioId}>
                        <Link
                          to={`/plantios/${colheita.plantioId}`}
                          className="flex items-center gap-4 rounded-2xl bg-neblina/60 px-4 py-3 transition hover:bg-neblina"
                        >
                          <span className="flex h-12 w-12 shrink-0 flex-col items-center justify-center rounded-xl bg-white text-mata">
                            <span className="font-display text-lg leading-none">{colheita.diasParaColheita}</span>
                            <span className="text-[10px] uppercase text-mata/55">{colheita.diasParaColheita === 1 ? "dia" : "dias"}</span>
                          </span>
                          <span>
                            <span className="block font-semibold text-mata">{colheita.culturaNome}</span>
                            <span className="block text-xs text-mata/60">
                              {colheita.talhaoNome} · {formatarData(colheita.dataPrevisaoColheita)}
                            </span>
                          </span>
                        </Link>
                      </li>
                    ))}
                  </ul>
                )}
              </section>

              <section className="rounded-3xl border border-mata/10 bg-white/90 p-6">
                <h2 className="font-display text-2xl text-mata">Atalhos</h2>
                <div className="mt-4 grid gap-2">
                  {[
                    { rotulo: "Registrar novo plantio", destino: "/plantios/novo" },
                    { rotulo: "Importar laudo de solo (PDF)", destino: "/propriedades" },
                    { rotulo: "Descobrir o que plantar", destino: "/recomendacoes" },
                    { rotulo: "Cadastrar nova propriedade", destino: "/propriedades/nova" },
                  ].map((atalho) => (
                    <Link
                      key={atalho.rotulo}
                      to={atalho.destino}
                      className="group flex items-center justify-between rounded-2xl bg-neblina/60 px-4 py-3 text-sm font-semibold text-mata transition hover:bg-mata hover:text-white"
                    >
                      {atalho.rotulo}
                      <span className="transition-transform group-hover:translate-x-1">→</span>
                    </Link>
                  ))}
                </div>
              </section>

              <section className="rounded-3xl bg-mata p-6 text-neblina">
                <p className="text-xs font-semibold uppercase tracking-[0.2em] text-neblina/60">Última análise de solo</p>
                {dashboard.ultimaAnalise ? (
                  <>
                    <p className="mt-3 font-display text-3xl">{formatarData(dashboard.ultimaAnalise.dataAnalise)}</p>
                    <p className="mt-1 text-sm text-neblina/75">
                      {dashboard.ultimaAnalise.talhaoNome} · {dashboard.ultimaAnalise.propriedadeNome}
                    </p>
                    <Link
                      to={`/analises-solo/${dashboard.ultimaAnalise.analiseId}/fertilidade`}
                      className="mt-4 inline-flex rounded-full bg-folha px-4 py-2 text-sm font-semibold text-white transition hover:bg-terra"
                    >
                      Ver o resultado
                    </Link>
                  </>
                ) : (
                  <p className="mt-3 text-sm text-neblina/75">Nenhuma análise registrada ainda.</p>
                )}
              </section>
            </div>
          </div>

          <section className="rounded-3xl border border-mata/10 bg-white/90 p-6">
            <h2 className="font-display text-2xl text-mata">Seus talhões</h2>
            {dashboard.talhoes.length === 0 ? (
              <p className="mt-4 text-sm text-mata/70">
                Nenhum talhão cadastrado.{" "}
                <Link to="/propriedades" className="font-semibold text-terra hover:underline">
                  Cadastre o primeiro talhão
                </Link>
                .
              </p>
            ) : (
              <div className="mt-4 grid gap-3 md:grid-cols-2 xl:grid-cols-3">
                {dashboard.talhoes.map((talhao) => {
                  const solo = estadoDoSolo(talhao);
                  return (
                    <article
                      key={talhao.talhaoId}
                      className="flex flex-col gap-3 rounded-2xl border border-mata/10 bg-white p-4 transition duration-300 hover:-translate-y-0.5 hover:border-folha/40 hover:shadow-card"
                    >
                      <div className="flex items-start justify-between gap-3">
                        <div>
                          <p className="font-semibold text-mata">{talhao.talhaoNome}</p>
                          <p className="text-xs text-mata/55">
                            {talhao.propriedadeNome}
                            {talhao.area ? ` · ${formatarNumero(talhao.area)} ha` : ""}
                          </p>
                        </div>
                        <span className={`shrink-0 rounded-full px-3 py-1 text-xs font-semibold ${solo.classe}`}>{solo.rotulo}</span>
                      </div>
                      <p className="text-sm text-mata/70">{solo.explicacao}</p>
                      {talhao.ultimaAnaliseData && <p className="text-xs text-mata/50">Análise de {formatarData(talhao.ultimaAnaliseData)}</p>}
                      <div className="mt-auto flex flex-wrap gap-2 pt-1">
                        {talhao.ultimaAnaliseId ? (
                          <Link
                            to={`/analises-solo/${talhao.ultimaAnaliseId}/fertilidade`}
                            className="rounded-full border border-mata/20 px-4 py-2 text-xs font-semibold text-mata transition hover:bg-mata hover:text-white"
                          >
                            Ver o solo
                          </Link>
                        ) : (
                          <Link
                            to={`/talhoes/${talhao.talhaoId}/analises-solo/nova`}
                            className="rounded-full border border-mata/20 px-4 py-2 text-xs font-semibold text-mata transition hover:bg-mata hover:text-white"
                          >
                            Cadastrar análise
                          </Link>
                        )}
                        <Link
                          to={`/recomendacoes?talhaoId=${talhao.talhaoId}`}
                          className="rounded-full bg-folha px-4 py-2 text-xs font-semibold text-white transition hover:bg-mata"
                        >
                          O que plantar
                        </Link>
                      </div>
                    </article>
                  );
                })}
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  );
}
