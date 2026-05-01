import { useEffect, useState } from "react";
import axios from "axios";
import { Link, useNavigate, useParams } from "react-router-dom";
import { FertilidadeSoloCard } from "../components/FertilidadeSoloCard";
import { PageHeader } from "../components/PageHeader";
import { analiseSoloService } from "../services/analiseSoloService";
import type { FertilidadeSoloResponse } from "../types/domain";

export function FertilidadeSoloPage() {
  const navigate = useNavigate();
  const { talhaoId, analiseSoloId } = useParams();
  const [fertilidade, setFertilidade] = useState<FertilidadeSoloResponse | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);

  useEffect(() => {
    if (!talhaoId && !analiseSoloId) return;

    async function carregarFertilidade() {
      setCarregando(true);
      setErro(null);

      try {
        if (analiseSoloId) {
          const data = await analiseSoloService.buscarFertilidadeSolo(Number(analiseSoloId));
          setFertilidade(data);
          return;
        }

        const analises = await analiseSoloService.listar(Number(talhaoId));
        const ultimaAnalise = [...analises].sort((a, b) => b.dataAnalise.localeCompare(a.dataAnalise))[0];

        if (!ultimaAnalise) {
          setFertilidade(null);
          setErro("Nenhuma análise de solo cadastrada para este talhão.");
          return;
        }

        const data = await analiseSoloService.buscarFertilidadeSolo(ultimaAnalise.id);
        setFertilidade(data);
      } catch (error) {
        setFertilidade(null);
        setErro(obterMensagemErro(error));
      } finally {
        setCarregando(false);
      }
    }

    void carregarFertilidade();
  }, [talhaoId, analiseSoloId]);

  const talhaoDaFertilidadeId = fertilidade?.talhaoId ?? talhaoId;

  return (
    <div>
      <PageHeader title="Fertilidade do solo" subtitle="Resultado calculado a partir da análise de solo mais recente do talhão." />

      <div className="mb-4 flex flex-wrap justify-end gap-3">
        <button type="button" className="rounded-full border border-mata px-5 py-3 text-sm font-semibold text-mata" onClick={() => navigate("/propriedades")}>
          Voltar
        </button>
        <Link className="rounded-full bg-mata px-5 py-3 text-sm font-semibold text-white" to={talhaoDaFertilidadeId ? `/talhoes/${talhaoDaFertilidadeId}/analises-solo` : "/propriedades"}>
          Ver análises
        </Link>
      </div>

      {carregando && <div className="rounded-3xl border border-mata/10 p-5 text-sm text-mata/70">Carregando fertilidade do solo...</div>}

      {!carregando && erro && <div className="rounded-3xl bg-orange-50 p-5 text-sm text-orange-900">{erro}</div>}

      {!carregando && fertilidade && <FertilidadeSoloCard fertilidade={fertilidade} />}
    </div>
  );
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
