import { useRef, useState, type ChangeEvent } from "react";
import { fotoDaPropriedade, fotosSugeridas, reduzirFoto } from "../utils/propriedades";

function Marcado() {
  return (
    <span className="absolute right-2 top-2 flex h-6 w-6 items-center justify-center rounded-full bg-white text-mata shadow">
      <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none" aria-hidden="true">
        <path d="m5 12 5 5 9-10" stroke="currentColor" strokeWidth="2.5" strokeLinecap="round" strokeLinejoin="round" />
      </svg>
    </span>
  );
}

/** Escolha da foto da propriedade: uma das sugeridas, uma foto do próprio produtor ou nenhuma. */
export function EscolherFotoPropriedade({ valor, onChange }: { valor?: string; onChange: (foto?: string) => void }) {
  const entrada = useRef<HTMLInputElement>(null);
  const [processando, setProcessando] = useState(false);
  const [erro, setErro] = useState<string | null>(null);
  const propria = valor?.startsWith("data:image/") ? valor : undefined;
  const previa = fotoDaPropriedade(valor);

  async function escolherArquivo(evento: ChangeEvent<HTMLInputElement>) {
    const arquivo = evento.target.files?.[0];
    evento.target.value = "";
    if (!arquivo) return;
    setErro(null);
    setProcessando(true);
    try {
      onChange(await reduzirFoto(arquivo));
    } catch (falha) {
      setErro(falha instanceof Error ? falha.message : "Não foi possível usar essa foto.");
    } finally {
      setProcessando(false);
    }
  }

  const opcao = (selecionada: boolean) =>
    `group relative overflow-hidden rounded-lg border-2 text-left transition focus-visible:outline-none focus-visible:ring-4 focus-visible:ring-folha/30 ${
      selecionada ? "border-mata" : "border-transparent hover:border-mata/30"
    }`;

  return (
    <div className="grid gap-4">
      {previa && (
        <div className="relative overflow-hidden rounded-lg">
          <img src={previa} alt="Foto escolhida para a propriedade" className="h-40 w-full object-cover md:h-48" />
          <button
            type="button"
            onClick={() => onChange(undefined)}
            className="absolute right-3 top-3 rounded-full bg-white/90 px-3 py-1.5 text-xs font-semibold text-mata shadow transition hover:bg-white"
          >
            Remover foto
          </button>
        </div>
      )}

      <div className="grid grid-cols-2 gap-3 sm:grid-cols-3">
        {fotosSugeridas.map((item) => {
          const selecionada = valor === `sugerida:${item.chave}`;
          return (
            <button key={item.chave} type="button" aria-pressed={selecionada} onClick={() => onChange(`sugerida:${item.chave}`)} className={opcao(selecionada)}>
              <img src={item.foto} alt="" loading="lazy" className="h-24 w-full object-cover transition-transform duration-500 group-hover:scale-105" />
              <span className="absolute inset-x-0 bottom-0 bg-gradient-to-t from-black/70 to-transparent px-2 pb-1.5 pt-4 text-xs font-semibold text-white">
                {item.rotulo}
              </span>
              {selecionada && <Marcado />}
            </button>
          );
        })}
      </div>

      <div className="flex flex-col gap-2 sm:flex-row sm:items-center">
        <button
          type="button"
          onClick={() => entrada.current?.click()}
          disabled={processando}
          className={`inline-flex items-center justify-center gap-2 rounded-full border px-5 py-2.5 text-sm font-semibold transition disabled:opacity-60 ${
            propria ? "border-mata bg-mata text-white" : "border-mata/30 text-mata hover:border-mata hover:bg-mata/5"
          }`}
        >
          <svg className="h-5 w-5" viewBox="0 0 24 24" fill="none" aria-hidden="true">
            <path
              d="M4 8h3l2-3h6l2 3h3v11H4V8Zm8 9a4 4 0 1 0 0-8 4 4 0 0 0 0 8Z"
              stroke="currentColor"
              strokeWidth="1.7"
              strokeLinecap="round"
              strokeLinejoin="round"
            />
          </svg>
          {processando ? "Preparando a foto..." : propria ? "Trocar minha foto" : "Usar uma foto minha"}
        </button>
        <p className="text-xs text-mata/55">Tire uma foto do sítio ou escolha uma da galeria do celular.</p>
        <input ref={entrada} type="file" accept="image/*" className="hidden" onChange={escolherArquivo} />
      </div>
      {erro && (
        <p className="text-sm text-red-700" role="alert">
          {erro}
        </p>
      )}
    </div>
  );
}
