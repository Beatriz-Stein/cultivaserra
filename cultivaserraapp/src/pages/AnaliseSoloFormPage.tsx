import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useNavigate, useParams } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { analiseSoloService } from "../services/analiseSoloService";

const schema = z.object({
  dataAnalise: z.string().min(1, "Informe a data."),
  ph: z.coerce.number().optional(),
  materiaOrganica: z.coerce.number().optional(),
  nitrogenio: z.coerce.number().optional(),
  fosforo: z.coerce.number().optional(),
  potassio: z.coerce.number().optional(),
  textura: z.string().optional(),
  observacoes: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

export function AnaliseSoloFormPage() {
  const navigate = useNavigate();
  const { talhaoId } = useParams();
  const { register, handleSubmit, formState: { isSubmitting } } = useForm<FormValues>({
    resolver: zodResolver(schema),
  });

  async function onSubmit(values: FormValues) {
    if (!talhaoId) return;
    await analiseSoloService.criar(Number(talhaoId), values);
    navigate(`/talhoes/${talhaoId}/analises-solo`);
  }

  return (
    <div>
      <PageHeader title="Nova análise de solo" subtitle="Registre os principais indicadores laboratoriais do talhão." />
      <form className="grid gap-4 md:grid-cols-2" onSubmit={handleSubmit(onSubmit)}>
        <input className="rounded-2xl border p-3" type="date" {...register("dataAnalise")} />
        <input className="rounded-2xl border p-3" placeholder="pH" {...register("ph")} />
        <input className="rounded-2xl border p-3" placeholder="Matéria orgânica" {...register("materiaOrganica")} />
        <input className="rounded-2xl border p-3" placeholder="Nitrogênio" {...register("nitrogenio")} />
        <input className="rounded-2xl border p-3" placeholder="Fósforo" {...register("fosforo")} />
        <input className="rounded-2xl border p-3" placeholder="Potássio" {...register("potassio")} />
        <input className="rounded-2xl border p-3 md:col-span-2" placeholder="Textura" {...register("textura")} />
        <textarea className="rounded-2xl border p-3 md:col-span-2" placeholder="Observações" {...register("observacoes")} />
        <button className="rounded-2xl bg-mata px-5 py-3 font-semibold text-white md:col-span-2" disabled={isSubmitting}>
          Salvar análise
        </button>
      </form>
    </div>
  );
}
