import { Link } from "react-router-dom";
import { AboutSection } from "../components/landing/AboutSection";
import { BenefitsSection } from "../components/landing/BenefitsSection";
import { FeaturesSection } from "../components/landing/FeaturesSection";
import { HeroSection } from "../components/landing/HeroSection";
import { HowItWorksSection } from "../components/landing/HowItWorksSection";
import { LandingFooter } from "../components/landing/LandingFooter";
import { LandingHeader } from "../components/landing/LandingHeader";
import { SustainabilitySection } from "../components/landing/SustainabilitySection";
import { TargetAudienceSection } from "../components/landing/TargetAudienceSection";

export function LandingPage() {
  return (
    <div className="min-h-screen bg-neblina font-body text-mata">
      <LandingHeader />
      <main>
        <HeroSection />
        <AboutSection />
        <FeaturesSection />
        <TargetAudienceSection />
        <BenefitsSection />
        <SustainabilitySection />
        <HowItWorksSection />
        <section className="bg-mata px-4 py-20 text-white lg:px-6">
          <div className="mx-auto max-w-4xl text-center">
            <h2 className="font-display text-3xl md:text-5xl">Pronto para organizar melhor sua producao?</h2>
            <p className="mt-5 text-base leading-8 text-neblina/80">
              Com o CultivaSerra, o produtor rural conta com uma ferramenta digital para registrar, acompanhar e planejar o uso do solo de forma mais eficiente.
            </p>
            <div className="mt-8 flex flex-col justify-center gap-3 sm:flex-row">
              <Link className="rounded-full bg-folha px-6 py-3 font-semibold text-white transition hover:bg-terra" to="/login">
                Acessar o sistema
              </Link>
              <a className="rounded-full border border-white/25 px-6 py-3 font-semibold text-white transition hover:bg-white/10" href="#projeto">
                Saiba mais
              </a>
            </div>
          </div>
        </section>
      </main>
      <LandingFooter />
    </div>
  );
}
