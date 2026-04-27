import { Link } from "react-router-dom";
import { LandingIcon, type IconName } from "./LandingIcons";

const heroMetrics: Array<[string, IconName]> = [
  ["Rotacao", "leaf"],
  ["Solo", "soil"],
  ["Safra", "calendar"],
  ["Producao", "chart"],
];

export function HeroSection() {
  return (
    <section id="inicio" className="overflow-hidden bg-serra">
      <div className="mx-auto grid min-h-[calc(100vh-80px)] max-w-7xl items-center gap-10 px-4 py-12 lg:grid-cols-[1fr_0.9fr] lg:px-6">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.24em] text-terra">Gestao agricola digital</p>
          <h1 className="mt-5 font-display text-5xl text-mata md:text-7xl">CultivaSerra</h1>
          <p className="mt-5 max-w-2xl text-2xl leading-9 text-mata">
            Tecnologia para planejar o plantio, acompanhar a rotatividade das culturas e fortalecer a sustentabilidade do solo.
          </p>
          <p className="mt-6 max-w-2xl text-base leading-8 text-mata/75">
            O CultivaSerra e uma plataforma web criada para apoiar produtores rurais no registro, planejamento e acompanhamento das areas cultivadas. A solucao permite organizar informacoes sobre propriedades, talhoes, culturas, ciclos de plantio, colheitas, produtividade e historico de uso do solo.
          </p>
          <div className="mt-8 flex flex-col gap-3 sm:flex-row">
            <a className="rounded-full bg-folha px-6 py-3 text-center font-semibold text-white transition hover:bg-mata" href="#projeto">
              Conhecer o projeto
            </a>
            <Link className="rounded-full border border-mata/25 bg-white/70 px-6 py-3 text-center font-semibold text-mata transition hover:bg-white" to="/login">
              Entrar no sistema
            </Link>
          </div>
        </div>

        <div className="relative min-h-[430px] rounded-[2rem] bg-mata p-6 text-white shadow-card">
          <div className="absolute inset-0 rounded-[2rem] bg-[linear-gradient(145deg,rgba(108,154,59,0.92),rgba(41,75,41,0.98)_55%,rgba(122,75,43,0.95))]" />
          <div className="relative flex h-full min-h-[380px] flex-col justify-between">
            <div className="grid grid-cols-2 gap-4">
              {heroMetrics.map(([label, icon]) => (
                <div key={label} className="rounded-3xl border border-white/20 bg-white/10 p-4 backdrop-blur">
                  <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-neblina text-mata">
                    <LandingIcon name={icon} />
                  </div>
                  <p className="mt-4 text-sm font-semibold">{label}</p>
                </div>
              ))}
            </div>
            <div className="mt-6 rounded-3xl bg-neblina p-5 text-mata">
              <p className="text-sm font-semibold uppercase tracking-[0.18em] text-terra">Visao da propriedade</p>
              <div className="mt-4 grid gap-3">
                <div className="h-4 rounded-full bg-folha/80" />
                <div className="h-4 w-4/5 rounded-full bg-terra/70" />
                <div className="h-4 w-2/3 rounded-full bg-mata/70" />
              </div>
              <p className="mt-5 text-sm leading-6 text-mata/75">
                Planejamento de talhoes, culturas e ciclos produtivos em uma unica base de acompanhamento.
              </p>
            </div>
          </div>
        </div>
      </div>
    </section>
  );
}
