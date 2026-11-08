import { useEffect, useRef, useState, type ChangeEvent } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate, useParams } from "react-router-dom";
import { Aviso, Campo, Migalhas, Secao, classeBotaoPrimario, classeBotaoSecundario, classeCampo } from "../components/Formulario";
import { analiseSoloService } from "../services/analiseSoloService";
import { culturaService } from "../services/culturaService";
import { plantioService } from "../services/plantioService";
import { talhaoOpcaoService, type OpcaoSelect } from "../services/talhaoOpcaoService";
import { talhaoService } from "../services/talhaoService";
import type { Cultura, Talhao } from "../types/domain";
import { tiposDeLaudo } from "../utils/laudo";
import { comVirgula, hojeIso, mensagemDeErro } from "../utils/plantio";

const optionalNumber = z.preprocess((value) => {
  if (value === "" || value === null || value === undefined) {
    return undefined;
  }
  if (typeof value === "string") {
    return value.replace(",", ".");
  }
  return value;
}, z.coerce.number({ invalid_type_error: "Use apenas números. Ex.: 2,5" }).positive("Informe um valor maior que zero.").optional());

const schema = z.object({
  nome: z.string().trim().min(2, "Dê um nome ao talhão. Ex.: Talhão do café."),
  area: optionalNumber,
  observacoes: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

/**
 * Perguntas simples no lugar de declividade (%) e risco de erosão: o produtor sabe dizer se a área é
 * plana ou morro, e o sistema traduz para os valores usados nos avisos de erosão e nas sugestões.
 */
const terrenos = [
  { valor: "PLANO", titulo: "Plano", texto: "Quase sem subida", declividade: 3, risco: "BAIXO", icone: "M3 17h18" },
  { valor: "INCLINADO", titulo: "Um pouco inclinado", texto: "Subida leve", declividade: 12, risco: "MEDIO", icone: "M3 18 21 11" },
  { valor: "MORRO", titulo: "Morro forte", texto: "Ladeira, encosta", declividade: 30, risco: "ALTO", icone: "M3 19 21 5" },
] as const;

type Terreno = (typeof terrenos)[number]["valor"];

/**
 * Nomes prontos para escolher na lista: o produtor costuma chamar a área pelo que planta nela. Seguem as culturas que o sistema
 * conhece (as mesmas das sugestões e do Manual do Incaper). Continua dando para digitar qualquer nome.
 */
const nomesSugeridos = [
  "Talhão do café",
  "Bananal",
  "Horta",
  "Roça de milho",
  "Roça de feijão",
  "Tomate",
  "Gengibre",
  "Inhame",
  "Aipim",
  "Pimenta-do-reino",
  "Canavial",
  "Pasto",
  "Pomar",
  "Adubação verde",
];

const OUTRO_NOME = "__outro__";

/** Textos do dia a dia para cada tipo de irrigação cadastrado no sistema (casados pelo nome). */
const explicacaoIrrigacao: Array<{ chave: string; titulo: string; texto: string }> = [
  { chave: "sequeiro", titulo: "Só da chuva", texto: "Não tem irrigação" },
  { chave: "gotejamento", titulo: "Gotejamento", texto: "Mangueira que pinga no pé" },
  { chave: "aspers", titulo: "Aspersor", texto: "Molha por cima, como chuva" },
  { chave: "piv", titulo: "Pivô", texto: "Braço grande que gira" },
];

function nomeDaOpcao(opcao: OpcaoSelect) {
  return opcao.label.split("->")[0].trim();
}

function textosDaIrrigacao(opcao: OpcaoSelect) {
  const nome = nomeDaOpcao(opcao)
    .normalize("NFD")
    .replace(/\p{M}/gu, "")
    .toLowerCase();
  return explicacaoIrrigacao.find((item) => nome.includes(item.chave)) ?? { titulo: nomeDaOpcao(opcao), texto: "" };
}

function terrenoDoTalhao(talhao: Talhao): Terreno | undefined {
  if (talhao.riscoErosao === "BAIXO") return "PLANO";
  if (talhao.riscoErosao === "MEDIO") return "INCLINADO";
  if (talhao.riscoErosao === "ALTO") return "MORRO";
  if (talhao.declividade == null) return undefined;
  if (talhao.declividade <= 5) return "PLANO";
  return talhao.declividade <= 20 ? "INCLINADO" : "MORRO";
}

function permitirDecimal(input: HTMLInputElement) {
  input.value = input.value
    .replace(/[^0-9,.]/g, "")
    .replace(/(\..*)\./g, "$1")
    .replace(/(,.*),/g, "$1");
}

function Opcao({ marcada, titulo, texto, icone, onClick }: { marcada: boolean; titulo: string; texto: string; icone?: string; onClick: () => void }) {
  return (
    <button
      type="button"
      aria-pressed={marcada}
      onClick={onClick}
      className={`flex min-h-[64px] items-center gap-3 rounded-lg border-2 px-4 py-3 text-left transition ${
        marcada ? "border-mata bg-folha/10" : "border-black/10 bg-white hover:border-mata/40"
      }`}
    >
      {icone && (
        <svg className="h-7 w-7 shrink-0 text-mata" viewBox="0 0 24 24" fill="none" aria-hidden="true">
          <path d={icone} stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
        </svg>
      )}
      <span>
        <span className="block font-semibold text-mata">{titulo}</span>
        {texto && <span className="block text-xs text-mata/60">{texto}</span>}
      </span>
    </button>
  );
}

/** Depois de cadastrar: o próximo passo é a análise de solo, de preferência enviando o laudo (PDF ou foto) para a leitura automática. */
function Sucesso({ talhao, aviso }: { talhao: Talhao; aviso?: string | null }) {
  const navigate = useNavigate();
  const entrada = useRef<HTMLInputElement>(null);
  const [lendo, setLendo] = useState(false);
  const [erro, setErro] = useState<string | null>(null);

  async function enviarLaudo(evento: ChangeEvent<HTMLInputElement>) {
    const arquivo = evento.target.files?.[0];
    evento.target.value = "";
    if (!arquivo) return;
    setErro(null);
    setLendo(true);
    try {
      const lida = await analiseSoloService.importar(talhao.propriedadeId, talhao.id, arquivo);
      navigate(`/analises-solo/${lida.analiseId}/editar`, { state: { conferirLeitura: true, avisos: lida.avisos ?? [] } });
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível ler o laudo. Envie o PDF ou uma foto nítida do laudo, ou digite os valores."));
      setLendo(false);
    }
  }

  return (
    <div className="mx-auto max-w-lg rounded-lg border border-black/10 bg-white p-8 text-center">
      <span className="mx-auto flex h-14 w-14 items-center justify-center rounded-full bg-folha/15 text-2xl text-mata">✓</span>
      <h1 className="mt-4 text-xl font-semibold text-mata">Talhão cadastrado</h1>
      <p className="mt-1 text-sm text-mata/65">
        <strong>{talhao.nome}</strong> foi salvo. Agora registre a análise de solo: com ela o sistema mostra o que a terra precisa e o que plantar.
      </p>
      {(erro || aviso) && (
        <div className="mt-4 grid gap-2 text-left">
          {aviso && <Aviso tipo="erro">{aviso}</Aviso>}
          {erro && <Aviso tipo="erro">{erro}</Aviso>}
        </div>
      )}
      <div className="mt-6 grid gap-2">
        <button type="button" className={classeBotaoPrimario} disabled={lendo} onClick={() => entrada.current?.click()}>
          {lendo ? "Lendo o laudo, aguarde..." : "Enviar o laudo (PDF ou foto)"}
        </button>
        <input ref={entrada} type="file" accept={tiposDeLaudo} className="hidden" onChange={enviarLaudo} />
        <p className="text-xs text-mata/55">
          Pode ser o PDF do laboratório ou uma foto do laudo de papel, bem iluminada e reta. O sistema lê sozinho e você só confere os números.
        </p>
        <Link to={`/talhoes/${talhao.id}/analises-solo/nova`} className={`${classeBotaoSecundario} mt-2`}>
          Digitar os valores do laudo
        </Link>
        <Link to="/propriedades" className="mt-1 text-sm font-semibold text-mata/60 hover:text-mata">
          Fazer depois
        </Link>
      </div>
    </div>
  );
}

export function TalhaoFormPage() {
  const navigate = useNavigate();
  const { propriedadeId, talhaoId } = useParams();
  const {
    register,
    handleSubmit,
    reset,
    setValue,
    setFocus,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });
  const nomeAtual = watch("nome");
  const [propriedadeDoTalhaoId, setPropriedadeDoTalhaoId] = useState<string | undefined>(propriedadeId);
  const [original, setOriginal] = useState<Talhao | null>(null);
  const [terreno, setTerreno] = useState<Terreno | undefined>();
  const [irrigacaoId, setIrrigacaoId] = useState<string | undefined>();
  const [irrigacoes, setIrrigacoes] = useState<OpcaoSelect[]>([]);
  const [erro, setErro] = useState<string | null>(null);
  const [mensagem, setMensagem] = useState<string | null>(null);
  const [criado, setCriado] = useState<Talhao | null>(null);
  // Plantio junto com o talhão (só no cadastro): o produtor não precisa registrar a mesma coisa duas vezes.
  const [culturas, setCulturas] = useState<Cultura[]>([]);
  const [culturaPlantadaId, setCulturaPlantadaId] = useState("");
  const [plantadoEm, setPlantadoEm] = useState(hojeIso());
  const [avisoPlantio, setAvisoPlantio] = useState<string | null>(null);

  useEffect(() => {
    if (talhaoId) return;
    culturaService
      .listar()
      .then((lista) => setCulturas([...lista].sort((a, b) => a.nome.localeCompare(b.nome, "pt-BR"))))
      .catch(() => setCulturas([]));
  }, [talhaoId]);

  useEffect(() => {
    talhaoOpcaoService
      .listarTiposIrrigacao()
      .then(setIrrigacoes)
      .catch(() => setErro("Não foi possível carregar as opções de irrigação. Recarregue a página."));
  }, []);

  useEffect(() => {
    if (!talhaoId) return;

    talhaoService
      .buscar(Number(talhaoId))
      .then((talhao) => {
        setOriginal(talhao);
        setPropriedadeDoTalhaoId(String(talhao.propriedadeId));
        setTerreno(terrenoDoTalhao(talhao));
        setIrrigacaoId(talhao.tipoIrrigacaoId ? String(talhao.tipoIrrigacaoId) : undefined);
        reset({ nome: talhao.nome, area: comVirgula(talhao.area), observacoes: talhao.observacoes ?? "" });
      })
      .catch(() => setErro("Não foi possível carregar o talhão."));
  }, [reset, talhaoId]);

  useEffect(() => {
    if (!mensagem) return;
    const timer = window.setTimeout(() => setMensagem(null), 4000);
    return () => window.clearTimeout(timer);
  }, [mensagem]);

  async function onSubmit(values: FormValues) {
    if (!propriedadeDoTalhaoId && !talhaoId) return;
    setErro(null);

    const escolhido = terrenos.find((item) => item.valor === terreno);
    // Se a pessoa não mexeu no terreno, mantém a declividade exata que já estava salva.
    const mesmoTerreno = original && terrenoDoTalhao(original) === terreno;
    const dados = {
      nome: values.nome.trim(),
      area: values.area,
      observacoes: values.observacoes?.trim() || undefined,
      tipoIrrigacaoId: irrigacaoId ? Number(irrigacaoId) : undefined,
      declividade: mesmoTerreno ? original.declividade : escolhido?.declividade,
      riscoErosao: escolhido?.risco,
      // Campos técnicos que saíram do formulário: na edição, continuam com o valor que já estava salvo.
      altitude: original?.altitude,
      tipoSoloId: original?.tipoSoloId,
      exposicaoSolar: original?.exposicaoSolar,
    };

    try {
      if (talhaoId) {
        const salvo = await talhaoService.atualizar(Number(talhaoId), dados);
        setOriginal(salvo);
        setMensagem("Alterações salvas.");
      } else if (propriedadeDoTalhaoId) {
        const novo = await talhaoService.criar(Number(propriedadeDoTalhaoId), dados);
        if (culturaPlantadaId) {
          try {
            await plantioService.criar(novo.id, {
              culturaId: Number(culturaPlantadaId),
              dataInicio: plantadoEm || hojeIso(),
              areaPlantada: values.area,
            });
          } catch {
            // O talhão já foi salvo: não perde o cadastro, só avisa que o plantio precisa ser registrado à parte.
            setAvisoPlantio("O talhão foi salvo, mas o plantio não. Registre o plantio pelo botão \"Novo plantio\".");
          }
        }
        setCriado(novo);
      }
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível salvar o talhão. Confira os dados e tente novamente."));
    }
  }

  if (criado) {
    return <Sucesso talhao={criado} aviso={avisoPlantio} />;
  }

  return (
    <div className="mx-auto max-w-3xl">
      <Migalhas itens={[{ rotulo: "Propriedades", para: "/propriedades" }, { rotulo: talhaoId ? "Editar talhão" : "Novo talhão" }]} />
      <h1 className="text-xl font-semibold text-mata md:text-2xl">{talhaoId ? "Editar talhão" : "Novo talhão"}</h1>
      <p className="mb-5 mt-1 text-sm text-mata/60">Talhão é cada área de plantio da propriedade, como "Talhão do café" ou "Horta de baixo".</p>

      <div className="mb-4 grid gap-2">
        {mensagem && <Aviso tipo="sucesso">{mensagem}</Aviso>}
        {erro && <Aviso tipo="erro">{erro}</Aviso>}
      </div>

      <form onSubmit={handleSubmit(onSubmit)} className="rounded-lg border border-black/10 bg-white" noValidate>
        <Secao titulo="Nome e tamanho">
          <div className="grid gap-4 md:grid-cols-[2fr_1fr]">
            <Campo id="nome" rotulo="Nome do talhão" obrigatorio erro={errors.nome?.message}>
              {/* Lista para rolar e escolher: no celular abre a roleta/lista nativa, grande e fácil de tocar. */}
              <select
                aria-label="Escolher o nome na lista"
                className={`${classeCampo} mb-2 font-semibold text-mata`}
                value={nomesSugeridos.includes(nomeAtual?.trim() ?? "") ? nomeAtual.trim() : ""}
                onChange={(event) => {
                  const escolhido = event.target.value;
                  if (escolhido === OUTRO_NOME) {
                    setValue("nome", "", { shouldDirty: true });
                    setFocus("nome");
                    return;
                  }
                  setValue("nome", escolhido, { shouldValidate: true, shouldDirty: true });
                }}
              >
                <option value="" disabled>
                  Toque aqui e escolha um nome
                </option>
                {nomesSugeridos.map((sugestao) => (
                  <option key={sugestao} value={sugestao}>
                    {sugestao}
                  </option>
                ))}
                <option value={OUTRO_NOME}>Outro nome (vou escrever)</option>
              </select>
              <input id="nome" className={classeCampo} placeholder="Ou escreva o nome aqui" {...register("nome")} />
              <p className="mt-2 text-xs text-mata/60">Escolha na lista ou escreva do seu jeito, como "Horta de baixo".</p>
            </Campo>
            <Campo id="area" rotulo="Tamanho" opcional unidade="ha" dica="1 hectare é mais ou menos um campo de futebol." erro={errors.area?.message}>
              <input
                id="area"
                className={`${classeCampo} pr-10`}
                inputMode="decimal"
                placeholder="Ex.: 2,5"
                {...register("area")}
                onInput={(event) => permitirDecimal(event.currentTarget)}
              />
            </Campo>
          </div>
        </Secao>

        {!talhaoId && (
          <Secao titulo="O que está plantado aqui agora?" descricao="Se já tem alguma coisa plantada, escolha aqui. O plantio fica registrado junto, sem precisar cadastrar de novo.">
            <div className="grid gap-4 md:grid-cols-[2fr_1fr]">
              <select
                aria-label="O que está plantado aqui agora"
                className={`${classeCampo} font-semibold text-mata`}
                value={culturaPlantadaId}
                onChange={(event) => setCulturaPlantadaId(event.target.value)}
              >
                <option value="">Nada plantado ainda</option>
                {culturas.map((cultura) => (
                  <option key={cultura.id} value={cultura.id}>
                    {cultura.nome}
                  </option>
                ))}
              </select>
              {culturaPlantadaId && (
                <label className="grid gap-1 text-sm text-mata/70">
                  Desde quando? <span className="text-xs text-mata/50">Se não lembrar, deixe a data de hoje.</span>
                  <input
                    type="date"
                    className={classeCampo}
                    value={plantadoEm}
                    max={hojeIso()}
                    onChange={(event) => setPlantadoEm(event.target.value)}
                  />
                </label>
              )}
            </div>
          </Secao>
        )}

        <Secao titulo="Como é o terreno?" descricao="Ajuda o sistema a avisar sobre erosão. Escolha o que parece mais com a área.">
          <div className="grid gap-3 sm:grid-cols-3" role="group" aria-label="Como é o terreno">
            {terrenos.map((item) => (
              <Opcao
                key={item.valor}
                marcada={terreno === item.valor}
                titulo={item.titulo}
                texto={item.texto}
                icone={item.icone}
                onClick={() => setTerreno(terreno === item.valor ? undefined : item.valor)}
              />
            ))}
          </div>
        </Secao>

        <Secao titulo="Como a água chega nas plantas?" descricao="Hortaliças precisam de irrigação; outras culturas vivem só com a chuva.">
          <div className="grid gap-3 sm:grid-cols-2" role="group" aria-label="Irrigação">
            {irrigacoes.map((opcao) => {
              const textos = textosDaIrrigacao(opcao);
              return (
                <Opcao
                  key={opcao.value}
                  marcada={irrigacaoId === opcao.value}
                  titulo={textos.titulo}
                  texto={textos.texto}
                  onClick={() => setIrrigacaoId(irrigacaoId === opcao.value ? undefined : opcao.value)}
                />
              );
            })}
          </div>
        </Secao>

        <Secao titulo="Observações">
          <textarea
            id="observacoes"
            rows={3}
            className={classeCampo}
            placeholder="Ex.: plantio em nível, nascente perto da divisa."
            aria-label="Observações"
            {...register("observacoes")}
          />
        </Secao>

        <div className="border-t border-black/10 bg-[#f3f2ee] px-5 py-4 text-sm text-mata/70 md:px-6">
          <strong className="text-mata">E o solo?</strong> Acidez, nutrientes e textura vêm da análise de solo. Depois de salvar, envie o laudo em
          PDF ou uma foto do papel, e o sistema lê os números sozinho.
        </div>

        <div className="flex flex-col-reverse gap-2 border-t border-black/10 p-5 sm:flex-row sm:justify-end md:p-6">
          <button type="button" className={classeBotaoSecundario} disabled={isSubmitting} onClick={() => navigate("/propriedades")}>
            Cancelar
          </button>
          <button type="submit" className={classeBotaoPrimario} disabled={isSubmitting}>
            {isSubmitting ? "Salvando..." : talhaoId ? "Salvar alterações" : "Salvar talhão"}
          </button>
        </div>
      </form>
    </div>
  );
}
