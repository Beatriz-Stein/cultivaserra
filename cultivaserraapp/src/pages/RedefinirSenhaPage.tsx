import { useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import { Aviso, Campo, classeCampo } from "../components/Formulario";
import { CarrosselAcesso } from "../components/CarrosselAcesso";
import { authService } from "../services/authService";
import logo from "../images/logo-icone.png";
import { mensagemDeErro } from "../utils/plantio";

const schema = z
  .object({
    novaSenha: z.string().min(6, "Use pelo menos 6 caracteres."),
    confirmacao: z.string(),
  })
  .refine((valores) => valores.novaSenha === valores.confirmacao, {
    message: "As duas senhas não são iguais.",
    path: ["confirmacao"],
  });

type FormValues = z.infer<typeof schema>;

export function RedefinirSenhaPage() {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const token = params.get("token") ?? "";
  const [erro, setErro] = useState<string | null>(null);
  const [mostrarSenha, setMostrarSenha] = useState(false);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  async function onSubmit(values: FormValues) {
    setErro(null);
    try {
      const { mensagem } = await authService.redefinirSenha(token, values.novaSenha);
      navigate("/login", { state: { mensagem } });
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível trocar a senha. Peça um novo link."));
    }
  }

  return (
    <div className="min-h-screen bg-[#f3f2ee] font-body text-mata lg:grid lg:grid-cols-2">
      <CarrosselAcesso className="h-64 sm:h-80 lg:sticky lg:top-0 lg:h-screen" />

      <div className="flex items-center justify-center px-4 py-10">
        <div className="w-full max-w-sm animate-subir">
          <Link to="/" className="mb-8 flex items-center gap-2">
            <img src={logo} alt="" className="h-10 w-10 rounded object-contain" />
            <span className="text-lg font-semibold">CultivaSerra</span>
          </Link>

          <h1 className="text-2xl font-semibold">Criar senha nova</h1>
          <p className="mt-1 text-sm text-mata/60">Escolha uma senha que você vai lembrar.</p>

          <div className="mt-5 grid gap-2">
            {!token && (
              <Aviso tipo="erro">
                Este link está incompleto. Abra de novo o link do e-mail ou peça outro em "Esqueci minha senha".
              </Aviso>
            )}
            {erro && <Aviso tipo="erro">{erro}</Aviso>}
          </div>

          {token && (
            <form className="mt-4 grid gap-4" onSubmit={handleSubmit(onSubmit)} noValidate>
              <Campo id="novaSenha" rotulo="Senha nova" erro={errors.novaSenha?.message}>
                <div className="relative">
                  <input
                    id="novaSenha"
                    type={mostrarSenha ? "text" : "password"}
                    autoComplete="new-password"
                    className={`${classeCampo} pr-20`}
                    {...register("novaSenha")}
                  />
                  <button
                    type="button"
                    onClick={() => setMostrarSenha((atual) => !atual)}
                    className="absolute right-2 top-1/2 -translate-y-1/2 rounded px-2 py-1 text-xs font-semibold text-mata/60 hover:text-mata"
                  >
                    {mostrarSenha ? "Ocultar" : "Mostrar"}
                  </button>
                </div>
              </Campo>
              <Campo id="confirmacao" rotulo="Repita a senha nova" erro={errors.confirmacao?.message}>
                <input
                  id="confirmacao"
                  type={mostrarSenha ? "text" : "password"}
                  autoComplete="new-password"
                  className={classeCampo}
                  {...register("confirmacao")}
                />
              </Campo>
              <button className="mt-1 rounded-full bg-mata px-4 py-3 font-semibold text-white transition hover:bg-folha disabled:opacity-60" disabled={isSubmitting}>
                {isSubmitting ? "Salvando..." : "Salvar senha nova"}
              </button>
            </form>
          )}

          <p className="mt-6 text-center text-sm text-mata/65">
            <Link className="font-semibold text-mata underline" to="/esqueci-senha">
              Pedir um novo link
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
