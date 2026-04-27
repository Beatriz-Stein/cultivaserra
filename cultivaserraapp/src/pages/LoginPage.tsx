import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../hooks/useAuth";
import logoCultivaSerra from "../images/logo_cultivaserra.png";

const schema = z.object({
  email: z.string().email("Informe um e-mail valido."),
  senha: z.string().min(6, "A senha deve ter pelo menos 6 caracteres."),
});

type FormValues = z.infer<typeof schema>;

export function LoginPage() {
  const navigate = useNavigate();
  const { login } = useAuth();
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  async function onSubmit(values: FormValues) {
    await login(values.email, values.senha);
    navigate("/dashboard");
  }

  return (
    <div className="flex min-h-screen items-center justify-center bg-serra px-4 font-body">
      <div className="w-full max-w-md rounded-[2rem] bg-white/90 p-8 shadow-card">
        <div className="mb-6 flex justify-center">
          <img
            src={logoCultivaSerra}
            alt="CultivaSerra"
            className="h-[84px] w-auto rounded-2xl object-contain md:h-[100px] lg:h-[116px]"
          />
        </div>
        <h1 className="mt-8 font-display text-3xl text-mata">Entrar</h1>
        <p className="mt-2 text-sm text-mata/70">Acompanhe suas decisoes agricolas com uma base simples e segura.</p>
        <form className="mt-8 space-y-4" onSubmit={handleSubmit(onSubmit)}>
          <input className="w-full rounded-2xl border p-3" placeholder="E-mail" {...register("email")} />
          {errors.email && <p className="text-sm text-red-600">{errors.email.message}</p>}
          <input className="w-full rounded-2xl border p-3" placeholder="Senha" type="password" {...register("senha")} />
          {errors.senha && <p className="text-sm text-red-600">{errors.senha.message}</p>}
          <button className="w-full rounded-2xl bg-mata px-4 py-3 font-semibold text-white" disabled={isSubmitting}>
            {isSubmitting ? "Entrando..." : "Entrar"}
          </button>
        </form>
        <p className="mt-6 text-sm text-mata/70">
          Ainda nao tem conta?{" "}
          <Link className="font-semibold text-terra" to="/registrar">
            Criar acesso
          </Link>
        </p>
      </div>
    </div>
  );
}
