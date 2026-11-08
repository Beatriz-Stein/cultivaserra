import { useEffect, useState } from "react";
import { aoMudarLentidao } from "../services/api";

/**
 * Faixa fixa no rodapé que aparece quando o sistema demora para responder (a API gratuita "dorme" e leva até
 * 2 minutos para ligar). Some sozinha quando a resposta chega. Vale para todas as telas: login, troca de senha etc.
 */
export function AvisoSistemaLigando() {
  const [lento, setLento] = useState(false);

  useEffect(() => aoMudarLentidao(setLento), []);

  if (!lento) return null;

  return (
    <div className="pointer-events-none fixed inset-x-0 bottom-0 z-50 flex justify-center p-4" role="status" aria-live="polite">
      <div className="flex max-w-md items-center gap-3 rounded-lg bg-mata px-5 py-4 text-white shadow-lg">
        <span className="h-5 w-5 shrink-0 animate-spin rounded-full border-2 border-white/30 border-t-white" aria-hidden="true" />
        <p className="text-sm leading-5">
          <strong className="block">Ligando o sistema, aguarde...</strong>
          Depois de um tempo parado, a primeira vez pode levar até 3 minutos. Não feche a página.
        </p>
      </div>
    </div>
  );
}
