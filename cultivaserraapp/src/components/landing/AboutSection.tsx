import { projectCards, rotationCards } from "./LandingData";
import { LandingIcon } from "./LandingIcons";
import { SectionHeader } from "./SectionHeader";

const icons = ["leaf", "calendar", "chart", "soil"] as const;

export function AboutSection() {
  return (
    <>
      <section id="projeto" className="bg-white px-4 py-20 lg:px-6">
        <div className="mx-auto max-w-7xl">
          <SectionHeader eyebrow="O projeto" title="O que e o CultivaSerra?">
            O CultivaSerra e um aplicativo web desenvolvido para apoiar o controle da rotatividade do plantio e o acompanhamento da produtividade agricola. A plataforma permite que o produtor visualize o historico das areas cultivadas, registre os produtos plantados, acompanhe safras e obtenha informacoes que auxiliem no uso mais sustentavel do solo.
          </SectionHeader>
          <div className="mt-12 grid gap-5 md:grid-cols-2 lg:grid-cols-4">
            {projectCards.map((card, index) => (
              <article key={card} className="rounded-3xl border border-mata/10 bg-neblina/55 p-6 shadow-card">
                <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-mata text-white">
                  <LandingIcon name={icons[index]} />
                </div>
                <h3 className="mt-5 font-display text-xl text-mata">{card}</h3>
              </article>
            ))}
          </div>
        </div>
      </section>

      <section className="bg-neblina px-4 py-20 lg:px-6">
        <div className="mx-auto max-w-7xl">
          <SectionHeader eyebrow="Rotacao de culturas" title="Por que a rotacao de culturas e importante?">
            A rotacao de culturas contribui para a conservacao do solo, melhora o aproveitamento de nutrientes, reduz o desgaste provocado pelo cultivo repetido da mesma cultura e auxilia no planejamento produtivo. Quando registrada de forma organizada, ela permite ao produtor compreender melhor o comportamento da propriedade ao longo do tempo.
          </SectionHeader>
          <div className="mt-12 grid gap-5 md:grid-cols-2 lg:grid-cols-4">
            {rotationCards.map((card, index) => (
              <article key={card} className="rounded-3xl bg-white p-6 shadow-card">
                <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-folha/15 text-folha">
                  <LandingIcon name={icons[index]} />
                </div>
                <h3 className="mt-5 text-lg font-semibold text-mata">{card}</h3>
              </article>
            ))}
          </div>
        </div>
      </section>
    </>
  );
}
