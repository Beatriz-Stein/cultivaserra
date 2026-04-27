import { howItWorks } from "./LandingData";
import { SectionHeader } from "./SectionHeader";

export function HowItWorksSection() {
  return (
    <section className="bg-white px-4 py-20 lg:px-6">
      <div className="mx-auto max-w-7xl">
        <SectionHeader eyebrow="Como funciona" title="Do cadastro ao planejamento da proxima safra" />
        <div className="mt-12 grid gap-5 lg:grid-cols-5">
          {howItWorks.map((step, index) => (
            <article key={step} className="rounded-3xl border border-mata/10 bg-neblina/50 p-6">
              <span className="font-display text-4xl text-terra">{index + 1}</span>
              <p className="mt-6 text-base font-semibold leading-7 text-mata">{step}</p>
            </article>
          ))}
        </div>
      </div>
    </section>
  );
}
