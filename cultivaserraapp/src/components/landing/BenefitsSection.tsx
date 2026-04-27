import { benefits } from "./LandingData";
import { LandingIcon } from "./LandingIcons";
import { SectionHeader } from "./SectionHeader";

const benefitIcons = ["farm", "chart", "leaf", "map", "calendar", "sprout", "users"] as const;

export function BenefitsSection() {
  return (
    <section id="beneficios" className="bg-neblina px-4 py-20 lg:px-6">
      <div className="mx-auto max-w-7xl">
        <SectionHeader eyebrow="Beneficios" title="Gestao mais clara para produzir melhor" />
        <div className="mt-12 grid gap-5 md:grid-cols-2 lg:grid-cols-3">
          {benefits.map((benefit, index) => (
            <article key={benefit} className="rounded-3xl bg-white p-6 shadow-card">
              <div className="flex h-12 w-12 items-center justify-center rounded-2xl bg-terra/10 text-terra">
                <LandingIcon name={benefitIcons[index]} />
              </div>
              <h3 className="mt-5 text-lg font-semibold leading-7 text-mata">{benefit}</h3>
            </article>
          ))}
        </div>
      </div>
    </section>
  );
}
