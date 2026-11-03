import { useEffect, useState } from "react";
import { useForm } from "react-hook-form";
import { z } from "zod";
import { zodResolver } from "@hookform/resolvers/zod";
import { Link, useLocation, useNavigate, useParams } from "react-router-dom";
import { Aviso, Campo, Migalhas, Secao, classeBotaoPrimario, classeBotaoSecundario, classeCampo } from "../components/Formulario";
import { analiseSoloService } from "../services/analiseSoloService";
import { comVirgula, hojeIso, mensagemDeErro } from "../utils/plantio";

const optionalNumber = z.preprocess((value) => {
  if (value === "" || value === null || value === undefined) {
    return undefined;
  }
  if (typeof value === "string") {
    return value.replace(",", ".");
  }
  return value;
}, z.coerce.number({ invalid_type_error: "Use apenas números. Ex.: 5,6" }).min(0, "O valor não pode ser negativo.").optional());

const optionalString = z.preprocess((value) => {
  if (value === "" || value === null || value === undefined) {
    return undefined;
  }
  return value;
}, z.string().optional());

const schema = z.object({
  dataAnalise: z.string().min(1, "Informe a data em que a análise foi feita."),
  ph: optionalNumber,
  materiaOrganica: optionalNumber,
  fosforo: optionalNumber,
  potassio: optionalNumber,
  calcio: optionalNumber,
  magnesio: optionalNumber,
  enxofre: optionalNumber,
  aluminio: optionalNumber,
  hAl: optionalNumber,
  sodio: optionalNumber,
  pRem: optionalNumber,
  textura: optionalString,
  profundidade: optionalString,
  observacoes: optionalString,
  arquivoLaudo: optionalString,
});

type FormValues = z.infer<typeof schema>;
type CampoNumerico = Exclude<keyof FormValues, "dataAnalise" | "textura" | "profundidade" | "observacoes" | "arquivoLaudo">;

const acidez: Array<{ chave: CampoNumerico; rotulo: string; unidade?: string; dica: string; exemplo: string }> = [
  { chave: "ph", rotulo: "pH", dica: 'No laudo: "pH em água". O ideal fica entre 6,0 e 7,0.', exemplo: "5,6" },
  { chave: "aluminio", rotulo: "Alumínio (Al)", unidade: "cmolc/dm³", dica: "Quanto menor, melhor. A partir de 0,3 já prejudica as raízes.", exemplo: "0,2" },
  { chave: "hAl", rotulo: "Acidez potencial (H + Al)", unidade: "cmolc/dm³", dica: 'No laudo aparece como "H+Al".', exemplo: "3,5" },
];

const nutrientes: Array<{ chave: CampoNumerico; rotulo: string; unidade: string; dica: string; exemplo: string }> = [
  { chave: "materiaOrganica", rotulo: "Matéria orgânica (MO)", unidade: "dag/kg", dica: "Mesmo valor em %. Bom: acima de 3.", exemplo: "2,5" },
  { chave: "fosforo", rotulo: "Fósforo (P)", unidade: "mg/dm³", dica: "Forma raízes, flores e frutos.", exemplo: "12" },
  { chave: "potassio", rotulo: "Potássio (K)", unidade: "mg/dm³", dica: "Bom: acima de 150 (hortaliças: 200).", exemplo: "90" },
  { chave: "calcio", rotulo: "Cálcio (Ca)", unidade: "cmolc/dm³", dica: "Bom: acima de 4.", exemplo: "2,5" },
  { chave: "magnesio", rotulo: "Magnésio (Mg)", unidade: "cmolc/dm³", dica: "Bom: acima de 1.", exemplo: "0,8" },
  { chave: "enxofre", rotulo: "Enxofre (S)", unidade: "mg/dm³", dica: "Se não vier no laudo, deixe em branco.", exemplo: "8" },
  { chave: "sodio", rotulo: "Sódio (Na)", unidade: "mg/dm³", dica: "Se não vier no laudo, deixe em branco.", exemplo: "8" },
  { chave: "pRem", rotulo: "Fósforo remanescente (P-rem)", unidade: "mg/L", dica: "Ajuda a interpretar o fósforo.", exemplo: "30" },
];

export function AnaliseSoloFormPage() {
  const navigate = useNavigate();
  const { talhaoId, analiseSoloId } = useParams();
  const leitura = useLocation().state as { conferirLeitura?: boolean; avisos?: string[] } | null;
  const [talhaoDaAnaliseId, setTalhaoDaAnaliseId] = useState<string | undefined>(talhaoId);
  const [erro, setErro] = useState<string | null>(null);
  const {
    register,
    handleSubmit,
    reset,
    formState: { errors, isSubmitting },
  } = useForm<FormValues>({
    resolver: zodResolver(schema),
    defaultValues: { dataAnalise: hojeIso(), profundidade: "0-20" },
  });

  useEffect(() => {
    if (!analiseSoloId) return;

    analiseSoloService
      .buscar(Number(analiseSoloId))
      .then((analise) => {
        setTalhaoDaAnaliseId(String(analise.talhaoId));
        reset({
          dataAnalise: analise.dataAnalise,
          ph: comVirgula(analise.ph),
          materiaOrganica: comVirgula(analise.materiaOrganica),
          fosforo: comVirgula(analise.fosforo),
          potassio: comVirgula(analise.potassio),
          calcio: comVirgula(analise.calcio),
          magnesio: comVirgula(analise.magnesio),
          enxofre: comVirgula(analise.enxofre),
          aluminio: comVirgula(analise.aluminio),
          hAl: comVirgula(analise.hAl),
          sodio: comVirgula(analise.sodio),
          pRem: comVirgula(analise.pRem),
          textura: analise.textura,
          profundidade: analise.profundidade,
          observacoes: analise.observacoes,
          arquivoLaudo: analise.arquivoLaudo,
        });
        setErro(null);
      })
      .catch(() => setErro("Não foi possível carregar a análise de solo."));
  }, [analiseSoloId, reset]);

  async function onSubmit(values: FormValues) {
    if (!talhaoDaAnaliseId && !analiseSoloId) return;
    setErro(null);

    try {
      if (analiseSoloId) {
        await analiseSoloService.atualizar(Number(analiseSoloId), values);
        navigate(`/analises-solo/${analiseSoloId}/fertilidade`);
      } else if (talhaoDaAnaliseId) {
        const salva = await analiseSoloService.criar(Number(talhaoDaAnaliseId), values);
        navigate(`/analises-solo/${salva.id}/fertilidade`);
      }
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível salvar a análise. Confira os valores e tente novamente."));
    }
  }

  // Na conferência da leitura da IA, cancelar descarta a análise que a leitura criou.
  async function cancelar() {
    if (!leitura?.conferirLeitura || !analiseSoloId) {
      navigate(voltarPara);
      return;
    }
    if (!window.confirm("Descartar esta leitura do laudo? Os valores lidos serão apagados e você pode enviar o laudo de novo.")) return;
    try {
      await analiseSoloService.remover(Number(analiseSoloId));
      navigate(voltarPara, { replace: true });
    } catch (falha) {
      setErro(mensagemDeErro(falha, "Não foi possível descartar a leitura. Tente de novo."));
    }
  }

  const voltarPara = talhaoDaAnaliseId ? `/talhoes/${talhaoDaAnaliseId}/analises-solo` : "/propriedades";

  return (
    <div className="mx-auto max-w-3xl">
      <Migalhas
        itens={[
          { rotulo: "Propriedades", para: "/propriedades" },
          { rotulo: "Análises do talhão", para: voltarPara },
          { rotulo: analiseSoloId ? "Editar análise" : "Nova análise" },
        ]}
      />
      <h1 className="text-xl font-semibold text-mata md:text-2xl">
        {leitura?.conferirLeitura ? "Confira os valores lidos do laudo" : analiseSoloId ? "Editar análise de solo" : "Nova análise de solo"}
      </h1>
      <p className="mb-5 mt-1 text-sm text-mata/60">
        {leitura?.conferirLeitura
          ? "O sistema leu o laudo sozinho. Compare cada número com o laudo e corrija o que estiver diferente antes de ver o resultado."
          : "Copie os valores do laudo do laboratório. Preencha o que tiver; os campos vazios são ignorados."}
      </p>

      <div className="mb-4 grid gap-2">
        {!analiseSoloId && (
          <Aviso tipo="info">
            Tem o laudo em PDF ou uma foto dele? Em <Link to="/propriedades" className="font-semibold underline">Propriedades</Link>, use o botão{" "}
            <strong>⋯ → Enviar laudo de solo</strong> no talhão e o sistema preenche tudo sozinho.
          </Aviso>
        )}
        {leitura?.conferirLeitura && (leitura.avisos?.length ?? 0) > 0 && (
          <div className="rounded-lg border border-amber-300 bg-amber-50 p-4 text-sm text-amber-900" role="status">
            <p className="font-semibold">Atenção a estes pontos:</p>
            <ul className="mt-2 grid list-disc gap-1 pl-5">
              {leitura.avisos!.map((aviso) => (
                <li key={aviso}>{aviso}</li>
              ))}
            </ul>
          </div>
        )}
        {leitura?.conferirLeitura && (leitura.avisos?.length ?? 0) === 0 && (
          <Aviso tipo="sucesso">Leitura concluída sem nenhum valor fora do normal. Mesmo assim, confira com o laudo.</Aviso>
        )}
        {erro && <Aviso tipo="erro">{erro}</Aviso>}
      </div>

      <form onSubmit={handleSubmit(onSubmit)} className="rounded-lg border border-black/10 bg-white" noValidate>
        <Secao titulo="Dados da coleta">
          <div className="grid gap-4 sm:grid-cols-3">
            <Campo id="dataAnalise" rotulo="Data da análise" obrigatorio erro={errors.dataAnalise?.message}>
              <input id="dataAnalise" type="date" max={hojeIso()} className={classeCampo} {...register("dataAnalise")} />
            </Campo>
            <Campo id="profundidade" rotulo="Profundidade" opcional dica="Normalmente 0-20 cm.">
              <input id="profundidade" list="opcoes-profundidade" className={classeCampo} placeholder="0-20" {...register("profundidade")} />
              <datalist id="opcoes-profundidade">
                <option value="0-20" />
                <option value="20-40" />
              </datalist>
            </Campo>
            <Campo id="textura" rotulo="Textura" opcional dica="Arenosa, média ou argilosa.">
              <input id="textura" list="opcoes-textura" className={classeCampo} placeholder="Média" {...register("textura")} />
              <datalist id="opcoes-textura">
                <option value="Arenosa" />
                <option value="Média" />
                <option value="Argilosa" />
                <option value="Muito argilosa" />
              </datalist>
            </Campo>
          </div>
        </Secao>

        <Secao titulo="Acidez do solo" descricao="Mostra se a terra está ácida e se precisa de calcário.">
          <div className="grid gap-4 sm:grid-cols-3">
            {acidez.map((campo) => (
              <Campo key={campo.chave} id={campo.chave} rotulo={campo.rotulo} unidade={campo.unidade} dica={campo.dica} erro={errors[campo.chave]?.message}>
                <input
                  id={campo.chave}
                  inputMode="decimal"
                  placeholder={`Ex.: ${campo.exemplo}`}
                  className={`${classeCampo} ${campo.unidade ? "pr-24" : ""}`}
                  {...register(campo.chave)}
                />
              </Campo>
            ))}
          </div>
        </Secao>

        <Secao titulo="Nutrientes" descricao="O que a planta encontra para se alimentar.">
          <div className="grid gap-4 sm:grid-cols-2">
            {nutrientes.map((campo) => (
              <Campo key={campo.chave} id={campo.chave} rotulo={campo.rotulo} unidade={campo.unidade} dica={campo.dica} erro={errors[campo.chave]?.message}>
                <input
                  id={campo.chave}
                  inputMode="decimal"
                  placeholder={`Ex.: ${campo.exemplo}`}
                  className={`${classeCampo} pr-24`}
                  {...register(campo.chave)}
                />
              </Campo>
            ))}
          </div>
        </Secao>

        <Secao titulo="Observações">
          <textarea
            id="observacoes"
            rows={3}
            className={classeCampo}
            placeholder="Ex.: amostra coletada na parte de cima do talhão."
            aria-label="Observações"
            {...register("observacoes")}
          />
        </Secao>

        <div className="flex flex-col-reverse gap-2 border-t border-black/10 p-5 sm:flex-row sm:justify-end md:p-6">
          <button type="button" className={classeBotaoSecundario} disabled={isSubmitting} onClick={cancelar}>
            {leitura?.conferirLeitura ? "Descartar leitura" : "Cancelar"}
          </button>
          <button type="submit" className={classeBotaoPrimario} disabled={isSubmitting}>
            {isSubmitting ? "Salvando..." : leitura?.conferirLeitura ? "Está certo, ver resultado" : "Salvar e ver resultado"}
          </button>
        </div>
      </form>
    </div>
  );
}
