import { features } from "./LandingData";
import { SectionHeader } from "./SectionHeader";

export function FeaturesSection() {
  return (
    <section id="funcionalidades" className="bg-white px-4 py-20 lg:px-6">
      <div className="mx-auto max-w-7xl">
        <SectionHeader eyebrow="Funcionalidades" title="O que o sistema se propoe a realizar?" />
        <div className="mt-12 grid gap-4 md:grid-cols-2">
          {features.map((feature, index) => (
            <div key={feature} className="flex gap-4 rounded-3xl border border-mata/10 bg-neblina/45 p-5">
              <span className="flex h-9 w-9 shrink-0 items-center justify-center rounded-full bg-mata text-sm font-bold text-white">
                {String(index + 1).padStart(2, "0")}
              </span>
              <p className="text-mata/80">{feature}</p>
            </div>
          ))}
        </div>
      </div>
    </section>
  );
}
