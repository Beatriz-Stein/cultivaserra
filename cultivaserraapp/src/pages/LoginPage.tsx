import { useState } from "react";
import { isAxiosError } from "axios";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useLocation, useNavigate } from "react-router-dom";
import { Aviso, Campo, classeCampo } from "../components/Formulario";
import { useAuth } from "../hooks/useAuth";
import { CarrosselAcesso } from "../components/CarrosselAcesso";
import logo from "../images/logo-icone.png";
import { mensagemDeErro } from "../utils/plantio";

const schema = z.object({
  email: z.string().trim().email("Informe um e-mail válido."),
  senha: z.string().min(6, "A senha tem pelo menos 6 caracteres."),
});

type FormValues = z.infer<typeof schema>;

export function LoginPage() {
  const navigate = useNavigate();
  const location = useLocation();
  const { login } = useAuth();
  const [erro, setErro] = useState<string | null>(null);
  const [mostrarSenha, setMostrarSenha] = useState(false);
  const mensagemCadastro = (location.state as { mensagem?: string } | null)?.mensagem;
  const sessaoExpirada = new URLSearchParams(location.search).get("sessao") === "expirada";
  const {
    register,
    handleSubmit,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema) });

  async function onSubmit(values: FormValues) {
    setErro(null);
    try {
      await login(values.email, values.senha);
      navigate("/dashboard");
    } catch (falha) {
      // Sem resposta (servidor desligado, sem internet) não é senha errada: avisar o problema certo.
      if (isAxiosError(falha) && !falha.response) {
        setErro("Não foi possível conectar ao servidor. Confira sua internet e tente de novo em instantes.");
        return;
      }
      const mensagem = mensagemDeErro(falha, "");
      setErro(
        mensagem === "Credenciais inválidas." || !mensagem
          ? "E-mail ou senha incorretos. Confira e tente de novo."
          : mensagem,
      );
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

          <h1 className="text-2xl font-semibold">Entrar</h1>
          <p className="mt-1 text-sm text-mata/60">Acesse o acompanhamento da sua propriedade.</p>

          <div className="mt-5 grid gap-2">
            {mensagemCadastro && <Aviso tipo="sucesso">{mensagemCadastro}</Aviso>}
            {sessaoExpirada && !erro && <Aviso tipo="erro">Sua sessão expirou. Entre de novo para continuar.</Aviso>}
            {erro && <Aviso tipo="erro">{erro}</Aviso>}
          </div>

          <form className="mt-4 grid gap-4" onSubmit={handleSubmit(onSubmit)} noValidate>
            <Campo id="email" rotulo="E-mail" erro={errors.email?.message}>
              <input id="email" type="email" autoComplete="email" className={classeCampo} placeholder="seu@email.com" {...register("email")} />
            </Campo>
            <Campo id="senha" rotulo="Senha" erro={errors.senha?.message}>
              <div className="relative">
                <input
                  id="senha"
                  type={mostrarSenha ? "text" : "password"}
                  autoComplete="current-password"
                  className={`${classeCampo} pr-20`}
                  {...register("senha")}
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
            <Link to="/esqueci-senha" className="-mt-2 justify-self-end text-sm font-semibold text-mata/70 underline hover:text-mata">
              Esqueci minha senha
            </Link>
            <button className="mt-1 rounded-full bg-mata px-4 py-3 font-semibold text-white transition hover:bg-folha disabled:opacity-60" disabled={isSubmitting}>
              {isSubmitting ? "Entrando..." : "Entrar"}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-mata/65">
            Ainda não tem conta?{" "}
            <Link className="font-semibold text-mata underline" to="/registrar">
              Criar conta
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
