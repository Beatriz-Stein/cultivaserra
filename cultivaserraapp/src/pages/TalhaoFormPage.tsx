import { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useNavigate, useParams } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { talhaoOpcaoService, type OpcaoSelect } from "../services/talhaoOpcaoService";
import { talhaoService } from "../services/talhaoService";

const optionalNumber = z.preprocess((value) => {
  if (value === "" || value === null || value === undefined) {
    return undefined;
  }
  if (typeof value === "string") {
    return value.replace(",", ".");
  }
  return value;
}, z.coerce.number().optional());

const optionalString = z.preprocess((value) => {
  if (value === "" || value === null || value === undefined) {
    return undefined;
  }
  return value;
}, z.string().optional());

const schema = z.object({
  nome: z.string().min(2, "Informe o nome do talhão."),
  area: optionalNumber,
  tipoSoloId: optionalNumber,
  tipoIrrigacaoId: optionalNumber,
  altitude: optionalNumber,
  declividade: optionalNumber,
  exposicaoSolar: optionalString,
  riscoErosao: optionalString,
  observacoes: optionalString,
});

type FormValues = z.infer<typeof schema>;

type Feedback = {
  tipo: "sucesso" | "erro";
  mensagem: string;
};

function permitirDecimal(input: HTMLInputElement) {
  input.value = input.value
    .replace(/[^0-9,.]/g, "")
    .replace(/(\..*)\./g, "$1")
    .replace(/(,.*),/g, "$1");
}

function normalizarDecimal(input: HTMLInputElement) {
  if (input.value) {
    input.value = input.value.replace(",", ".");
  }
}

export function TalhaoFormPage() {
  const navigate = useNavigate();
  const { propriedadeId, talhaoId } = useParams();
  const {
    register,
    handleSubmit,
    reset,
    formState: { isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });
  const [propriedadeDoTalhaoId, setPropriedadeDoTalhaoId] = useState<string | undefined>(propriedadeId);
  const [tiposSolo, setTiposSolo] = useState<OpcaoSelect[]>([]);
  const [tiposIrrigacao, setTiposIrrigacao] = useState<OpcaoSelect[]>([]);
  const [exposicoesSolares, setExposicoesSolares] = useState<OpcaoSelect[]>([]);
  const [riscosErosao, setRiscosErosao] = useState<OpcaoSelect[]>([]);
  const [carregandoOpcoes, setCarregandoOpcoes] = useState(true);
  const [erroOpcoes, setErroOpcoes] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<Feedback | null>(null);

  useEffect(() => {
    let ativo = true;

    Promise.all([
      talhaoOpcaoService.listarTiposSolo(),
      talhaoOpcaoService.listarTiposIrrigacao(),
      talhaoOpcaoService.listarExposicoesSolares(),
      talhaoOpcaoService.listarRiscosErosao(),
    ])
      .then(([tiposSoloData, tiposIrrigacaoData, exposicoesSolaresData, riscosErosaoData]) => {
        if (!ativo) return;
        setTiposSolo(tiposSoloData);
        setTiposIrrigacao(tiposIrrigacaoData);
        setExposicoesSolares(exposicoesSolaresData);
        setRiscosErosao(riscosErosaoData);
        setErroOpcoes(null);
      })
      .catch(() => {
        if (!ativo) return;
        setErroOpcoes("Não foi possível carregar as opções do formulário.");
      })
      .finally(() => {
        if (ativo) {
          setCarregandoOpcoes(false);
        }
      });

    return () => {
      ativo = false;
    };
  }, []);

  useEffect(() => {
    if (!talhaoId) return;

    talhaoService.buscar(Number(talhaoId)).then((talhao) => {
      setPropriedadeDoTalhaoId(String(talhao.propriedadeId));
      reset({
        nome: talhao.nome,
        area: talhao.area,
        tipoSoloId: talhao.tipoSoloId,
        tipoIrrigacaoId: talhao.tipoIrrigacaoId,
        altitude: talhao.altitude,
        declividade: talhao.declividade,
        exposicaoSolar: talhao.exposicaoSolar,
        riscoErosao: talhao.riscoErosao,
        observacoes: talhao.observacoes,
      });
    });
  }, [reset, talhaoId]);

  useEffect(() => {
    if (!feedback) return;

    const timer = window.setTimeout(() => setFeedback(null), 3000);
    return () => window.clearTimeout(timer);
  }, [feedback]);

  async function onSubmit(values: FormValues) {
    if (!propriedadeDoTalhaoId && !talhaoId) return;

    try {
      if (talhaoId) {
        await talhaoService.atualizar(Number(talhaoId), values);
      } else if (propriedadeDoTalhaoId) {
        await talhaoService.criar(Number(propriedadeDoTalhaoId), values);
      }
      setFeedback({ tipo: "sucesso", mensagem: "Os dados do talhão foram salvos!" });
    } catch {
      setFeedback({ tipo: "erro", mensagem: "Os dados do talhão não foram salvos!" });
    }
  }

  function voltar() {
    navigate("/propriedades");
  }

  return (
    <div>
      <PageHeader
        title={talhaoId ? "Editar talhão" : "Novo talhão"}
        subtitle="Cadastre características físicas e de manejo do talhão."
      />

      {feedback && (
        <div
          className={`mb-4 rounded-2xl px-5 py-3 text-sm font-semibold text-white ${
            feedback.tipo === "sucesso" ? "bg-green-600" : "bg-red-600"
          }`}
        >
          {feedback.mensagem}
        </div>
      )}

      {erroOpcoes && <div className="mb-4 rounded-2xl bg-red-50 px-5 py-3 text-sm text-red-700">{erroOpcoes}</div>}

      <form className="grid gap-4 md:grid-cols-2" onSubmit={handleSubmit(onSubmit)}>
        <input className="rounded-2xl border p-3" placeholder="Nome do talhão" {...register("nome")} />
        <input
          type="text"
          id="area"
          className="rounded-2xl border p-3"
          inputMode="decimal"
          pattern="[0-9]+([,.][0-9]+)?"
          placeholder="Área (hectares)"
          {...register("area")}
          onInput={(event) => permitirDecimal(event.currentTarget)}
          onBlur={(event) => normalizarDecimal(event.currentTarget)}
        />

        <select className="rounded-2xl border p-3" disabled={carregandoOpcoes} {...register("tipoSoloId")}>
          <option value="">Tipo de solo</option>
          {tiposSolo.map((tipoSolo) => (
            <option key={tipoSolo.value} value={tipoSolo.value}>
              {tipoSolo.label}
            </option>
          ))}
        </select>

        <select className="rounded-2xl border p-3" disabled={carregandoOpcoes} {...register("tipoIrrigacaoId")}>
          <option value="">Tipo de irrigação</option>
          {tiposIrrigacao.map((tipoIrrigacao) => (
            <option key={tipoIrrigacao.value} value={tipoIrrigacao.value}>
              {tipoIrrigacao.label}
            </option>
          ))}
        </select>

        <input
          type="text"
          id="altitude"
          className="rounded-2xl border p-3"
          inputMode="decimal"
          pattern="[0-9]+([,.][0-9]+)?"
          placeholder="Altitude (metros)"
          {...register("altitude")}
          onInput={(event) => permitirDecimal(event.currentTarget)}
          onBlur={(event) => normalizarDecimal(event.currentTarget)}
        />
        <input
          type="text"
          id="declividade"
          className="rounded-2xl border p-3"
          inputMode="decimal"
          pattern="[0-9]+([,.][0-9]+)?"
          placeholder="Declividade (%)"
          {...register("declividade")}
          onInput={(event) => permitirDecimal(event.currentTarget)}
          onBlur={(event) => normalizarDecimal(event.currentTarget)}
        />

        <select className="rounded-2xl border p-3" disabled={carregandoOpcoes} {...register("exposicaoSolar")}>
          <option value="">Exposição solar</option>
          {exposicoesSolares.map((exposicaoSolar) => (
            <option key={exposicaoSolar.value} value={exposicaoSolar.value}>
              {exposicaoSolar.label}
            </option>
          ))}
        </select>

        <select className="rounded-2xl border p-3" disabled={carregandoOpcoes} {...register("riscoErosao")}>
          <option value="">Risco de erosão</option>
          {riscosErosao.map((riscoErosao) => (
            <option key={riscoErosao.value} value={riscoErosao.value}>
              {riscoErosao.label}
            </option>
          ))}
        </select>

        <textarea className="rounded-2xl border p-3 md:col-span-2" placeholder="Observações" {...register("observacoes")} />

        <div className="flex justify-end gap-3 md:col-span-2">
          <button type="button" className="rounded-2xl border border-mata px-5 py-3 font-semibold text-mata" disabled={isSubmitting} onClick={voltar}>
            Voltar
          </button>
          <button className="rounded-2xl bg-mata px-5 py-3 font-semibold text-white" disabled={isSubmitting}>
            Salvar
          </button>
        </div>
      </form>
    </div>
  );
}
