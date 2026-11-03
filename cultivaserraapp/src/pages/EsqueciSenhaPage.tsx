import { useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link } from "react-router-dom";
import { Aviso, Campo, classeCampo } from "../components/Formulario";
import { CarrosselAcesso } from "../components/CarrosselAcesso";
import { authService } from "../services/authService";
import logo from "../images/logo-icone.png";
import { mensagemDeErro } from "../utils/plantio";

const schema = z.object({
  email: z.string().trim().email("Informe um e-mail válido."),
});

type FormValues = z.infer<typeof schema>;

export function EsqueciSenhaPage() {
  const [enviado, setEnviado] = useState<string | null>(null);
  const [erro, setErro] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  async function onSubmit(values: FormValues) {
    setErro(null);
    try {
      const { mensagem } = await authService.esqueciSenha(values.email);
      setEnviado(mensagem);
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível enviar agora. Tente de novo em alguns minutos."));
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

          <h1 className="text-2xl font-semibold">Esqueci minha senha</h1>
          <p className="mt-1 text-sm text-mata/60">
            Digite o e-mail da sua conta. Vamos mandar um link para você criar uma senha nova.
          </p>

          <div className="mt-5 grid gap-2">
            {enviado && <Aviso tipo="sucesso">{enviado}</Aviso>}
            {erro && <Aviso tipo="erro">{erro}</Aviso>}
          </div>

          {!enviado && (
            <form className="mt-4 grid gap-4" onSubmit={handleSubmit(onSubmit)} noValidate>
              <Campo id="email" rotulo="E-mail" erro={errors.email?.message}>
                <input id="email" type="email" autoComplete="email" className={classeCampo} placeholder="seu@email.com" {...register("email")} />
              </Campo>
              <button className="mt-1 rounded-full bg-mata px-4 py-3 font-semibold text-white transition hover:bg-folha disabled:opacity-60" disabled={isSubmitting}>
                {isSubmitting ? "Enviando..." : "Enviar link"}
              </button>
            </form>
          )}

          {enviado && (
            <p className="mt-4 text-sm leading-6 text-mata/65">
              O link vale por 1 hora. Não chegou? Espere alguns minutos e confira a caixa de spam.
            </p>
          )}

          <p className="mt-6 text-center text-sm text-mata/65">
            Lembrou a senha?{" "}
            <Link className="font-semibold text-mata underline" to="/login">
              Voltar para o login
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
