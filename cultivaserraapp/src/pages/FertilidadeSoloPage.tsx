import { useEffect, useState } from "react";
import axios from "axios";
import { Link, useParams } from "react-router-dom";
import { FertilidadeSoloCard } from "../components/FertilidadeSoloCard";
import { analiseSoloService } from "../services/analiseSoloService";
import type { AnaliseSolo, FertilidadeSoloResponse } from "../types/domain";

export function FertilidadeSoloPage() {
  const { talhaoId, analiseSoloId } = useParams();
  const [fertilidade, setFertilidade] = useState<FertilidadeSoloResponse | null>(null);
  const [analise, setAnalise] = useState<AnaliseSolo | null>(null);
  const [carregando, setCarregando] = useState(true);
  const [erro, setErro] = useState<string | null>(null);
  const [semAnalise, setSemAnalise] = useState(false);

  useEffect(() => {
    if (!talhaoId && !analiseSoloId) return;

    async function carregarFertilidade() {
      setCarregando(true);
      setErro(null);
      setSemAnalise(false);

      try {
        let idAnalise = analiseSoloId ? Number(analiseSoloId) : undefined;

        if (!idAnalise) {
          const analises = await analiseSoloService.listar(Number(talhaoId));
          const ultimaAnalise = [...analises].sort((a, b) => b.dataAnalise.localeCompare(a.dataAnalise))[0];
          if (!ultimaAnalise) {
            setFertilidade(null);
            setSemAnalise(true);
            return;
          }
          idAnalise = ultimaAnalise.id;
        }

        const [dadosFertilidade, dadosAnalise] = await Promise.all([
          analiseSoloService.buscarFertilidadeSolo(idAnalise),
          analiseSoloService.buscar(idAnalise).catch(() => null),
        ]);
        setFertilidade(dadosFertilidade);
        setAnalise(dadosAnalise);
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
      <nav className="mb-4 text-sm text-mata/60">
        <Link to="/propriedades" className="font-semibold text-terra hover:underline">
          Propriedades
        </Link>
        {talhaoDaFertilidadeId && (
          <>
            {" / "}
            <Link to={`/talhoes/${talhaoDaFertilidadeId}/analises-solo`} className="font-semibold text-terra hover:underline">
              Análises do talhão
            </Link>
          </>
        )}{" "}
        / Resultado do solo
      </nav>

      <div className="mb-6">
        <h1 className="font-display text-3xl text-mata md:text-4xl">Resultado da análise de solo</h1>
        <p className="mt-2 text-mata/70">Entenda, em palavras simples, como está a terra deste talhão e o que fazer.</p>
      </div>

      {carregando && (
        <div className="grid gap-4">
          <div className="h-44 animate-pulse rounded-[2rem] bg-mata/5" />
          <div className="h-64 animate-pulse rounded-[2rem] bg-mata/5" />
        </div>
      )}

      {!carregando && semAnalise && (
        <div className="rounded-[2rem] border border-dashed border-mata/20 bg-white/80 p-8 text-center">
          <h2 className="font-display text-2xl text-mata">Este talhão ainda não tem análise de solo</h2>
          <p className="mx-auto mt-2 max-w-md text-sm text-mata/65">
            Leve uma amostra de terra a um laboratório e cadastre o resultado aqui. Você também pode enviar o PDF do laudo na tela de Propriedades.
          </p>
          <div className="mt-5 flex flex-col justify-center gap-3 sm:flex-row">
            <Link to={`/talhoes/${talhaoId}/analises-solo/nova`} className="rounded-full bg-folha px-6 py-3 text-sm font-semibold text-white hover:bg-mata">
              Digitar resultado
            </Link>
            <Link to="/propriedades" className="rounded-full border border-mata/20 px-6 py-3 text-sm font-semibold text-mata hover:bg-neblina">
              Enviar PDF do laudo
            </Link>
          </div>
        </div>
      )}

      {!carregando && erro && <div className="rounded-3xl bg-orange-50 p-5 text-sm text-orange-900">{erro}</div>}

      {!carregando && fertilidade && <FertilidadeSoloCard fertilidade={fertilidade} analise={analise} />}
    </div>
  );
}

function obterMensagemErro(error: unknown) {
  if (axios.isAxiosError(error)) {
    if (error.response?.status === 404) {
      return "Análise de solo não encontrada.";
    }
    if (error.response?.status === 400) {
      return "A análise de solo não tem dados suficientes para calcular a fertilidade. Confira se pH, cálcio, magnésio e potássio foram preenchidos.";
    }
  }
  return "Não foi possível calcular a fertilidade do solo.";
}
