import { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate, useParams } from "react-router-dom";
import { EscolherFotoPropriedade } from "../components/EscolherFotoPropriedade";
import { municipioService } from "../services/municipioService";
import { propriedadeService } from "../services/propriedadeService";
import type { Municipio, Propriedade } from "../types/domain";
import { comVirgula, mensagemDeErro } from "../utils/plantio";

const hectaresOpcional = z.preprocess((valor) => {
  if (valor === "" || valor === null || valor === undefined) return undefined;
  return typeof valor === "string" ? valor.replace(",", ".") : valor;
}, z.coerce.number({ invalid_type_error: "Use apenas números. Ex.: 12,5" }).positive("Informe um valor maior que zero.").optional());

const schema = z.object({
  nome: z.string().trim().min(3, "Informe o nome da propriedade (mínimo 3 letras)."),
  municipioId: z.string().min(1, "Escolha o município."),
  localizacao: z.string().optional(),
  areaTotal: hectaresOpcional,
  observacoes: z.string().optional(),
});

type FormValues = z.infer<typeof schema>;

const campo =
  "w-full rounded-lg border border-mata/15 bg-white px-4 py-3 text-mata outline-none transition placeholder:text-mata/35 hover:border-mata/30 focus:border-folha focus:ring-4 focus:ring-folha/15";
const rotulo = "mb-1.5 block text-sm font-semibold text-mata";

function ErroCampo({ mensagem }: { mensagem?: string }) {
  return mensagem ? (
    <p className="mt-1.5 text-sm text-red-700" role="alert">
      {mensagem}
    </p>
  ) : null;
}

function Secao({ numero, titulo, descricao, children }: { numero: number; titulo: string; descricao: string; children: React.ReactNode }) {
  return (
    <fieldset className="grid gap-5 border-t border-mata/10 pt-6 first:border-t-0 first:pt-0">
      <legend className="sr-only">{titulo}</legend>
      <div className="flex items-start gap-3">
        <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-mata text-sm font-semibold text-white">{numero}</span>
        <div>
          <h2 className="font-semibold text-xl text-mata">{titulo}</h2>
          <p className="text-sm text-mata/60">{descricao}</p>
        </div>
      </div>
      {children}
    </fieldset>
  );
}

function Sucesso({ propriedade }: { propriedade: Propriedade }) {
  return (
    <div className="mx-auto max-w-xl rounded-lg border border-folha/30 bg-white p-8 text-center">
      <span className="mx-auto flex h-16 w-16 items-center justify-center rounded-full bg-mata text-3xl text-white">✓</span>
      <h1 className="mt-5 text-2xl font-semibold text-mata">Propriedade cadastrada!</h1>
      <p className="mt-2 text-mata/70">
        <strong>{propriedade.nome}</strong> foi salva em {propriedade.municipioNome}.
      </p>
      <div className="mt-6 rounded-lg bg-[#f3f2ee] p-5 text-left">
        <p className="text-xs font-semibold text-terra">Próximo passo</p>
        <p className="mt-1 text-sm text-mata/80">
          Divida a propriedade em <strong>talhões</strong>, que são as áreas onde você planta. Cada talhão terá sua análise de solo e seus plantios.
        </p>
      </div>
      <div className="mt-6 flex flex-col gap-3 sm:flex-row sm:justify-center">
        <Link
          to={`/propriedades/${propriedade.id}/talhoes/novo`}
          className="rounded-full bg-mata px-6 py-3 text-sm font-semibold text-white transition hover:bg-folha"
        >
          Cadastrar primeiro talhão
        </Link>
        <Link to="/propriedades" className="rounded-full border border-mata/20 px-6 py-3 text-sm font-semibold text-mata transition hover:bg-neblina">
          Ver minhas propriedades
        </Link>
      </div>
    </div>
  );
}

export function PropriedadeFormPage() {
  const navigate = useNavigate();
  const { propriedadeId } = useParams();
  const editando = Boolean(propriedadeId);
  const [original, setOriginal] = useState<Propriedade | null>(null);
  const [foto, setFoto] = useState<string | undefined>();
  const [municipios, setMunicipios] = useState<Municipio[]>([]);
  const [carregandoMunicipios, setCarregandoMunicipios] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [salva, setSalva] = useState<Propriedade | null>(null);

  const {
    register,
    handleSubmit,
    reset,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({ resolver: zodResolver(schema), defaultValues: { municipioId: "" } });

  useEffect(() => {
    municipioService
      .listar()
      .then((dados) => setMunicipios(dados.filter((municipio) => municipio.ativo !== false).sort((a, b) => a.nome.localeCompare(b.nome))))
      .catch(() => setErro("Não foi possível carregar a lista de municípios. Recarregue a página."))
      .finally(() => setCarregandoMunicipios(false));
  }, []);

  useEffect(() => {
    if (!propriedadeId) return;
    propriedadeService
      .buscar(Number(propriedadeId))
      .then((propriedade) => {
        setOriginal(propriedade);
        setFoto(propriedade.foto ?? undefined);
        reset({
          nome: propriedade.nome,
          municipioId: String(propriedade.municipioId),
          localizacao: propriedade.localizacao ?? "",
          areaTotal: comVirgula(propriedade.areaTotal),
          observacoes: propriedade.observacoes ?? "",
        });
      })
      .catch(() => setErro("Não foi possível carregar a propriedade."));
  }, [propriedadeId, reset]);

  const municipioEscolhido = municipios.find((item) => String(item.id) === watch("municipioId"));

  async function onSubmit(valores: FormValues) {
    setErro(null);
    try {
      const dados = {
        nome: valores.nome.trim(),
        municipioId: Number(valores.municipioId),
        localizacao: valores.localizacao?.trim() || undefined,
        areaTotal: valores.areaTotal,
        observacoes: valores.observacoes?.trim() || undefined,
        foto: foto ?? null,
      };
      if (editando && original) {
        // Campos que saíram do formulário continuam com o valor que já estava salvo.
        await propriedadeService.atualizar(original.id, {
          ...dados,
          areaCultivavel: original.areaCultivavel,
          altitude: original.altitude,
          declividade: original.declividade,
        });
        navigate("/propriedades", { state: { mensagem: "Alterações salvas." } });
      } else {
        setSalva(await propriedadeService.criar(dados));
      }
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível salvar a propriedade. Verifique sua conexão e tente novamente."));
    }
  }

  if (salva) {
    return <Sucesso propriedade={salva} />;
  }

  return (
    <div>
      <nav className="mb-4 text-sm text-mata/60">
        <Link to="/propriedades" className="font-semibold text-terra hover:underline">
          Propriedades
        </Link>{" "}
        / {editando ? "Editar propriedade" : "Nova propriedade"}
      </nav>

      <div className="mb-8">
        <h1 className="text-xl font-semibold text-mata md:text-2xl">{editando ? "Editar propriedade" : "Nova propriedade"}</h1>
        <p className="mt-2 max-w-2xl text-mata/70">
          {editando ? "Altere os dados ou a foto do seu sítio." : "Preencha os dados abaixo para cadastrar seu sítio ou fazenda."}
        </p>
      </div>

      <div className="grid items-start gap-6 lg:grid-cols-[minmax(0,1fr)_320px]">
        <form onSubmit={handleSubmit(onSubmit)} className="grid gap-8 rounded-lg border border-mata/10 bg-white p-6 md:p-8" noValidate>
          {erro && (
            <div className="rounded-lg border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700" role="alert">
              {erro}
            </div>
          )}

          <Secao numero={1} titulo="Identificação" descricao="Como a propriedade é conhecida e onde fica.">
            <div>
              <label className={rotulo} htmlFor="nome">
                Nome da propriedade <span className="text-terra">*</span>
              </label>
              <input id="nome" autoFocus placeholder="Ex.: Sítio Boa Vista" className={campo} {...register("nome")} />
              <ErroCampo mensagem={errors.nome?.message} />
            </div>

            <div className="grid gap-5 md:grid-cols-2">
              <div>
                <label className={rotulo} htmlFor="municipioId">
                  Município <span className="text-terra">*</span>
                </label>
                <select id="municipioId" className={campo} disabled={carregandoMunicipios} {...register("municipioId")}>
                  <option value="">{carregandoMunicipios ? "Carregando..." : "Selecione o município"}</option>
                  {municipios.map((municipio) => (
                    <option key={municipio.id} value={municipio.id}>
                      {municipio.nome} - {municipio.estado}
                    </option>
                  ))}
                </select>
                <ErroCampo mensagem={errors.municipioId?.message} />
                {municipioEscolhido?.regiaoAgricolaNome && (
                  <p className="mt-1.5 text-xs text-mata/60">
                    Região agrícola:{" "}
                    {municipioEscolhido.regiaoAgricolaNome
                      .toLowerCase()
                      .split("_")
                      .map((parte) => parte.charAt(0).toUpperCase() + parte.slice(1))
                      .join(" ")}
                  </p>
                )}
              </div>
              <div>
                <label className={rotulo} htmlFor="localizacao">
                  Comunidade ou referência <span className="font-normal text-mata/45">(opcional)</span>
                </label>
                <input id="localizacao" placeholder="Ex.: Córrego Alegre, km 12" className={campo} {...register("localizacao")} />
              </div>
            </div>
          </Secao>

          <Secao numero={2} titulo="Foto" descricao="Escolha uma imagem parecida com o seu sítio ou use uma foto sua. É opcional.">
            <EscolherFotoPropriedade valor={foto} onChange={setFoto} />
          </Secao>

          <Secao numero={3} titulo="Tamanho" descricao="Quantos hectares tem a propriedade.">
            <div className="md:w-1/2">
              <label className={rotulo} htmlFor="areaTotal">
                Hectares
              </label>
              <div className="relative">
                <input id="areaTotal" inputMode="decimal" placeholder="Ex.: 12,5" className={`${campo} pr-12`} {...register("areaTotal")} />
                <span className="pointer-events-none absolute right-4 top-1/2 -translate-y-1/2 text-sm text-mata/45">ha</span>
              </div>
              <p className="mt-1.5 text-xs text-mata/55">1 hectare = 10.000 m², mais ou menos um campo de futebol.</p>
              <ErroCampo mensagem={errors.areaTotal?.message} />
            </div>
          </Secao>

          <Secao numero={4} titulo="Observações" descricao="Qualquer informação que ajude a lembrar da propriedade.">
            <textarea
              id="observacoes"
              rows={3}
              placeholder="Ex.: acesso pela estrada de terra; nascente no fundo do terreno."
              className={campo}
              {...register("observacoes")}
            />
          </Secao>

          <div className="flex flex-col-reverse gap-3 border-t border-mata/10 pt-6 sm:flex-row sm:justify-end">
            <button
              type="button"
              onClick={() => navigate("/propriedades")}
              className="rounded-full border border-mata/20 px-6 py-3 text-sm font-semibold text-mata transition hover:bg-neblina"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="rounded-full bg-mata px-8 py-3 text-sm font-semibold text-white transition hover:bg-folha disabled:translate-y-0 disabled:opacity-60"
            >
              {isSubmitting ? "Salvando..." : editando ? "Salvar alterações" : "Salvar propriedade"}
            </button>
          </div>
        </form>

        <aside className="relative hidden overflow-hidden rounded-lg bg-mata p-6 text-neblina lg:sticky lg:top-10 lg:block">
          <svg className="pointer-events-none absolute -bottom-6 -right-6 h-40 w-40 text-folha opacity-25" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path
              d="M12 21V10m0 0C8 10 5 8 4 4c4 0 7 2 8 6Zm0 0c4 0 7-2 8-6-4 0-7 2-8 6Z"
              stroke="currentColor"
              strokeWidth="1.2"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
          </svg>
          <p className="text-xs font-semibold text-neblina/60">Como funciona</p>
          <ol className="relative mt-4 grid gap-4">
            {[
              ["Propriedade", "O sítio ou fazenda como um todo."],
              ["Talhões", "As áreas de plantio dentro dela."],
              ["Análise e plantio", "Laudo de solo e o que foi plantado em cada talhão."],
            ].map(([titulo, texto], indice) => (
              <li key={titulo} className="flex gap-3">
                <span
                  className={`flex h-7 w-7 shrink-0 items-center justify-center rounded-full text-xs font-semibold ${
                    indice === 0 ? "bg-folha text-white" : "bg-white/10 text-neblina/70"
                  }`}
                >
                  {indice + 1}
                </span>
                <div>
                  <p className={`font-semibold ${indice === 0 ? "text-white" : "text-neblina/80"}`}>{titulo}</p>
                  <p className="text-sm text-neblina/60">{texto}</p>
                </div>
              </li>
            ))}
          </ol>
          <p className="relative mt-6 rounded-lg bg-white/10 p-4 text-sm text-neblina/80">
            Você está no passo <strong className="text-white">1</strong>. Depois de salvar, já pode cadastrar os talhões.
          </p>
        </aside>
      </div>
    </div>
  );
}
