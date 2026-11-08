import { useEffect, useMemo, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { PageHeader } from "../components/PageHeader";
import { culturaService } from "../services/culturaService";
import { plantioService } from "../services/plantioService";
import { propriedadeService } from "../services/propriedadeService";
import type { Cultura, PropriedadeComTalhoes, TalhaoResumo } from "../types/domain";
import { hojeIso, mensagemDeErro, somarDias } from "../utils/plantio";

const numeroOpcional = (mensagem: string) =>
  z.preprocess((valor) => {
    if (valor === "" || valor === null || valor === undefined) return undefined;
    return typeof valor === "string" ? valor.replace(",", ".") : valor;
  }, z.coerce.number().positive(mensagem).optional());

/** Culturas cuja adubação de produção, no Manual do Incaper, depende de quanto se espera colher. */
function unidadeProdutividade(nomeCultura?: string): { unidade: string; dica: string; exemplo: string } | null {
  const nome = (nomeCultura ?? "").normalize("NFD").replace(/[̀-ͯ]/g, "").toLowerCase();
  if (nome.includes("cafe")) {
    return {
      unidade: "sacas por hectare",
      dica: "Sacas de 60 kg de café beneficiado. Use a média das últimas colheitas.",
      exemplo: "Ex.: 35",
    };
  }
  if (nome.includes("banana")) {
    return {
      unidade: "toneladas por hectare por ano",
      dica: "Peso dos cachos colhidos em um ano. Se não souber, deixe em branco.",
      exemplo: "Ex.: 20",
    };
  }
  return null;
}

const schema = z
  .object({
    propriedadeId: z.string().min(1, "Escolha a propriedade."),
    talhaoId: z.string().min(1, "Escolha o talhão."),
    culturaId: z.string().min(1, "Escolha a cultura."),
    dataInicio: z.string().min(1, "Informe a data do plantio."),
    dataPrevisaoColheita: z.string().optional(),
    areaPlantada: numeroOpcional("A área deve ser maior que zero."),
    produtividadeEsperada: numeroOpcional("A produtividade deve ser maior que zero."),
    observacoes: z.string().optional(),
  })
  .refine((dados) => !dados.dataPrevisaoColheita || dados.dataPrevisaoColheita >= dados.dataInicio, {
    message: "A colheita não pode ser antes do plantio.",
    path: ["dataPrevisaoColheita"],
  });

type FormValues = z.infer<typeof schema>;

const campo = "w-full rounded-lg border border-mata/15 bg-white px-4 py-3 text-mata outline-none transition focus:border-folha focus:ring-2 focus:ring-folha/20 disabled:bg-[#f3f2ee]";
const rotulo = "mb-1.5 block text-sm font-semibold text-mata";

function ErroCampo({ mensagem }: { mensagem?: string }) {
  return mensagem ? <p className="mt-1 text-sm text-red-700">{mensagem}</p> : null;
}

/** Culturas plantadas agora no talhão, juntas (ex.: "Café arábica, Banana-nanica"). */
function culturasDoTalhao(talhao: TalhaoResumo) {
  return talhao.plantiosAtuais?.length ? talhao.plantiosAtuais.map((p) => p.culturaNome).join(", ") : talhao.culturaAtual;
}

export function PlantioFormPage() {
  const navigate = useNavigate();
  const { plantioId } = useParams();
  const [parametros] = useSearchParams();
  const editando = Boolean(plantioId);

  const [propriedades, setPropriedades] = useState<PropriedadeComTalhoes[]>([]);
  const [culturas, setCulturas] = useState<Cultura[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [previsaoEditada, setPrevisaoEditada] = useState(false);

  const {
    register,
    handleSubmit,
    reset,
    setValue,
    watch,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { propriedadeId: "", talhaoId: "", culturaId: "", dataInicio: hojeIso(), dataPrevisaoColheita: "" },
  });

  const propriedadeId = watch("propriedadeId");
  const talhaoId = watch("talhaoId");
  const culturaId = watch("culturaId");
  const dataInicio = watch("dataInicio");

  useEffect(() => {
    let ativo = true;
    Promise.all([propriedadeService.listarMinhasComTalhoes(), culturaService.listar(), plantioId ? plantioService.buscar(Number(plantioId)) : null])
      .then(([propriedadesData, culturasData, plantio]) => {
        if (!ativo) return;
        setPropriedades(propriedadesData);
        setCulturas(culturasData);

        if (plantio) {
          setPrevisaoEditada(true);
          reset({
            propriedadeId: String(plantio.propriedadeId),
            talhaoId: String(plantio.talhaoId),
            culturaId: String(plantio.culturaId),
            dataInicio: plantio.dataInicio,
            dataPrevisaoColheita: plantio.dataPrevisaoColheita ?? "",
            areaPlantada: plantio.areaPlantada,
            produtividadeEsperada: plantio.produtividadeEsperada,
            observacoes: plantio.observacoes ?? "",
          });
          return;
        }

        // Vindo de um talhão específico (?talhaoId=), já deixa ele selecionado
        const talhaoInicial = parametros.get("talhaoId");
        const dono = propriedadesData.find((item) => item.talhoes.some((talhao) => String(talhao.id) === talhaoInicial));
        if (dono && talhaoInicial) {
          setValue("propriedadeId", String(dono.id));
          setValue("talhaoId", talhaoInicial);
        } else if (propriedadesData.length === 1) {
          setValue("propriedadeId", String(propriedadesData[0].id));
        }

        // Vindo de uma sugestão de "O que plantar?" (?culturaId=)
        const culturaInicial = parametros.get("culturaId");
        if (culturaInicial && culturasData.some((cultura) => String(cultura.id) === culturaInicial)) {
          setValue("culturaId", culturaInicial);
        }
      })
      .catch(() => ativo && setErro("Não foi possível carregar os dados do formulário."))
      .finally(() => ativo && setCarregando(false));
    return () => {
      ativo = false;
    };
  }, [plantioId, parametros, reset, setValue]);

  const propriedadeSelecionada = propriedades.find((item) => String(item.id) === propriedadeId);
  const talhoes = propriedadeSelecionada?.talhoes ?? [];
  const talhaoSelecionado = talhoes.find((item) => String(item.id) === talhaoId);
  const culturaSelecionada = useMemo(() => culturas.find((item) => String(item.id) === culturaId), [culturas, culturaId]);
  const produtividade = unidadeProdutividade(culturaSelecionada?.nome);

  // Previsão de colheita sugerida pelo ciclo da cultura, até o usuário alterar manualmente
  useEffect(() => {
    if (previsaoEditada || !dataInicio || !culturaSelecionada?.cicloDias) return;
    setValue("dataPrevisaoColheita", somarDias(dataInicio, culturaSelecionada.cicloDias));
  }, [culturaSelecionada, dataInicio, previsaoEditada, setValue]);

  async function onSubmit(valores: FormValues) {
    setErro(null);
    const payload = {
      culturaId: Number(valores.culturaId),
      dataInicio: valores.dataInicio,
      dataPrevisaoColheita: valores.dataPrevisaoColheita || undefined,
      areaPlantada: valores.areaPlantada,
      // Só vale para café e banana: se a cultura mudou para outra, não envia.
      produtividadeEsperada: produtividade ? valores.produtividadeEsperada : undefined,
      observacoes: valores.observacoes?.trim() || undefined,
    };
    try {
      const salvo = editando
        ? await plantioService.atualizar(Number(plantioId), payload)
        : await plantioService.criar(Number(valores.talhaoId), payload);
      navigate(`/plantios/${salvo.id}`, { state: { mensagem: editando ? "Plantio atualizado." : "Plantio registrado com sucesso!" } });
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível salvar o plantio. Confira os dados e tente novamente."));
    }
  }

  const semTalhoes = !carregando && propriedades.every((item) => item.talhoes.length === 0);

  return (
    <div className="max-w-3xl">
      <PageHeader
        title={editando ? "Editar plantio" : "Novo plantio"}
        subtitle="Informe o que foi plantado e onde. A previsão de colheita é calculada pelo ciclo da cultura."
      />

      {carregando && <div className="h-80 animate-pulse rounded-lg bg-mata/5" />}

      {!carregando && semTalhoes && (
        <div className="rounded-lg border border-amber-200 bg-amber-50 p-6 text-sm text-amber-900">
          Para registrar um plantio, primeiro cadastre uma propriedade e pelo menos um talhão.
          <Link to="/propriedades" className="mt-3 block font-semibold underline">
            Ir para propriedades
          </Link>
        </div>
      )}

      {!carregando && !semTalhoes && (
        <form onSubmit={handleSubmit(onSubmit)} className="grid gap-5 rounded-lg border border-mata/10 bg-white p-6" noValidate>
          {erro && <div className="rounded-lg bg-red-50 px-4 py-3 text-sm text-red-700">{erro}</div>}

          <div className="grid gap-5 md:grid-cols-2">
            <div>
              <label className={rotulo} htmlFor="propriedadeId">
                Propriedade
              </label>
              <select
                id="propriedadeId"
                className={campo}
                disabled={editando}
                {...register("propriedadeId", { onChange: () => setValue("talhaoId", "") })}
              >
                <option value="">Selecione</option>
                {propriedades.map((item) => (
                  <option key={item.id} value={item.id}>
                    {item.nome}
                  </option>
                ))}
              </select>
              <ErroCampo mensagem={errors.propriedadeId?.message} />
            </div>

            <div>
              <label className={rotulo} htmlFor="talhaoId">
                Talhão
              </label>
              <select id="talhaoId" className={campo} disabled={editando || !propriedadeSelecionada} {...register("talhaoId")}>
                <option value="">{propriedadeSelecionada ? "Selecione" : "Escolha a propriedade primeiro"}</option>
                {talhoes.map((item) => (
                  <option key={item.id} value={item.id}>
                    {item.nome}
                    {culturasDoTalhao(item) ? ` (com ${culturasDoTalhao(item)})` : ""}
                  </option>
                ))}
              </select>
              <ErroCampo mensagem={errors.talhaoId?.message} />
              {talhaoSelecionado && culturasDoTalhao(talhaoSelecionado) && !editando && (
                <p className="mt-1 text-xs text-amber-700">Este talhão já tem {culturasDoTalhao(talhaoSelecionado)} em andamento.</p>
              )}
            </div>
          </div>

          <div>
            <label className={rotulo} htmlFor="culturaId">
              Cultura
            </label>
            <select id="culturaId" className={campo} {...register("culturaId")}>
              <option value="">Selecione</option>
              {culturas.map((item) => (
                <option key={item.id} value={item.id}>
                  {item.nome}
                </option>
              ))}
            </select>
            <ErroCampo mensagem={errors.culturaId?.message} />
            {culturaSelecionada?.cicloDias && (
              <p className="mt-1 text-xs text-mata/60">Ciclo médio: {culturaSelecionada.cicloDias} dias.</p>
            )}
          </div>

          <div className="grid gap-5 md:grid-cols-2">
            <div>
              <label className={rotulo} htmlFor="dataInicio">
                Data do plantio
              </label>
              <input id="dataInicio" type="date" className={campo} {...register("dataInicio")} />
              <ErroCampo mensagem={errors.dataInicio?.message} />
            </div>
            <div>
              <label className={rotulo} htmlFor="dataPrevisaoColheita">
                Previsão de colheita
              </label>
              <input
                id="dataPrevisaoColheita"
                type="date"
                className={campo}
                {...register("dataPrevisaoColheita", { onChange: () => setPrevisaoEditada(true) })}
              />
              <ErroCampo mensagem={errors.dataPrevisaoColheita?.message} />
              {!previsaoEditada && culturaSelecionada?.cicloDias && (
                <p className="mt-1 text-xs text-mata/60">Calculada pelo ciclo da cultura. Você pode ajustar.</p>
              )}
            </div>
          </div>

          <div className="md:w-1/2">
            <label className={rotulo} htmlFor="areaPlantada">
              Área plantada <span className="font-normal text-mata/50">(hectares, opcional)</span>
            </label>
            <input id="areaPlantada" inputMode="decimal" placeholder="Ex.: 1,5" className={campo} {...register("areaPlantada")} />
            <ErroCampo mensagem={errors.areaPlantada?.message} />
            {talhaoSelecionado?.area && <p className="mt-1 text-xs text-mata/60">O talhão tem {talhaoSelecionado.area} ha.</p>}
          </div>

          {produtividade && (
            <div className="md:w-1/2">
              <label className={rotulo} htmlFor="produtividadeEsperada">
                Quanto você espera colher? <span className="font-normal text-mata/50">({produtividade.unidade}, opcional)</span>
              </label>
              <input
                id="produtividadeEsperada"
                inputMode="decimal"
                placeholder={produtividade.exemplo}
                className={campo}
                {...register("produtividadeEsperada")}
              />
              <ErroCampo mensagem={errors.produtividadeEsperada?.message} />
              <p className="mt-1 text-xs text-mata/60">
                {produtividade.dica} Com essa informação, o resultado da análise de solo mostra a adubação da lavoura em produção.
              </p>
            </div>
          )}

          <div>
            <label className={rotulo} htmlFor="observacoes">
              Observações <span className="font-normal text-mata/50">(opcional)</span>
            </label>
            <textarea
              id="observacoes"
              rows={3}
              placeholder="Ex.: variedade, espaçamento, origem das mudas..."
              className={campo}
              {...register("observacoes")}
            />
          </div>

          <div className="flex flex-col-reverse gap-3 sm:flex-row sm:justify-end">
            <button
              type="button"
              onClick={() => navigate(-1)}
              className="rounded-full border border-mata/20 px-6 py-3 text-sm font-semibold text-mata transition hover:bg-neblina"
            >
              Cancelar
            </button>
            <button
              type="submit"
              disabled={isSubmitting}
              className="rounded-full bg-mata px-6 py-3 text-sm font-semibold text-white transition hover:bg-folha disabled:opacity-60"
            >
              {isSubmitting ? "Salvando..." : editando ? "Salvar alterações" : "Registrar plantio"}
            </button>
          </div>
        </form>
      )}
    </div>
  );
}
