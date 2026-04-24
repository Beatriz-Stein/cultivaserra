import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useNavigate, useParams } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { talhaoService } from "../services/talhaoService";

const schema = z.object({
  nome: z.string().min(2, "Informe o nome do talhão."),
  area: z.coerce.number().optional(),
  tipoSoloId: z.coerce.number().optional(),
  tipoIrrigacaoId: z.coerce.number().optional(),
  altitude: z.coerce.number().optional(),
  declividade: z.coerce.number().optional(),
  exposicaoSolar: z.string().optional(),
  riscoErosao: z.string().optional(),
  observacoes: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

export function TalhaoFormPage() {
  const navigate = useNavigate();
  const { propriedadeId } = useParams();
  const { register, handleSubmit, formState: { isSubmitting } } = useForm<FormValues>({ resolver: zodResolver(schema) });

  async function onSubmit(values: FormValues) {
    if (!propriedadeId) return;
    await talhaoService.criar(Number(propriedadeId), values);
    navigate(`/propriedades/${propriedadeId}/talhoes`);
  }

  return (
    <div>
      <PageHeader title="Novo talhão" subtitle="Cadastre características físicas e de manejo do talhão." />
      <form className="grid gap-4 md:grid-cols-2" onSubmit={handleSubmit(onSubmit)}>
        <input className="rounded-2xl border p-3" placeholder="Nome do talhão" {...register("nome")} />
        <input className="rounded-2xl border p-3" placeholder="Área" {...register("area")} />
        <input className="rounded-2xl border p-3" placeholder="ID tipo de solo" {...register("tipoSoloId")} />
        <input className="rounded-2xl border p-3" placeholder="ID tipo de irrigação" {...register("tipoIrrigacaoId")} />
        <input className="rounded-2xl border p-3" placeholder="Altitude" {...register("altitude")} />
        <input className="rounded-2xl border p-3" placeholder="Declividade" {...register("declividade")} />
        <input className="rounded-2xl border p-3" placeholder="Exposição solar" {...register("exposicaoSolar")} />
        <input className="rounded-2xl border p-3" placeholder="Risco de erosão" {...register("riscoErosao")} />
        <textarea className="rounded-2xl border p-3 md:col-span-2" placeholder="Observações" {...register("observacoes")} />
        <button className="rounded-2xl bg-mata px-5 py-3 font-semibold text-white md:col-span-2" disabled={isSubmitting}>
          Salvar talhão
        </button>
      </form>
    </div>
  );
}
