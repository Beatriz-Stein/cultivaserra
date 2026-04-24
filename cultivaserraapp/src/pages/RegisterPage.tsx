import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate } from "react-router-dom";
import { authService } from "../services/authService";

const schema = z.object({
  nome: z.string().min(3, "Informe o nome."),
  email: z.string().email("Informe um e-mail válido."),
  senha: z.string().min(6, "A senha deve ter ao menos 6 caracteres."),
  perfil: z.enum(["AGRICULTOR", "AGRONOMO"]),
});

type FormValues = z.infer<typeof schema>;

export function RegisterPage() {
  const navigate = useNavigate();
  const { register, handleSubmit, formState: { errors, isSubmitting } } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { perfil: "AGRICULTOR" },
  });

  async function onSubmit(values: FormValues) {
    await authService.registrar(values);
    navigate("/login");
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-serra px-4">
      <div className="w-full max-w-lg rounded-[2rem] bg-white/90 p-8 shadow-card">
        <h1 className="font-display text-3xl text-mata">Criar conta</h1>
        <form className="mt-8 grid gap-4" onSubmit={handleSubmit(onSubmit)}>
          <input className="rounded-2xl border p-3" placeholder="Nome completo" {...register("nome")} />
          {errors.nome && <p className="text-sm text-red-600">{errors.nome.message}</p>}
          <input className="rounded-2xl border p-3" placeholder="E-mail" {...register("email")} />
          {errors.email && <p className="text-sm text-red-600">{errors.email.message}</p>}
          <input className="rounded-2xl border p-3" type="password" placeholder="Senha" {...register("senha")} />
          {errors.senha && <p className="text-sm text-red-600">{errors.senha.message}</p>}
          <select className="rounded-2xl border p-3" {...register("perfil")}>
            <option value="AGRICULTOR">Agricultor</option>
            <option value="AGRONOMO">Agrônomo</option>
          </select>
          <button className="rounded-2xl bg-mata px-4 py-3 font-semibold text-white" disabled={isSubmitting}>
            {isSubmitting ? "Salvando..." : "Registrar"}
          </button>
        </form>
        <p className="mt-6 text-sm text-mata/70">
          Já possui acesso?{" "}
          <Link className="font-semibold text-terra" to="/login">
            Entrar
          </Link>
        </p>
      </div>
    </div>
  );
}
