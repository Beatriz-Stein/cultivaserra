import { useEffect, useState } from "react";
import axios from "axios";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import { FertilidadeSoloCard } from "../components/FertilidadeSoloCard";
import { PageHeader } from "../components/PageHeader";
import { analiseSoloService } from "../services/analiseSoloService";
import type { AnaliseSolo, FertilidadeSoloResponse } from "../types/domain";

type SituacaoIndice = "bom" | "atencao" | "ruim" | "neutro";

type CampoAnalise = {
  chave: keyof AnaliseSolo;
  label: string;
  ideal?: string;
  unidade?: string;
  numerico?: boolean;
};

const camposAnalise: CampoAnalise[] = [
  { chave: "ph", label: "pH", ideal: "6,0 a 6,5", numerico: true },
  { chave: "materiaOrganica", label: "Matéria orgânica", ideal: ">= 3%", unidade: "%", numerico: true },
  { chave: "fosforo", label: "Fósforo", ideal: ">= 20", numerico: true },
  { chave: "potassio", label: "Potássio", ideal: ">= 80", numerico: true },
  { chave: "calcio", label: "Cálcio", ideal: ">= 3", numerico: true },
  { chave: "magnesio", label: "Magnésio", ideal: ">= 1", numerico: true },
  { chave: "enxofre", label: "Enxofre", ideal: ">= 10", numerico: true },
  { chave: "aluminio", label: "Alumínio", ideal: "<= 0,3", numerico: true },
  { chave: "hAl", label: "H + Al", ideal: "<= 5", numerico: true },
  { chave: "sodio", label: "Sódio", ideal: "<= 0,3", numerico: true },
  { chave: "pRem", label: "P-rem", ideal: ">= 20", numerico: true },
  { chave: "ctcTotal", label: "CTC total", ideal: ">= 8", numerico: true },
  { chave: "ctcEfetiva", label: "CTC efetiva", ideal: ">= 5", numerico: true },
  { chave: "textura", label: "Textura" },
  { chave: "profundidade", label: "Profundidade" },
  { chave: "observacoes", label: "Observações" },
  { chave: "arquivoLaudo", label: "Arquivo/laudo" },
];

export function AnalisesSoloPage() {
  const navigate = useNavigate();
  const { talhaoId } = useParams();
  const [searchParams] = useSearchParams();
  const [items, setItems] = useState<AnaliseSolo[]>([]);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [fertilidade, setFertilidade] = useState<FertilidadeSoloResponse | null>(null);
  const [analiseSelecionadaId, setAnaliseSelecionadaId] = useState<number | null>(null);
  const [carregandoFertilidade, setCarregandoFertilidade] = useState<number | null>(null);
  const [erroFertilidade, setErroFertilidade] = useState<string | null>(null);

  useEffect(() => {
    if (!talhaoId) return;

    setCarregando(true);
    analiseSoloService
      .listar(Number(talhaoId))
      .then((data) => {
        setItems(data);
        setErro(null);
      })
      .catch(() => {
        setItems([]);
        setErro("Não foi possível carregar as análises de solo.");
      })
      .finally(() => setCarregando(false));
  }, [talhaoId]);

  useEffect(() => {
    if (searchParams.get("fertilidade") !== "1" || items.length === 0 || analiseSelecionadaId) return;
    void verFertilidade(items[0].id);
  }, [items, searchParams, analiseSelecionadaId]);

  async function verFertilidade(analiseId: number) {
    if (analiseSelecionadaId === analiseId && fertilidade) {
      setAnaliseSelecionadaId(null);
      setFertilidade(null);
      setErroFertilidade(null);
      return;
    }

    setAnaliseSelecionadaId(analiseId);
    setCarregandoFertilidade(analiseId);
    setErroFertilidade(null);
    try {
      const data = await analiseSoloService.buscarFertilidadeSolo(analiseId);
      setFertilidade(data);
    } catch (error) {
      setFertilidade(null);
      setErroFertilidade(obterMensagemErro(error));
    } finally {
      setCarregandoFertilidade(null);
    }
  }

  return (
    <div>
      <PageHeader title="Análises de solo" subtitle="Acompanhe os indicadores químicos e físicos do talhão." />
      <div className="mb-4 flex flex-wrap justify-end gap-3">
        <button type="button" className="rounded-full border border-mata px-5 py-3 text-sm font-semibold text-mata" onClick={() => navigate("/propriedades")}>
          Voltar
        </button>
        <Link className="rounded-full bg-folha px-5 py-3 text-sm font-semibold text-white" to={`/talhoes/${talhaoId}/analises-solo/nova`}>
          Nova análise
        </Link>
      </div>

      {carregando && <div className="rounded-3xl border border-mata/10 p-5 text-sm text-mata/70">Carregando análises de solo...</div>}

      {!carregando && erro && <div className="rounded-3xl bg-red-50 p-5 text-sm text-red-700">{erro}</div>}

      {!carregando && !erro && items.length === 0 && (
        <div className="rounded-3xl border border-mata/10 p-5 text-sm text-mata/70">Nenhuma análise de solo cadastrada para este talhão.</div>
      )}

      <div className="grid gap-4">
        {items.map((item) => (
          <div key={item.id} className="rounded-3xl border border-mata/10 p-5">
            <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
              <div>
                <h3 className="font-display text-2xl text-mata">{formatarData(item.dataAnalise)}</h3>
                <p className="text-sm text-mata/70">Indicadores laboratoriais registrados para o talhão.</p>
              </div>
              <div className="flex flex-wrap gap-2">
                <button
                  className="w-fit rounded-full border border-folha px-5 py-3 text-sm font-semibold text-folha transition hover:bg-folha hover:text-white disabled:cursor-wait disabled:opacity-70"
                  disabled={carregandoFertilidade === item.id}
                  type="button"
                  onClick={() => void verFertilidade(item.id)}
                >
                  {carregandoFertilidade === item.id ? "Calculando..." : "Ver fertilidade"}
                </button>
                <Link className="rounded-full bg-mata px-5 py-3 text-sm font-semibold text-white" to={`/analises-solo/${item.id}/editar`}>
                  Editar
                </Link>
              </div>
            </div>

            <div className="mt-5 grid gap-3 md:grid-cols-2 xl:grid-cols-3">
              {camposAnalise.map((campo) => (
                <CampoAnaliseItem key={campo.chave} analise={item} campo={campo} />
              ))}
            </div>

            {analiseSelecionadaId === item.id && erroFertilidade && (
              <div className="mt-4 rounded-2xl bg-orange-50 p-4 text-sm text-orange-900">{erroFertilidade}</div>
            )}
            {analiseSelecionadaId === item.id && fertilidade && <FertilidadeSoloCard fertilidade={fertilidade} />}
          </div>
        ))}
      </div>
    </div>
  );
}

function CampoAnaliseItem({ analise, campo }: { analise: AnaliseSolo; campo: CampoAnalise }) {
  const valor = analise[campo.chave];
  const situacao = campo.numerico && typeof valor === "number" ? classificarIndice(campo.chave, valor) : "neutro";

  return (
    <div className="rounded-2xl bg-folha/5 p-4">
      <p className="text-xs font-semibold uppercase text-mata/60">{campo.label}</p>
      <p className={`mt-1 text-lg font-semibold ${obterClasseSituacao(situacao)}`}>
        {formatarValor(valor)}
        {valor !== undefined && valor !== null && campo.unidade ? ` ${campo.unidade}` : ""}
      </p>
      {campo.ideal && <p className="mt-1 text-xs text-mata/60">Valor ideal: {campo.ideal}</p>}
    </div>
  );
}

function classificarIndice(chave: keyof AnaliseSolo, valor: number): SituacaoIndice {
  switch (chave) {
    case "ph":
      if (valor >= 6 && valor <= 6.5) return "bom";
      if ((valor >= 5.3 && valor < 6) || (valor > 6.5 && valor <= 6.8)) return "atencao";
      return "ruim";
    case "materiaOrganica":
      if (valor >= 3) return "bom";
      if (valor >= 2) return "atencao";
      return "ruim";
    case "fosforo":
      if (valor >= 20) return "bom";
      if (valor >= 10) return "atencao";
      return "ruim";
    case "potassio":
      if (valor >= 80) return "bom";
      if (valor >= 40) return "atencao";
      return "ruim";
    case "calcio":
      if (valor >= 3) return "bom";
      if (valor >= 1.5) return "atencao";
      return "ruim";
    case "magnesio":
      if (valor >= 1) return "bom";
      if (valor >= 0.5) return "atencao";
      return "ruim";
    case "enxofre":
      if (valor >= 10) return "bom";
      if (valor >= 5) return "atencao";
      return "ruim";
    case "aluminio":
      if (valor <= 0.3) return "bom";
      if (valor <= 1) return "atencao";
      return "ruim";
    case "ctcTotal":
      if (valor >= 8) return "bom";
      if (valor >= 4) return "atencao";
      return "ruim";
    case "ctcEfetiva":
      if (valor >= 5) return "bom";
      if (valor >= 2.5) return "atencao";
      return "ruim";
    case "pRem":
      if (valor >= 20) return "bom";
      if (valor >= 10) return "atencao";
      return "ruim";
    case "hAl":
      if (valor <= 5) return "bom";
      if (valor <= 8) return "atencao";
      return "ruim";
    case "sodio":
      if (valor <= 0.3) return "bom";
      if (valor <= 0.7) return "atencao";
      return "ruim";
    default:
      return "neutro";
  }
}

function obterClasseSituacao(situacao: SituacaoIndice) {
  if (situacao === "bom") return "text-green-700";
  if (situacao === "atencao") return "text-orange-600";
  if (situacao === "ruim") return "text-red-700";
  return "text-mata";
}

function formatarValor(valor: AnaliseSolo[keyof AnaliseSolo]) {
  if (valor === undefined || valor === null || valor === "") {
    return "-";
  }
  if (typeof valor === "number") {
    return new Intl.NumberFormat("pt-BR", { maximumFractionDigits: 2 }).format(valor);
  }
  return valor;
}

function formatarData(data: string) {
  if (!data) return "-";
  return new Intl.DateTimeFormat("pt-BR", { timeZone: "UTC" }).format(new Date(`${data}T00:00:00`));
}

function obterMensagemErro(error: unknown) {
  if (axios.isAxiosError(error)) {
    if (error.response?.status === 404) {
      return "Análise de solo não encontrada.";
    }
    if (error.response?.status === 400) {
      return "A análise de solo possui dados insuficientes para calcular a fertilidade.";
    }
  }
  return "Não foi possível calcular a fertilidade do solo.";
}
