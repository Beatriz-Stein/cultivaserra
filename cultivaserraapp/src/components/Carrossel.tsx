import { useEffect, useState, type ReactNode } from "react";

export type Slide = {
  foto: string;
  alt: string;
  etiqueta: string;
  titulo: string;
  texto: string;
};

const TEMPO_POR_SLIDE = 6000;

function Seta({ direcao }: { direcao: "esquerda" | "direita" }) {
  return (
    <svg className="h-5 w-5" viewBox="0 0 24 24" fill="none" aria-hidden="true">
      <path d={direcao === "esquerda" ? "m15 6-6 6 6 6" : "m9 6 6 6-6 6"} stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

/**
 * Carrossel de fotos que desliza para o lado sozinho e pausa com o mouse em cima.
 * "destaque" deixa o texto maior e à esquerda (abertura da tela inicial); "acoes" aparece abaixo do texto em todos os slides.
 */
export function Carrossel({
  slides,
  rotulo,
  className = "",
  destaque = false,
  acoes,
}: {
  slides: Slide[];
  rotulo: string;
  className?: string;
  destaque?: boolean;
  acoes?: ReactNode;
}) {
  const [atual, setAtual] = useState(0);
  const [pausado, setPausado] = useState(false);
  const [semAnimacao] = useState(() => window.matchMedia?.("(prefers-reduced-motion: reduce)").matches ?? false);

  useEffect(() => {
    if (pausado || semAnimacao) return;
    const timer = window.setTimeout(() => setAtual((indice) => (indice + 1) % slides.length), TEMPO_POR_SLIDE);
    return () => window.clearTimeout(timer);
  }, [atual, pausado, semAnimacao, slides.length]);

  const irPara = (indice: number) => setAtual((indice + slides.length) % slides.length);
  const recuo = destaque ? "mx-auto w-full max-w-6xl px-4" : "px-6 sm:px-10";

  return (
    <section
      className={`relative overflow-hidden bg-mata ${className}`}
      aria-roledescription="carrossel"
      aria-label={rotulo}
      onMouseEnter={() => setPausado(true)}
      onMouseLeave={() => setPausado(false)}
      onFocus={() => setPausado(true)}
      onBlur={() => setPausado(false)}
    >
      {/* Trilho que desliza para o lado */}
      <div
        className="flex h-full transition-transform duration-700 ease-in-out motion-reduce:transition-none"
        style={{ transform: `translateX(-${atual * 100}%)` }}
      >
        {slides.map((slide, indice) => {
          const ativo = indice === atual;
          return (
            <div
              key={slide.titulo}
              className="relative h-full w-full shrink-0 overflow-hidden"
              role="group"
              aria-roledescription="slide"
              aria-label={`${indice + 1} de ${slides.length}`}
              aria-hidden={!ativo}
            >
              <img
                src={slide.foto}
                alt={slide.alt}
                className={`absolute inset-0 h-full w-full object-cover ${ativo && !semAnimacao ? "animate-aproximar" : ""}`}
              />
              <div
                className={`absolute inset-0 ${
                  destaque
                    ? "bg-gradient-to-t from-black/70 via-black/30 to-black/10 md:bg-gradient-to-r md:from-black/75 md:via-black/40 md:to-transparent"
                    : "bg-gradient-to-t from-black/75 via-black/25 to-black/10"
                }`}
              />
            </div>
          );
        })}
      </div>

      {/* Texto do slide atual */}
      <div className={`pointer-events-none absolute inset-0 flex flex-col justify-end ${destaque ? "pb-28 md:justify-center md:pb-10" : "pb-14 sm:pb-20"}`}>
        <div className={recuo}>
          <div key={atual} className={`max-w-xl ${semAnimacao ? "" : "animate-subir"}`} aria-live="polite">
            <span className="inline-block rounded-full bg-white/15 px-3 py-1 text-xs font-semibold text-white backdrop-blur">{slides[atual].etiqueta}</span>
            <h2
              className={`mt-3 font-semibold leading-tight text-white ${destaque ? "text-3xl sm:text-4xl lg:text-5xl" : "text-2xl sm:text-3xl"}`}
            >
              {slides[atual].titulo}
            </h2>
            <p className={`mt-3 leading-relaxed text-white/85 ${destaque ? "text-base sm:text-lg" : "text-sm sm:text-base"}`}>{slides[atual].texto}</p>
          </div>
          {acoes && <div className="pointer-events-auto mt-7">{acoes}</div>}
        </div>
      </div>

      {/* Controles */}
      <div className="absolute inset-x-0 bottom-0 pb-5 sm:pb-8">
        <div className={`flex items-center justify-between gap-4 ${recuo}`}>
          <div className="flex gap-2">
            {slides.map((slide, indice) => (
              <button
                key={slide.titulo}
                type="button"
                onClick={() => irPara(indice)}
                aria-label={`Ver slide ${indice + 1}: ${slide.titulo}`}
                aria-current={indice === atual}
                className="relative h-1.5 w-8 overflow-hidden rounded-full bg-white/30 sm:w-10"
              >
                {indice === atual && (
                  <span
                    key={`barra-${atual}`}
                    className={`absolute inset-y-0 left-0 rounded-full bg-white ${pausado || semAnimacao ? "w-full" : "animate-progresso"}`}
                    style={{ animationDuration: `${TEMPO_POR_SLIDE}ms` }}
                  />
                )}
                {indice < atual && <span className="absolute inset-0 rounded-full bg-white/70" />}
              </button>
            ))}
          </div>
          <div className="flex gap-2">
            <button
              type="button"
              onClick={() => irPara(atual - 1)}
              aria-label="Slide anterior"
              className="flex h-9 w-9 items-center justify-center rounded-full border border-white/40 text-white transition hover:bg-white hover:text-mata"
            >
              <Seta direcao="esquerda" />
            </button>
            <button
              type="button"
              onClick={() => irPara(atual + 1)}
              aria-label="Próximo slide"
              className="flex h-9 w-9 items-center justify-center rounded-full border border-white/40 text-white transition hover:bg-white hover:text-mata"
            >
              <Seta direcao="direita" />
            </button>
          </div>
        </div>
      </div>
    </section>
  );
}
