import type { ReactNode } from "react";
import { Link } from "react-router-dom";

// Peças compartilhadas pelos formulários, para todas as telas terem o mesmo padrão.

export const classeCampo =
  "w-full rounded-md border border-black/15 bg-white px-3 py-2.5 text-mata outline-none transition placeholder:text-mata/35 hover:border-black/30 focus:border-mata focus:ring-2 focus:ring-mata/15 disabled:bg-black/5 disabled:text-mata/50";

export const classeBotaoPrimario =
  "rounded-full bg-mata px-6 py-2.5 text-sm font-semibold text-white transition hover:bg-folha disabled:opacity-60";

export const classeBotaoSecundario =
  "rounded-full border border-mata/30 px-6 py-2.5 text-sm font-semibold text-mata transition hover:border-mata hover:bg-mata/5";

export function Campo({
  id,
  rotulo,
  obrigatorio = false,
  opcional = false,
  dica,
  erro,
  unidade,
  children,
}: {
  id: string;
  rotulo: string;
  obrigatorio?: boolean;
  opcional?: boolean;
  dica?: string;
  erro?: string;
  unidade?: string;
  children: ReactNode;
}) {
  return (
    <div>
      <label htmlFor={id} className="mb-1 block text-sm font-semibold text-mata">
        {rotulo}
        {obrigatorio && <span className="text-terra"> *</span>}
        {opcional && <span className="font-normal text-mata/45"> (opcional)</span>}
      </label>
      {unidade ? (
        <div className="relative">
          {children}
          <span className="pointer-events-none absolute right-3 top-1/2 -translate-y-1/2 text-sm text-mata/45">{unidade}</span>
        </div>
      ) : (
        children
      )}
      {dica && !erro && <p className="mt-1 text-xs leading-5 text-mata/55">{dica}</p>}
      {erro && (
        <p className="mt-1 text-sm text-red-700" role="alert">
          {erro}
        </p>
      )}
    </div>
  );
}

export function Secao({ titulo, descricao, children }: { titulo: string; descricao?: string; children: ReactNode }) {
  return (
    <fieldset className="grid gap-4 border-t border-black/10 p-5 first-of-type:border-t-0 md:p-6">
      <legend className="sr-only">{titulo}</legend>
      <div>
        <h2 className="font-semibold text-mata">{titulo}</h2>
        {descricao && <p className="text-sm text-mata/60">{descricao}</p>}
      </div>
      {children}
    </fieldset>
  );
}

export function Migalhas({ itens }: { itens: Array<{ rotulo: string; para?: string }> }) {
  return (
    <nav className="mb-3 flex flex-wrap items-center gap-1 text-sm text-mata/55" aria-label="Você está em">
      {itens.map((item, indice) => (
        <span key={item.rotulo} className="flex items-center gap-1">
          {indice > 0 && <span aria-hidden="true">/</span>}
          {item.para ? (
            <Link to={item.para} className="font-medium text-mata/70 hover:text-mata hover:underline">
              {item.rotulo}
            </Link>
          ) : (
            <span>{item.rotulo}</span>
          )}
        </span>
      ))}
    </nav>
  );
}

export function Aviso({ tipo, children }: { tipo: "sucesso" | "erro" | "info"; children: ReactNode }) {
  const estilo = {
    sucesso: "border-folha/40 bg-folha/10 text-mata",
    erro: "border-red-200 bg-red-50 text-red-700",
    info: "border-sky-200 bg-sky-50 text-sky-900",
  }[tipo];
  return (
    <div className={`rounded-lg border px-4 py-3 text-sm ${estilo}`} role={tipo === "erro" ? "alert" : "status"}>
      {children}
    </div>
  );
}
