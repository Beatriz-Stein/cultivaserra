import { useCallback, useEffect, useState } from "react";
import { Link } from "react-router-dom";
import fotoLavoura from "../images/lavoura-cafe.jpg";
import { dashboardService } from "../services/dashboardService";
import { propriedadeService } from "../services/propriedadeService";
import type { Dashboard, DashboardAlerta, DashboardTalhao, Propriedade } from "../types/domain";
import { fotoDaCultura } from "../utils/culturas";
import { fotoDaPropriedade } from "../utils/propriedades";

const formatoNumero = new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 1 });
const cartao = "rounded-lg border border-black/10 bg-white";

function formatarData(data?: string | null) {
  if (!data) return "—";
  const [ano, mes, dia] = data.slice(0, 10).split("-");
  return `${dia}/${mes}/${ano}`;
}

function formatarRegiao(nome?: string) {
  if (!nome) return "";
  return nome
    .toLowerCase()
    .split("_")
    .map((parte) => parte.charAt(0).toUpperCase() + parte.slice(1))
    .join(" ");
}

function acaoDoAlerta(alerta: DashboardAlerta, dashboard: Dashboard) {
  switch (alerta.tipo) {
    case "SEM_ANALISE":
    case "ANALISE_ANTIGA":
      return { rotulo: "Cadastrar análise", destino: `/talhoes/${alerta.talhaoId}/analises-solo/nova` };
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

/** Situação do solo do talhão em linguagem simples, com a referência de bom/ruim. */
function estadoDoSolo(talhao: DashboardTalhao) {
  if (talhao.situacao === "SEM_ANALISE") {
    return { rotulo: "Sem análise", texto: "Ainda não sabemos como está a terra.", ponto: "bg-mata/30", chip: "bg-black/5 text-mata/70" };
  }
  const acido = (talhao.ph != null && talhao.ph < 5.5) || (talhao.saturacaoBases != null && talhao.saturacaoBases < 50);
  if (acido) {
    return { rotulo: "Solo ácido", texto: "Precisa de calcário antes do próximo plantio.", ponto: "bg-amber-500", chip: "bg-amber-50 text-amber-800" };
  }
  if (talhao.situacao === "ATENCAO") {
    return { rotulo: "Atenção", texto: "Solo bom, mas há avisos para este talhão.", ponto: "bg-amber-500", chip: "bg-amber-50 text-amber-800" };
  }
  return { rotulo: "Solo bom", texto: "A terra está em boas condições.", ponto: "bg-folha", chip: "bg-folha/10 text-mata" };
}

function textoDoPlantio(talhao: DashboardTalhao) {
  const dias = talhao.diasParaColheita;
  if (dias == null) return "em andamento";
  if (dias < 0) return `colheita atrasada há ${-dias} ${dias === -1 ? "dia" : "dias"}`;
  if (dias === 0) return "colheita prevista para hoje";
  if (dias > 365) return "cultura perene";
  return `colheita em ${dias} ${dias === 1 ? "dia" : "dias"}`;
}

type Foco = { titulo: string; texto: string; rotulo: string; destino: string; alerta: boolean };

/** Escolhe UMA coisa para o produtor fazer agora. */
function focoDoMomento(dashboard: Dashboard): Foco {
  const urgente = dashboard.alertas.find((a) => a.severidade === "ALTA") ?? dashboard.alertas.find((a) => a.tipo === "COLHEITA_ATRASADA");
  if (urgente) {
    const acao = acaoDoAlerta(urgente, dashboard);
    return { titulo: urgente.titulo, texto: `${urgente.talhaoNome}: ${urgente.mensagem}`, rotulo: acao.rotulo, destino: acao.destino, alerta: true };
  }
  if (dashboard.totalTalhoes === 0) {
    return { titulo: "Cadastre os talhões", texto: "Talhão é cada área de plantio da propriedade.", rotulo: "Cadastrar talhão", destino: "/propriedades", alerta: false };
  }
  const semAnalise = dashboard.talhoes.find((t) => t.situacao === "SEM_ANALISE");
  if (semAnalise) {
    return {
      titulo: `Cadastre a análise de solo do ${semAnalise.talhaoNome}`,
      texto: "Com o resultado do laboratório o sistema explica como está a terra e o que plantar.",
      rotulo: "Cadastrar análise",
      destino: `/talhoes/${semAnalise.talhaoId}/analises-solo/nova`,
      alerta: false,
    };
  }
  const livre = dashboard.talhoes.find((t) => !t.plantioAtualId);
  if (livre) {
    return {
      titulo: `${livre.talhaoNome} está sem plantio`,
      texto: "Veja quais culturas combinam com o solo e o histórico desse talhão.",
      rotulo: "Ver o que plantar",
      destino: `/recomendacoes?talhaoId=${livre.talhaoId}`,
      alerta: false,
    };
  }
  return { titulo: "Tudo em dia", texto: "Nenhum talhão precisa de cuidado especial agora.", rotulo: "Ver plantios", destino: "/plantios", alerta: false };
}

/** Um cartão por sítio, cada um com as próprias contas: quem tem dois sítios vê "Sitio" e "Sitio2" separados. */
function CartaoPropriedade({ propriedade, dashboard }: { propriedade: Propriedade; dashboard: Dashboard }) {
  const foto = fotoDaPropriedade(propriedade.foto);
  const talhoesDoSitio = dashboard.talhoes.filter((talhao) => talhao.propriedadeId === propriedade.id);
  const idsDosTalhoes = new Set(talhoesDoSitio.map((talhao) => talhao.talhaoId));
  const linhas = [
    { rotulo: "Talhões", valor: talhoesDoSitio.length },
    { rotulo: "Com plantio agora", valor: talhoesDoSitio.filter((talhao) => talhao.culturaAtual).length },
    { rotulo: "Avisos", valor: dashboard.alertas.filter((alerta) => idsDosTalhoes.has(alerta.talhaoId)).length },
  ];
  return (
    <section className={`${cartao} overflow-hidden`}>
      <img src={foto ?? fotoLavoura} alt="" className="h-16 w-full object-cover" />
      <div className="px-4 pb-4">
        {foto ? (
          <img src={foto} alt="" className="relative -mt-7 h-14 w-14 rounded-full border-2 border-white object-cover" />
        ) : (
          <span className="relative -mt-7 flex h-14 w-14 items-center justify-center rounded-full border-2 border-white bg-mata text-lg font-semibold text-white">
            {propriedade.nome.charAt(0).toUpperCase()}
          </span>
        )}
        <h2 className="mt-2 font-semibold text-mata">{propriedade.nome}</h2>
        <p className="text-xs text-mata/60">
          {propriedade.municipioNome}
          {propriedade.regiaoAgricolaNome ? ` · ${formatarRegiao(propriedade.regiaoAgricolaNome)}` : ""}
          {propriedade.areaTotal ? ` · ${formatoNumero.format(propriedade.areaTotal)} ha` : ""}
        </p>
        {!foto && (
          <Link to={`/propriedades/${propriedade.id}/editar`} className="mt-2 inline-block text-xs font-semibold text-terra hover:underline">
            Adicionar foto do sítio
          </Link>
        )}
      </div>
      <dl className="border-t border-black/10 py-2">
        {linhas.map((linha) => (
          <div key={linha.rotulo} className="flex items-center justify-between px-4 py-1.5 text-sm">
            <dt className="text-mata/60">{linha.rotulo}</dt>
            <dd className="font-semibold text-mata">{linha.valor}</dd>
          </div>
        ))}
      </dl>
      <Link to="/propriedades" className="block border-t border-black/10 px-4 py-3 text-sm font-semibold text-mata/75 hover:bg-black/5">
        Ver talhões deste sítio
      </Link>
    </section>
  );
}

/** Talhões agrupados pelo sítio, na mesma ordem dos cartões da esquerda. */
function gruposDeTalhoes(propriedades: Propriedade[], talhoes: DashboardTalhao[]) {
  const grupos = propriedades
    .map((propriedade) => ({
      id: propriedade.id,
      nome: propriedade.nome,
      talhoes: talhoes.filter((talhao) => talhao.propriedadeId === propriedade.id),
    }))
    .filter((grupo) => grupo.talhoes.length > 0);
  const conhecidos = new Set(propriedades.map((propriedade) => propriedade.id));
  const avulsos = talhoes.filter((talhao) => !conhecidos.has(talhao.propriedadeId));
  if (avulsos.length) grupos.push({ id: -1, nome: "Outros", talhoes: avulsos });
  return grupos;
}

function CartaoFoco({ foco }: { foco: Foco }) {
  return (
    <section className={`${cartao} flex flex-col gap-4 p-4 sm:flex-row sm:items-center sm:justify-between`}>
      <div className="flex gap-3">
        <span
          className={`mt-0.5 flex h-10 w-10 shrink-0 items-center justify-center rounded-full text-sm font-bold ${
            foco.alerta ? "bg-amber-100 text-amber-800" : "bg-folha/15 text-mata"
          }`}
          aria-hidden="true"
        >
          {foco.alerta ? "!" : "→"}
        </span>
        <div>
          <p className="text-xs text-mata/55">{foco.alerta ? "Precisa de atenção" : "Próximo passo"}</p>
          <h2 className="font-semibold text-mata">{foco.titulo}</h2>
          <p className="mt-0.5 text-sm text-mata/65">{foco.texto}</p>
        </div>
      </div>
      <Link to={foco.destino} className="shrink-0 rounded-full bg-mata px-5 py-2 text-center text-sm font-semibold text-white hover:bg-folha">
        {foco.rotulo}
      </Link>
    </section>
  );
}

function CartaoTalhao({ talhao }: { talhao: DashboardTalhao }) {
  const solo = estadoDoSolo(talhao);
  const botoes = [
    talhao.ultimaAnaliseId
      ? { rotulo: "Ver o solo", destino: `/analises-solo/${talhao.ultimaAnaliseId}/fertilidade` }
      : { rotulo: "Cadastrar análise", destino: `/talhoes/${talhao.talhaoId}/analises-solo/nova` },
    talhao.plantioAtualId
      ? { rotulo: "Acompanhar plantio", destino: `/plantios/${talhao.plantioAtualId}` }
      : { rotulo: "Registrar plantio", destino: `/plantios/novo?talhaoId=${talhao.talhaoId}` },
    { rotulo: "O que plantar", destino: `/recomendacoes?talhaoId=${talhao.talhaoId}` },
  ];

  return (
    <article className={cartao}>
      <header className="flex items-start gap-3 p-4">
        {fotoDaCultura(talhao.culturaAtual) ? (
          <img src={fotoDaCultura(talhao.culturaAtual)} alt="" className="h-11 w-11 shrink-0 rounded-md object-cover" />
        ) : (
          <span className="flex h-11 w-11 shrink-0 items-center justify-center rounded-md bg-folha/15 font-semibold text-mata">
            {talhao.talhaoNome.charAt(0).toUpperCase()}
          </span>
        )}
        <div className="min-w-0 flex-1">
          <h3 className="truncate font-semibold text-mata">{talhao.talhaoNome}</h3>
          <p className="truncate text-xs text-mata/55">
            {talhao.propriedadeNome}
            {talhao.area ? ` · ${formatoNumero.format(talhao.area)} ha` : ""}
          </p>
        </div>
        <span className={`inline-flex shrink-0 items-center gap-1.5 rounded-full px-2.5 py-1 text-xs font-medium ${solo.chip}`}>
          <span className={`h-1.5 w-1.5 rounded-full ${solo.ponto}`} />
          {solo.rotulo}
        </span>
      </header>

      <div className="grid gap-2 px-4 pb-4 text-sm sm:grid-cols-2">
        <div>
          <p className="text-xs text-mata/55">Plantado agora</p>
          <p className="text-mata">
            {talhao.culturaAtual ? (
              <>
                <span className="font-semibold">{talhao.culturaAtual}</span> <span className="text-mata/60">· {textoDoPlantio(talhao)}</span>
              </>
            ) : (
              <span className="text-mata/60">Nada plantado</span>
            )}
          </p>
        </div>
        <div>
          <p className="text-xs text-mata/55">Solo</p>
          <p className="text-mata/80">
            {solo.texto}
            {talhao.ultimaAnaliseData && <span className="text-mata/50"> Análise de {formatarData(talhao.ultimaAnaliseData)}.</span>}
          </p>
        </div>
      </div>

      <footer className="grid grid-cols-3 border-t border-black/10">
        {botoes.map((botao, indice) => (
          <Link
            key={botao.rotulo}
            to={botao.destino}
            className={`px-2 py-3 text-center text-sm font-semibold text-mata/70 transition hover:bg-black/5 hover:text-mata ${
              indice > 0 ? "border-l border-black/10" : ""
            }`}
          >
            {botao.rotulo}
          </Link>
        ))}
      </footer>
    </article>
  );
}

function CartaoColheitas({ dashboard }: { dashboard: Dashboard }) {
  return (
    <section className={cartao}>
      <h2 className="px-4 pt-4 font-semibold text-mata">Próximas colheitas</h2>
      {dashboard.proximasColheitas.length === 0 ? (
        <p className="px-4 pb-4 pt-1 text-sm text-mata/60">Nenhuma colheita prevista nos próximos 30 dias.</p>
      ) : (
        <ul className="py-2">
          {dashboard.proximasColheitas.slice(0, 4).map((colheita) => (
            <li key={colheita.plantioId}>
              <Link to={`/plantios/${colheita.plantioId}`} className="flex items-center gap-3 px-4 py-2 hover:bg-black/5">
                <span className="flex h-10 w-10 shrink-0 flex-col items-center justify-center rounded-md border border-black/10 text-mata">
                  <span className="text-sm font-semibold leading-none">{colheita.diasParaColheita}</span>
                  <span className="text-[10px] text-mata/55">{colheita.diasParaColheita === 1 ? "dia" : "dias"}</span>
                </span>
                <span className="min-w-0">
                  <span className="block truncate text-sm font-semibold text-mata">{colheita.culturaNome}</span>
                  <span className="block truncate text-xs text-mata/55">
                    {colheita.talhaoNome} · {formatarData(colheita.dataPrevisaoColheita)}
                  </span>
                </span>
              </Link>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}

function CartaoAvisos({ dashboard }: { dashboard: Dashboard }) {
  const [todos, setTodos] = useState(false);
  if (dashboard.alertas.length === 0) return null;
  const visiveis = todos ? dashboard.alertas : dashboard.alertas.slice(0, 3);
  return (
    <section className={cartao}>
      <h2 className="px-4 pt-4 font-semibold text-mata">Avisos</h2>
      <ul className="py-2">
        {visiveis.map((alerta, indice) => {
          const acao = acaoDoAlerta(alerta, dashboard);
          return (
            <li key={`${alerta.tipo}-${alerta.talhaoId}-${indice}`}>
              <Link to={acao.destino} className="flex gap-3 px-4 py-2 hover:bg-black/5">
                <span className={`mt-1.5 h-2 w-2 shrink-0 rounded-full ${alerta.severidade === "ALTA" ? "bg-terra" : "bg-amber-500"}`} />
                <span className="min-w-0">
                  <span className="block text-sm font-semibold text-mata">{alerta.titulo}</span>
                  <span className="block text-xs text-mata/55">
                    {alerta.talhaoNome} · {acao.rotulo}
                  </span>
                </span>
              </Link>
            </li>
          );
        })}
      </ul>
      {dashboard.alertas.length > 3 && (
        <button
          type="button"
          onClick={() => setTodos((atual) => !atual)}
          className="w-full border-t border-black/10 px-4 py-3 text-left text-sm font-semibold text-mata/75 hover:bg-black/5"
        >
          {todos ? "Mostrar menos" : `Ver todos (${dashboard.alertas.length})`}
        </button>
      )}
    </section>
  );
}

function PrimeirosPassos() {
  const passos = [
    { titulo: "Cadastre sua propriedade", texto: "O nome do sítio e o município." },
    { titulo: "Divida em talhões", texto: "Cada área de plantio vira um talhão." },
    { titulo: "Envie a análise de solo", texto: "Pode ser o PDF do laboratório." },
  ];
  return (
    <section className={`${cartao} p-6`}>
      <h1 className="text-xl font-semibold text-mata">Bem-vindo ao CultivaSerra</h1>
      <p className="mt-1 text-sm text-mata/65">Em três passos você passa a acompanhar cada área do seu sítio.</p>
      <ol className="mt-5 grid gap-3 md:grid-cols-3">
        {passos.map((passo, indice) => (
          <li key={passo.titulo} className="flex gap-3 rounded-md border border-black/10 p-4">
            <span className="flex h-7 w-7 shrink-0 items-center justify-center rounded-full bg-mata text-xs font-semibold text-white">{indice + 1}</span>
            <div>
              <p className="text-sm font-semibold text-mata">{passo.titulo}</p>
              <p className="text-xs text-mata/60">{passo.texto}</p>
            </div>
          </li>
        ))}
      </ol>
      <Link to="/propriedades/nova" className="mt-5 inline-flex rounded-full bg-mata px-5 py-2 text-sm font-semibold text-white hover:bg-folha">
        Cadastrar propriedade
      </Link>
    </section>
  );
}

export function DashboardPage() {
  const [dashboard, setDashboard] = useState<Dashboard | null>(null);
  const [propriedades, setPropriedades] = useState<Propriedade[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);

  const carregar = useCallback(() => {
    setCarregando(true);
    setErro(null);
    Promise.all([dashboardService.obter(), propriedadeService.listar()])
      .then(([dadosPainel, dadosPropriedades]) => {
        setDashboard(dadosPainel);
        setPropriedades(dadosPropriedades);
      })
      .catch(() => setErro("Não foi possível carregar o painel. Verifique sua conexão e tente novamente."))
      .finally(() => setCarregando(false));
  }, []);

  useEffect(() => {
    carregar();
  }, [carregar]);

  if (carregando) {
    return (
      <div className="grid gap-4 lg:grid-cols-[240px_minmax(0,1fr)_300px] xl:grid-cols-[280px_minmax(0,1fr)_360px]" aria-busy="true" aria-label="Carregando painel">
        <div className="h-64 animate-pulse rounded-lg bg-white" />
        <div className="grid content-start gap-3">
          <div className="h-24 animate-pulse rounded-lg bg-white" />
          <div className="h-44 animate-pulse rounded-lg bg-white" />
        </div>
        <div className="h-48 animate-pulse rounded-lg bg-white" />
      </div>
    );
  }

  if (erro || !dashboard) {
    return (
      <div className="flex flex-col items-start gap-3 rounded-lg border border-red-200 bg-red-50 p-5 text-sm text-red-700">
        {erro}
        <button type="button" onClick={carregar} className="rounded-full bg-red-700 px-4 py-2 font-semibold text-white">
          Tentar novamente
        </button>
      </div>
    );
  }

  if (dashboard.totalPropriedades === 0) {
    return <PrimeirosPassos />;
  }

  return (
    <div className="grid items-start gap-4 lg:grid-cols-[240px_minmax(0,1fr)_300px] xl:grid-cols-[280px_minmax(0,1fr)_360px]">
      <aside className={`grid gap-3 ${propriedades.length === 1 ? "lg:sticky lg:top-20" : ""}`}>
        {propriedades.map((propriedade) => (
          <CartaoPropriedade key={propriedade.id} propriedade={propriedade} dashboard={dashboard} />
        ))}
      </aside>

      <div className="grid gap-3">
        <CartaoFoco foco={focoDoMomento(dashboard)} />

        <div className="flex items-center gap-3 pt-2">
          <h2 className="text-sm font-semibold text-mata/70">Seus talhões</h2>
          <span className="h-px flex-1 bg-black/10" />
          <Link to="/propriedades" className="text-sm font-semibold text-mata/70 hover:text-mata hover:underline">
            Gerenciar
          </Link>
        </div>

        {dashboard.talhoes.length === 0 ? (
          <div className={`${cartao} p-6 text-sm text-mata/70`}>
            Nenhum talhão cadastrado ainda.{" "}
            <Link to="/propriedades" className="font-semibold text-mata underline">
              Cadastrar o primeiro
            </Link>
          </div>
        ) : (
          gruposDeTalhoes(propriedades, dashboard.talhoes).map((grupo, indice, todos) => (
            <section key={grupo.id} className="grid gap-3" aria-label={`Talhões do ${grupo.nome}`}>
              {todos.length > 1 && (
                <h3 className={`flex items-center gap-2 text-base font-semibold text-mata ${indice > 0 ? "pt-3" : ""}`}>
                  <span className="h-2 w-2 rounded-full bg-folha" aria-hidden="true" />
                  {grupo.nome}
                  <span className="text-sm font-normal text-mata/50">
                    · {grupo.talhoes.length} {grupo.talhoes.length === 1 ? "talhão" : "talhões"}
                  </span>
                </h3>
              )}
              {grupo.talhoes.map((talhao) => (
                <CartaoTalhao key={talhao.talhaoId} talhao={talhao} />
              ))}
            </section>
          ))
        )}
      </div>

      <aside className="grid gap-3 lg:sticky lg:top-20">
        <CartaoColheitas dashboard={dashboard} />
        <CartaoAvisos dashboard={dashboard} />
        <p className="px-2 text-xs leading-5 text-mata/45">
          As orientações do CultivaSerra são de apoio à decisão. Para doses de adubo e calcário, consulte um técnico agrícola.
        </p>
      </aside>
    </div>
  );
}
