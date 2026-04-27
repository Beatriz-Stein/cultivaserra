import { targetAudience } from "./LandingData";
import { LandingIcon } from "./LandingIcons";
import { SectionHeader } from "./SectionHeader";

export function TargetAudienceSection() {
  return (
    <section id="publico" className="bg-mata px-4 py-20 text-white lg:px-6">
      <div className="mx-auto max-w-7xl">
        <SectionHeader eyebrow="Publico-alvo" title="Pensado para quem atua no campo" tone="dark">
          O CultivaSerra foi pensado para pessoas e instituicoes que atuam diretamente no campo e precisam organizar melhor as informacoes da producao agricola.
        </SectionHeader>
        <div className="mt-12 grid gap-5 sm:grid-cols-2 lg:grid-cols-4">
          {targetAudience.map((audience) => (
            <article key={audience} className="rounded-3xl border border-white/15 bg-white/10 p-6">
              <div className="flex h-11 w-11 items-center justify-center rounded-2xl bg-neblina text-mata">
                <LandingIcon name="users" />
              </div>
              <h3 className="mt-5 text-lg font-semibold text-white">{audience}</h3>
            </article>
          ))}
        </div>
      </div>
    </section>
  );
}
