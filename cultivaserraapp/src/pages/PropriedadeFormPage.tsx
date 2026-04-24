import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { useNavigate } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { propriedadeService } from "../services/propriedadeService";

const schema = z.object({
  municipioId: z.coerce.number().min(1, "Informe o município."),
  nome: z.string().min(3, "Informe o nome da propriedade."),
  localizacao: z.string().optional(),
  areaTotal: z.coerce.number().optional(),
  areaCultivavel: z.coerce.number().optional(),
  altitude: z.coerce.number().optional(),
  declividade: z.coerce.number().optional(),
  observacoes: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

export function PropriedadeFormPage() {
  const navigate = useNavigate();
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormValues>({
    resolver: zodResolver(schema),
  });

  async function onSubmit(values: FormValues) {
    await propriedadeService.criar(values);
    navigate("/propriedades");
  }

  return (
    <div>
      <PageHeader title="Nova propriedade" subtitle="Cadastre uma propriedade vinculando-a a um município da região serrana." />
      <form className="grid gap-4 md:grid-cols-2" onSubmit={handleSubmit(onSubmit)}>
        <input className="rounded-2xl border p-3" placeholder="ID do município" {...register("municipioId")} />
        {errors.municipioId && <p className="text-sm text-red-600">{errors.municipioId.message}</p>}
        <input className="rounded-2xl border p-3" placeholder="Nome da propriedade" {...register("nome")} />
        <input className="rounded-2xl border p-3" placeholder="Localização" {...register("localizacao")} />
        <input className="rounded-2xl border p-3" placeholder="Área total" {...register("areaTotal")} />
        <input className="rounded-2xl border p-3" placeholder="Área cultivável" {...register("areaCultivavel")} />
        <input className="rounded-2xl border p-3" placeholder="Altitude" {...register("altitude")} />
        <input className="rounded-2xl border p-3" placeholder="Declividade" {...register("declividade")} />
        <textarea className="rounded-2xl border p-3 md:col-span-2" placeholder="Observações" {...register("observacoes")} />
        <button className="rounded-2xl bg-mata px-5 py-3 font-semibold text-white md:col-span-2" disabled={isSubmitting}>
          Salvar propriedade
        </button>
      </form>
    </div>
  );
}
