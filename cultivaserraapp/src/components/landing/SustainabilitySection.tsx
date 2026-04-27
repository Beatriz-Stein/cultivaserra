import { LandingIcon } from "./LandingIcons";

export function SustainabilitySection() {
  return (
    <section className="bg-serra px-4 py-20 lg:px-6">
      <div className="mx-auto grid max-w-7xl gap-8 lg:grid-cols-2 lg:items-center">
        <div>
          <p className="text-sm font-semibold uppercase tracking-[0.22em] text-terra">Tecnologia a servico do campo</p>
          <h2 className="mt-3 font-display text-3xl text-mata md:text-4xl">Informacao organizada para decisoes melhores</h2>
          <p className="mt-5 text-base leading-8 text-mata/75">
            A transformacao digital no campo permite que informacoes antes registradas em papel ou apenas na memoria do produtor sejam armazenadas, consultadas e analisadas de forma mais segura. O CultivaSerra aproxima tecnologia, sustentabilidade e producao agricola, oferecendo uma ferramenta simples para apoiar o dia a dia da propriedade rural.
          </p>
        </div>
        <div className="rounded-[2rem] bg-white p-8 shadow-card">
          <div className="flex h-14 w-14 items-center justify-center rounded-2xl bg-folha text-white">
            <LandingIcon name="sprout" />
          </div>
          <h3 className="mt-6 font-display text-2xl text-mata">Compromisso com a sustentabilidade</h3>
          <p className="mt-4 text-base leading-8 text-mata/75">
            O CultivaSerra busca contribuir com praticas agricolas mais sustentaveis ao incentivar o registro do uso do solo, o acompanhamento da rotacao de culturas e a analise da produtividade ao longo do tempo. A proposta e apoiar o produtor na construcao de uma agricultura mais organizada, eficiente e responsavel.
          </p>
        </div>
      </div>
    </section>
  );
}
