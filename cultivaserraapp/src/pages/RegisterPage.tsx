import { useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate } from "react-router-dom";
import { Aviso, Campo, classeCampo } from "../components/Formulario";
import { CarrosselAcesso } from "../components/CarrosselAcesso";
import logo from "../images/logo-icone.png";
import { authService } from "../services/authService";
import { mensagemDeErro } from "../utils/plantio";

const schema = z
  .object({
    nome: z.string().trim().min(3, "Informe seu nome."),
    email: z.string().trim().email("Informe um e-mail válido."),
    senha: z.string().min(6, "A senha precisa ter pelo menos 6 caracteres."),
    confirmarSenha: z.string(),
    perfil: z.enum(["AGRICULTOR", "AGRONOMO"]),
  })
  .refine((dados) => dados.senha === dados.confirmarSenha, {
    message: "As senhas não são iguais.",
    path: ["confirmarSenha"],
  });

type FormValues = z.infer<typeof schema>;

const perfis = [
  { valor: "AGRICULTOR" as const, titulo: "Produtor rural", texto: "Cuido da minha propriedade." },
  { valor: "AGRONOMO" as const, titulo: "Técnico ou agrônomo", texto: "Acompanho propriedades." },
];

export function RegisterPage() {
  const navigate = useNavigate();
  const [erro, setErro] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { perfil: "AGRICULTOR" },
  });
  const perfilEscolhido = watch("perfil");

  async function onSubmit({ confirmarSenha: _confirmar, ...values }: FormValues) {
    setErro(null);
    try {
      await authService.registrar(values);
      navigate("/login", { state: { mensagem: "Conta criada! Entre com seu e-mail e senha." } });
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível criar a conta. Tente novamente."));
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

          <h1 className="text-2xl font-semibold">Criar conta</h1>
          <p className="mt-1 text-sm text-mata/60">É grátis e leva menos de um minuto.</p>

          {erro && (
            <div className="mt-5">
              <Aviso tipo="erro">{erro}</Aviso>
            </div>
          )}

          <form className="mt-5 grid gap-4" onSubmit={handleSubmit(onSubmit)} noValidate>
            <Campo id="nome" rotulo="Nome" erro={errors.nome?.message}>
              <input id="nome" autoComplete="name" className={classeCampo} placeholder="Ex.: João da Silva" {...register("nome")} />
            </Campo>
            <Campo id="email" rotulo="E-mail" erro={errors.email?.message}>
              <input id="email" type="email" autoComplete="email" className={classeCampo} placeholder="seu@email.com" {...register("email")} />
            </Campo>
            <div className="grid gap-4 sm:grid-cols-2">
              <Campo id="senha" rotulo="Senha" dica="Mínimo 6 caracteres." erro={errors.senha?.message}>
                <input id="senha" type="password" autoComplete="new-password" className={classeCampo} {...register("senha")} />
              </Campo>
              <Campo id="confirmarSenha" rotulo="Repita a senha" erro={errors.confirmarSenha?.message}>
                <input id="confirmarSenha" type="password" autoComplete="new-password" className={classeCampo} {...register("confirmarSenha")} />
              </Campo>
            </div>

            <fieldset>
              <legend className="mb-1 text-sm font-semibold">Você é</legend>
              <div className="grid gap-2 sm:grid-cols-2">
                {perfis.map((perfil) => (
                  <label
                    key={perfil.valor}
                    className={`cursor-pointer rounded-md border p-3 transition ${
                      perfilEscolhido === perfil.valor ? "border-mata bg-mata/5 ring-1 ring-mata" : "border-black/15 bg-white hover:border-black/30"
                    }`}
                  >
                    <input type="radio" value={perfil.valor} className="sr-only" {...register("perfil")} />
                    <span className="block text-sm font-semibold">{perfil.titulo}</span>
                    <span className="block text-xs text-mata/55">{perfil.texto}</span>
                  </label>
                ))}
              </div>
            </fieldset>

            <button className="mt-1 rounded-full bg-mata px-4 py-3 font-semibold text-white transition hover:bg-folha disabled:opacity-60" disabled={isSubmitting}>
              {isSubmitting ? "Criando conta..." : "Criar conta"}
            </button>
          </form>

          <p className="mt-6 text-center text-sm text-mata/65">
            Já tem conta?{" "}
            <Link className="font-semibold text-mata underline" to="/login">
              Entrar
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
