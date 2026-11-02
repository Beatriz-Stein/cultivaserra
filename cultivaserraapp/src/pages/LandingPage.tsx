import { Link } from "react-router-dom";
import { Carrossel, type Slide } from "../components/Carrossel";
import fotoCafe from "../images/inicio-cafe.jpg";
import fotoCanteiros from "../images/inicio-canteiros.jpg";
import fotoProdutor from "../images/inicio-produtor.jpg";
import fotoSerra from "../images/inicio-serra.jpg";
import logo from "../images/logo-icone.png";

type IconName = "propriedade" | "laudo" | "plantio" | "solo" | "aviso" | "sugestao";

const iconPaths: Record<IconName, string> = {
  propriedade: "M4 20V9l8-5 8 5v11M9 20v-5h6v5M4 20h16",
  laudo: "M7 3h7l5 5v13H7V3Zm7 0v5h5M10 13h6m-6 4h6",
  plantio: "M12 21V10m0 0C8 10 5 8 4 4c4 0 7 2 8 6Zm0 0c4 0 7-2 8-6-4 0-7 2-8 6Z",
  solo: "M4 17c5-3 11-3 16 0M5 13c4-2 10-2 14 0M8 9c3-1 5-1 8 0M12 4v5",
  aviso: "M12 9v4m0 3.5v.5M10.3 3.9 2.6 17.3A2 2 0 0 0 4.3 20h15.4a2 2 0 0 0 1.7-2.7L13.7 3.9a2 2 0 0 0-3.4 0Z",
  sugestao: "M9 21h6m-6-4h6m-3-15a7 7 0 0 0-4 12.74V16h8v-1.26A7 7 0 0 0 12 2Z",
};

function Icone({ name }: { name: IconName }) {
  return (
    <svg className="h-6 w-6 shrink-0" viewBox="0 0 24 24" aria-hidden="true" fill="none">
      <path d={iconPaths[name]} stroke="currentColor" strokeWidth="1.7" strokeLinecap="round" strokeLinejoin="round" />
    </svg>
  );
}

const passos: Array<{ icone: IconName; titulo: string; texto: string }> = [
  { icone: "propriedade", titulo: "Cadastre a propriedade", texto: "Informe o município e separe a terra em talhões, como “Talhão do café” ou “Horta de baixo”." },
  { icone: "laudo", titulo: "Registre a análise de solo", texto: "Digite os valores do laudo ou envie o PDF do laboratório, que o sistema preenche sozinho." },
  { icone: "plantio", titulo: "Acompanhe o plantio", texto: "Anote o que plantou, as adubações e o que aconteceu até a colheita." },
];

const recursos: Array<{ icone: IconName; titulo: string; texto: string }> = [
  { icone: "solo", titulo: "Resultado do solo sem complicação", texto: "Cada número do laudo vem explicado em palavras simples: o que está bom e o que precisa corrigir." },
  { icone: "aviso", titulo: "Avisos do que fazer", texto: "A tela inicial mostra o que precisa de atenção em cada talhão, como calagem ou colheita atrasada." },
  { icone: "sugestao", titulo: "Sugestão do que plantar", texto: "Com base no solo, na altitude e no que já foi plantado, o sistema indica as culturas mais adequadas e explica o porquê." },
  { icone: "plantio", titulo: "Histórico de cada área", texto: "Tudo o que foi plantado fica registrado, para planejar a rotação e cuidar melhor da terra." },
];

// Fotos: Unsplash (licença livre), em alta resolução.
const slidesAbertura: Slide[] = [
  {
    foto: fotoCafe,
    alt: "Galhos de café com frutos maduros e a montanha ao fundo",
    etiqueta: "Para quem planta na serra capixaba",
    titulo: "Acompanhe seu plantio e entenda o que o seu solo precisa",
    texto: "Propriedade, talhões, análises de solo e plantios num só lugar, com explicação simples do que fazer em cada área.",
  },
  {
    foto: fotoSerra,
    alt: "Cafezal plantado em curvas de nível na encosta da serra",
    etiqueta: "Análise de solo",
    titulo: "O laudo do laboratório em palavras simples",
    texto: "Envie o PDF e o sistema preenche os valores sozinho. Depois mostra o que está bom e o que precisa corrigir.",
  },
  {
    foto: fotoCanteiros,
    alt: "Canteiros de couve e repolho vistos de cima",
    etiqueta: "O que plantar",
    titulo: "Saiba o que plantar e quando agir",
    texto: "Sugestões de cultivo pelo solo, pela altitude e pelo histórico da área, e avisos de calagem e colheita na tela inicial.",
  },
];

const destaques = [
  { titulo: "Gratuito", texto: "Sem custo para o produtor." },
  { titulo: "No celular", texto: "Funciona no celular e no computador." },
  { titulo: "Linguagem simples", texto: "Sem termos difíceis." },
  { titulo: "Feito no ES", texto: "Pensado para a serra capixaba." },
];

/** Prévia do painel, no mesmo estilo da tela real do sistema. */
function PreviaPainel() {
  return (
    <div className="rounded-lg border border-black/10 bg-white shadow-sm" aria-hidden="true">
      <div className="flex items-center justify-between gap-3 border-b border-black/10 px-4 py-3">
        <div className="min-w-0">
          <p className="text-sm font-semibold text-mata">Sítio Boa Vista</p>
          <p className="text-xs text-mata/55">Venda Nova do Imigrante · 4 talhões</p>
        </div>
        <span className="shrink-0 whitespace-nowrap rounded-full bg-folha/15 px-2.5 py-1 text-xs font-semibold text-mata">2 plantios</span>
      </div>
      <ul className="divide-y divide-black/10 text-sm">
        <li className="flex gap-3 px-4 py-3">
          <span className="mt-1.5 h-2 w-2 shrink-0 rounded-full bg-amber-500" />
          <div>
            <p className="font-semibold text-mata">Horta de Baixo: solo ácido</p>
            <p className="text-mata/60">Aplique calcário antes do próximo plantio.</p>
          </div>
        </li>
        <li className="flex gap-3 px-4 py-3">
          <span className="mt-1.5 h-2 w-2 shrink-0 rounded-full bg-folha" />
          <div>
            <p className="font-semibold text-mata">Talhão do Café</p>
            <p className="text-mata/60">Faltam 38 dias para a colheita.</p>
          </div>
        </li>
        <li className="flex gap-3 px-4 py-3">
          <span className="mt-1.5 h-2 w-2 shrink-0 rounded-full bg-sky-500" />
          <div>
            <p className="font-semibold text-mata">Área Nova: sem análise de solo</p>
            <p className="text-mata/60">Registre o laudo para receber sugestões.</p>
          </div>
        </li>
      </ul>
    </div>
  );
}

export function LandingPage() {
  return (
    <div className="min-h-screen bg-[#f3f2ee] font-body text-mata">
      <header className="sticky top-0 z-40 border-b border-black/10 bg-white">
        <div className="mx-auto flex h-14 max-w-6xl items-center justify-between gap-4 px-4">
          <Link to="/" className="flex items-center gap-2" aria-label="CultivaSerra, página inicial">
            <img src={logo} alt="" className="h-9 w-9 rounded object-contain" />
            <span className="text-base font-semibold">CultivaSerra</span>
          </Link>
          <nav className="flex items-center gap-1 sm:gap-2" aria-label="Acesso">
            <Link to="/registrar" className="hidden rounded-full px-4 py-2 text-sm font-semibold text-mata/70 transition hover:bg-black/5 hover:text-mata sm:block">
              Criar conta
            </Link>
            <Link to="/login" className="rounded-full border border-mata px-5 py-2 text-sm font-semibold text-mata transition hover:bg-mata/5">
              Entrar
            </Link>
          </nav>
        </div>
      </header>

      <main>
        {/* Abertura */}
        <Carrossel
          slides={slidesAbertura}
          rotulo="Apresentação do CultivaSerra"
          destaque
          className="h-[calc(100svh-56px)] min-h-[580px] max-h-[820px]"
          acoes={
            <div className="flex flex-col gap-3 sm:flex-row">
              <Link to="/registrar" className="rounded-full bg-white px-8 py-3 text-center font-semibold text-mata transition hover:bg-neblina">
                Criar conta grátis
              </Link>
              <Link
                to="/login"
                className="rounded-full border border-white/60 px-8 py-3 text-center font-semibold text-white transition hover:border-white hover:bg-white/10"
              >
                Já tenho conta
              </Link>
            </div>
          }
        />

        {/* Faixa de destaques */}
        <section className="border-b border-black/10 bg-white">
          <ul className="mx-auto grid max-w-6xl grid-cols-2 gap-x-4 gap-y-5 px-4 py-6 md:grid-cols-4">
            {destaques.map((item) => (
              <li key={item.titulo} className="flex items-start gap-3">
                <span className="mt-0.5 flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-folha/15 text-mata">
                  <svg className="h-4 w-4" viewBox="0 0 24 24" fill="none" aria-hidden="true">
                    <path d="m5 12 5 5 9-10" stroke="currentColor" strokeWidth="2.2" strokeLinecap="round" strokeLinejoin="round" />
                  </svg>
                </span>
                <div>
                  <p className="text-sm font-semibold text-mata">{item.titulo}</p>
                  <p className="text-xs leading-5 text-mata/60">{item.texto}</p>
                </div>
              </li>
            ))}
          </ul>
        </section>

        {/* Como funciona */}
        <section className="mx-auto max-w-6xl px-4 py-12 md:py-16">
          <h2 className="text-2xl font-semibold text-mata md:text-3xl">Como funciona</h2>
          <p className="mt-2 text-mata/65">Três passos para começar.</p>
          <ol className="mt-8 grid gap-4 md:grid-cols-3">
            {passos.map((passo, indice) => (
              <li key={passo.titulo} className="rounded-lg border border-black/10 bg-white p-6">
                <div className="flex items-center gap-3">
                  <span className="flex h-10 w-10 items-center justify-center rounded-full bg-mata text-white">
                    <Icone name={passo.icone} />
                  </span>
                  <span className="text-sm font-semibold text-mata/45">Passo {indice + 1}</span>
                </div>
                <h3 className="mt-4 text-lg font-semibold text-mata">{passo.titulo}</h3>
                <p className="mt-1 text-sm leading-6 text-mata/65">{passo.texto}</p>
              </li>
            ))}
          </ol>
        </section>

        {/* O que o sistema mostra */}
        <section className="border-y border-black/10 bg-white">
          <div className="mx-auto grid max-w-6xl items-center gap-10 px-4 py-12 md:py-16 lg:grid-cols-[1fr_420px] lg:gap-14">
            <div>
              <h2 className="text-2xl font-semibold text-mata md:text-3xl">O que você encontra no sistema</h2>
              <div className="mt-8 grid gap-6 sm:grid-cols-2">
                {recursos.map((recurso) => (
                  <div key={recurso.titulo} className="flex gap-3">
                    <span className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-folha/15 text-mata">
                      <Icone name={recurso.icone} />
                    </span>
                    <div>
                      <h3 className="font-semibold text-mata">{recurso.titulo}</h3>
                      <p className="mt-1 text-sm leading-6 text-mata/65">{recurso.texto}</p>
                    </div>
                  </div>
                ))}
              </div>
            </div>
            <div>
              <p className="mb-2 text-xs font-semibold uppercase tracking-wide text-mata/45">Exemplo da tela inicial</p>
              <PreviaPainel />
            </div>
          </div>
        </section>

        {/* Origem do projeto */}
        <section className="mx-auto max-w-6xl px-4 py-12 md:py-16">
          <div className="grid overflow-hidden rounded-lg border border-black/10 bg-white md:grid-cols-[2fr_3fr]">
            <img src={fotoProdutor} alt="Produtor de chapéu de palha falando ao celular na lavoura" className="h-72 w-full object-cover object-[center_35%] md:h-80" />
            <div className="flex flex-col justify-center p-6 md:p-10">
              <h2 className="text-2xl font-semibold text-mata">Feito a partir da conversa com quem planta</h2>
              <p className="mt-3 leading-7 text-mata/70">
                O CultivaSerra nasceu de entrevistas com produtores de Santa Leopoldina (ES). As telas foram pensadas para
                quem não tem costume com computador: linguagem do dia a dia, poucos passos e explicação em cada campo.
              </p>
              <p className="mt-3 text-sm text-mata/55">Projeto de Trabalho de Conclusão de Curso.</p>
            </div>
          </div>
        </section>

        {/* Chamada final */}
        <section className="bg-mata">
          <div className="mx-auto flex max-w-6xl flex-col items-start gap-6 px-4 py-12 md:flex-row md:items-center md:justify-between">
            <div>
              <h2 className="text-2xl font-semibold text-white">Comece pela sua propriedade</h2>
              <p className="mt-1 text-white/75">O cadastro é rápido e gratuito.</p>
            </div>
            <Link to="/registrar" className="rounded-full bg-white px-8 py-3 font-semibold text-mata transition hover:bg-neblina">
              Criar conta grátis
            </Link>
          </div>
        </section>
      </main>

      <footer className="bg-white">
        <div className="mx-auto flex max-w-6xl flex-col gap-2 px-4 py-6 text-sm text-mata/55 sm:flex-row sm:items-center sm:justify-between">
          <p>CultivaSerra · {new Date().getFullYear()}</p>
          <p>Monitoramento de plantio para a agricultura da serra capixaba</p>
        </div>
      </footer>
    </div>
  );
}
