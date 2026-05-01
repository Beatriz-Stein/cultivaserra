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

const labelClassName = "text-sm font-semibold text-mata";
const inputClassName = "rounded-2xl border p-3";
const fieldClassName = "flex flex-col gap-1";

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

      <form className="grid gap-4 md:grid-cols-2 xl:grid-cols-4" onSubmit={handleSubmit(onSubmit)}>
        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="dataAnalise">
            Data da análise
          </label>
          <input id="dataAnalise" className={inputClassName} type="date" {...register("dataAnalise")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="ph">
            pH
          </label>
          <input id="ph" className={inputClassName} placeholder="pH" inputMode="decimal" {...register("ph")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="materiaOrganica">
            Matéria orgânica
          </label>
          <input id="materiaOrganica" className={inputClassName} placeholder="Matéria orgânica" inputMode="decimal" {...register("materiaOrganica")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="fosforo">
            Fósforo
          </label>
          <input id="fosforo" className={inputClassName} placeholder="Fósforo" inputMode="decimal" {...register("fosforo")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="potassio">
            Potássio
          </label>
          <input id="potassio" className={inputClassName} placeholder="Potássio" inputMode="decimal" {...register("potassio")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="calcio">
            Cálcio
          </label>
          <input id="calcio" className={inputClassName} placeholder="Cálcio" inputMode="decimal" {...register("calcio")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="magnesio">
            Magnésio
          </label>
          <input id="magnesio" className={inputClassName} placeholder="Magnésio" inputMode="decimal" {...register("magnesio")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="enxofre">
            Enxofre
          </label>
          <input id="enxofre" className={inputClassName} placeholder="Enxofre" inputMode="decimal" {...register("enxofre")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="aluminio">
            Alumínio
          </label>
          <input id="aluminio" className={inputClassName} placeholder="Alumínio" inputMode="decimal" {...register("aluminio")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="hAl">
            H + Al
          </label>
          <input id="hAl" className={inputClassName} placeholder="H + Al" inputMode="decimal" {...register("hAl")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="sodio">
            Sódio
          </label>
          <input id="sodio" className={inputClassName} placeholder="Sódio" inputMode="decimal" {...register("sodio")} />
        </div>

        <div className={fieldClassName}>
          <label className={labelClassName} htmlFor="pRem">
            P-rem
          </label>
          <input id="pRem" className={inputClassName} placeholder="P-rem" inputMode="decimal" {...register("pRem")} />
        </div>

        <div className={`${fieldClassName} md:col-span-2 xl:col-span-4`}>
          <label className={labelClassName} htmlFor="textura">
            Textura
          </label>
          <input id="textura" className={inputClassName} placeholder="Textura" {...register("textura")} />
        </div>

        <div className={`${fieldClassName} md:col-span-2 xl:col-span-4`}>
          <label className={labelClassName} htmlFor="profundidade">
            Profundidade
          </label>
          <input id="profundidade" className={inputClassName} placeholder="Profundidade (ex.: 0-20 ou 20-40)" {...register("profundidade")} />
        </div>

        <div className={`${fieldClassName} md:col-span-2 xl:col-span-4`}>
          <label className={labelClassName} htmlFor="arquivoLaudo">
            Arquivo/laudo
          </label>
          <input id="arquivoLaudo" className={inputClassName} placeholder="Arquivo/laudo" {...register("arquivoLaudo")} />
        </div>

        <div className={`${fieldClassName} md:col-span-2 xl:col-span-4`}>
          <label className={labelClassName} htmlFor="observacoes">
            Observações
          </label>
          <textarea id="observacoes" className={inputClassName} placeholder="Observações" {...register("observacoes")} />
        </div>
        <div className="flex justify-end gap-3 md:col-span-2 xl:col-span-4">
          <button
            type="button"
            className="rounded-2xl border border-mata px-5 py-3 font-semibold text-mata"
            disabled={isSubmitting}
            onClick={() => navigate(talhaoDaAnaliseId ? `/talhoes/${talhaoDaAnaliseId}/analises-solo` : "/propriedades")}
          >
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
