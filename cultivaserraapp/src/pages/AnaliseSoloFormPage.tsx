import { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useNavigate, useParams } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { analiseSoloService } from "../services/analiseSoloService";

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
  dataAnalise: z.string().min(1, "Informe a data."),
  ph: optionalNumber,
  materiaOrganica: optionalNumber,
  fosforo: optionalNumber,
  potassio: optionalNumber,
  calcio: optionalNumber,
  magnesio: optionalNumber,
  enxofre: optionalNumber,
  aluminio: optionalNumber,
  hAl: optionalNumber,
  sodio: optionalNumber,
  pRem: optionalNumber,
  textura: optionalString,
  profundidade: optionalString,
  observacoes: optionalString,
  arquivoLaudo: optionalString,
});

type FormValues = z.infer<typeof schema>;

export function AnaliseSoloFormPage() {
  const navigate = useNavigate();
  const { talhaoId, analiseSoloId } = useParams();
  const [talhaoDaAnaliseId, setTalhaoDaAnaliseId] = useState<string | undefined>(talhaoId);
  const [erro, setErro] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    reset,
    formState: { isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
  });

  useEffect(() => {
    if (!analiseSoloId) return;

    analiseSoloService
      .buscar(Number(analiseSoloId))
      .then((analise) => {
        setTalhaoDaAnaliseId(String(analise.talhaoId));
        reset({
          dataAnalise: analise.dataAnalise,
          ph: analise.ph,
          materiaOrganica: analise.materiaOrganica,
          fosforo: analise.fosforo,
          potassio: analise.potassio,
          calcio: analise.calcio,
          magnesio: analise.magnesio,
          enxofre: analise.enxofre,
          aluminio: analise.aluminio,
          hAl: analise.hAl,
          sodio: analise.sodio,
          pRem: analise.pRem,
          textura: analise.textura,
          profundidade: analise.profundidade,
          observacoes: analise.observacoes,
          arquivoLaudo: analise.arquivoLaudo,
        });
        setErro(null);
      })
      .catch(() => setErro("Não foi possível carregar a análise de solo."));
  }, [analiseSoloId, reset]);

  async function onSubmit(values: FormValues) {
    if (!talhaoDaAnaliseId && !analiseSoloId) return;

    try {
      if (analiseSoloId) {
        await analiseSoloService.atualizar(Number(analiseSoloId), values);
      } else if (talhaoDaAnaliseId) {
        await analiseSoloService.criar(Number(talhaoDaAnaliseId), values);
      }
      navigate(`/talhoes/${talhaoDaAnaliseId}/analises-solo`);
    } catch {
      setErro("Os dados da análise de solo não foram salvos.");
    }
  }

  return (
    <div>
      <PageHeader
        title={analiseSoloId ? "Editar análise de solo" : "Nova análise de solo"}
        subtitle="Registre os principais indicadores laboratoriais do talhão."
      />

      {erro && <div className="mb-4 rounded-2xl bg-red-50 px-5 py-3 text-sm text-red-700">{erro}</div>}

      <form className="grid gap-4 md:grid-cols-2" onSubmit={handleSubmit(onSubmit)}>
        <input className="rounded-2xl border p-3" type="date" {...register("dataAnalise")} />
        <input className="rounded-2xl border p-3" placeholder="pH" inputMode="decimal" {...register("ph")} />
        <input className="rounded-2xl border p-3" placeholder="Matéria orgânica" inputMode="decimal" {...register("materiaOrganica")} />
        <input className="rounded-2xl border p-3" placeholder="Fósforo" inputMode="decimal" {...register("fosforo")} />
        <input className="rounded-2xl border p-3" placeholder="Potássio" inputMode="decimal" {...register("potassio")} />
        <input className="rounded-2xl border p-3" placeholder="Cálcio" inputMode="decimal" {...register("calcio")} />
        <input className="rounded-2xl border p-3" placeholder="Magnésio" inputMode="decimal" {...register("magnesio")} />
        <input className="rounded-2xl border p-3" placeholder="Enxofre" inputMode="decimal" {...register("enxofre")} />
        <input className="rounded-2xl border p-3" placeholder="Alumínio" inputMode="decimal" {...register("aluminio")} />
        <input className="rounded-2xl border p-3" placeholder="H + Al" inputMode="decimal" {...register("hAl")} />
        <input className="rounded-2xl border p-3" placeholder="Sódio" inputMode="decimal" {...register("sodio")} />
        <input className="rounded-2xl border p-3" placeholder="P-rem" inputMode="decimal" {...register("pRem")} />
        <input className="rounded-2xl border p-3 md:col-span-2" placeholder="Textura" {...register("textura")} />
        <input className="rounded-2xl border p-3 md:col-span-2" placeholder="Profundidade (ex.: 0-20 ou 20-40)" {...register("profundidade")} />
        <input className="rounded-2xl border p-3 md:col-span-2" placeholder="Arquivo/laudo" {...register("arquivoLaudo")} />
        <textarea className="rounded-2xl border p-3 md:col-span-2" placeholder="Observações" {...register("observacoes")} />
        <div className="flex justify-end gap-3 md:col-span-2">
          <button
            type="button"
            className="rounded-2xl border border-mata px-5 py-3 font-semibold text-mata"
            disabled={isSubmitting}
            onClick={() => navigate(talhaoDaAnaliseId ? `/talhoes/${talhaoDaAnaliseId}/analises-solo` : "/propriedades")}
          >
            Voltar
          </button>
          <button className="rounded-2xl bg-mata px-5 py-3 font-semibold text-white" disabled={isSubmitting}>
            Salvar análise
          </button>
        </div>
      </form>
    </div>
  );
}
