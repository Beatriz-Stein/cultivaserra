import { Link } from "react-router-dom";
import fotoCampo from "../../images/agronomo_02.jpg";

const titulo = "font-['Fraunces']";
const texto = "font-['Bricolage_Grotesque']";
const anotacao = "font-['Caveat']";

const passos = [
  { numero: "01", titulo: "Cadastre a propriedade", texto: "Informe o município e divida a área em talhões." },
  { numero: "02", titulo: "Envie o laudo de solo", texto: "O PDF do laboratório vira dados, sem digitar." },
  { numero: "03", titulo: "Acompanhe o plantio", texto: "Veja a fertilidade e a rotação sugerida." },
];

const fichaCampos: Array<[string, string]> = [
  ["Cultura atual", "Tomate"],
  ["Altitude", "850 m"],
  ["Declividade", "18%"],
  ["pH do solo", "5,1"],
];

// Forma base de uma curva de nível; repetida em escalas diferentes forma o "mapa topográfico"
const curvaBase =
  "M0,-100 C60,-104 112,-58 106,2 C100,62 48,98 -6,100 C-72,104 -112,48 -100,-6 C-92,-62 -56,-97 0,-100Z";
const escalasCurvas = [0.35, 0.6, 0.85, 1.1, 1.35, 1.6, 1.9, 2.2, 2.5];

function FundoSerra() {
  return (
    <div className="pointer-events-none absolute inset-0" aria-hidden="true">
      {/* Curvas de nível */}
      <svg className="absolute -right-40 -top-24 h-[720px] w-[720px] text-mata opacity-[0.09]" viewBox="-300 -300 600 600">
        {escalasCurvas.map((escala) => (
          <path
            key={escala}
            d={curvaBase}
            transform={`scale(${escala}) rotate(${escala * 12})`}
            fill="none"
            stroke="currentColor"
            strokeWidth="1.2"
            vectorEffect="non-scaling-stroke"
          />
        ))}
      </svg>

      {/* Serra, encosta com fileiras de café */}
      <svg className="absolute inset-x-0 bottom-0 h-[260px] w-full sm:h-[320px]" viewBox="0 0 1440 320" preserveAspectRatio="xMidYMax slice">
        <path
          className="fill-mata/[0.06]"
          d="M0 170 120 110 210 140 330 70 450 130 560 90 690 150 820 60 960 120 1080 80 1210 140 1330 100 1440 130V320H0Z"
        />
        <path className="fill-mata/[0.08]" d="M0 230 160 170 300 205 470 150 640 210 800 165 980 220 1150 170 1300 210 1440 185V320H0Z" />
        <path className="fill-folha/[0.12]" d="M0 270C240 220 480 215 720 245S1200 280 1440 240V320H0Z" />
        <g className="stroke-mata/[0.14]" fill="none" strokeWidth="2" strokeLinecap="round" strokeDasharray="1 9">
          {[0, 1, 2, 3, 4].map((linha) => (
            <path key={linha} d={`M-20 ${282 + linha * 9}C260 ${236 + linha * 9} 500 ${231 + linha * 9} 740 ${259 + linha * 9}S1210 ${292 + linha * 9} 1460 ${252 + linha * 9}`} />
          ))}
        </g>
      </svg>
    </div>
  );
}

export function HeroSection() {
  return (
    <section id="inicio" className={`relative overflow-hidden bg-neblina ${texto}`}>
      <FundoSerra />

      <div className="relative mx-auto grid min-h-[calc(100vh-80px)] max-w-7xl items-center gap-14 px-4 pb-40 pt-14 lg:grid-cols-[1.15fr_0.85fr] lg:px-6">
        <div>
          <p className={`${anotacao} -rotate-2 text-2xl text-terra`}>feito para quem planta na serra capixaba</p>

          <h1 className={`${titulo} group mt-3 text-5xl font-semibold leading-[1.02] tracking-tight text-mata sm:text-6xl lg:text-7xl`}>
            Seu solo diz o que{" "}
            <span className="relative inline-block italic text-folha">
              plantar
              <svg className="absolute -bottom-3 left-0 h-4 w-full text-terra" viewBox="0 0 200 16" preserveAspectRatio="none" aria-hidden="true">
                <path
                  d="M3 11C40 4 90 3 120 7s50 6 77-2"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="3"
                  strokeLinecap="round"
                  pathLength={1}
                  className="[stroke-dasharray:1] group-hover:animate-[desenhar_0.9s_ease-out]"
                />
                <style>{"@keyframes desenhar{from{stroke-dashoffset:1}to{stroke-dashoffset:0}}"}</style>
              </svg>
            </span>
            .
            <span className="mt-2 block font-normal text-mata/80">A gente ajuda a ouvir.</span>
          </h1>

          <p className="mt-8 max-w-xl text-lg leading-8 text-mata/75">
            O CultivaSerra reúne propriedades, talhões e análises de solo num só lugar e transforma esses dados em
            recomendações de rotação para pequenos e médios produtores do Espírito Santo.
          </p>

          <div className="mt-9 flex flex-wrap items-center gap-6">
            <Link
              to="/login"
              className="group relative inline-flex items-center gap-3 overflow-hidden rounded-full border-2 border-mata bg-mata px-7 py-3.5 font-semibold text-neblina"
            >
              <span className="absolute inset-0 -translate-x-full bg-terra transition-transform duration-500 ease-out group-hover:translate-x-0" />
              <span className="relative">Entrar no sistema</span>
              <span className="relative transition-transform duration-300 group-hover:translate-x-1">→</span>
            </Link>
            <a
              href="#projeto"
              className="group inline-flex items-center gap-2 font-semibold text-mata underline decoration-terra/40 decoration-2 underline-offset-8 transition hover:decoration-terra"
            >
              Como funciona
              <span className="transition-transform duration-300 group-hover:translate-y-1">↓</span>
            </a>
          </div>

          <ol className="mt-14 grid gap-6 border-t border-mata/15 pt-8 sm:grid-cols-3">
            {passos.map((passo) => (
              <li key={passo.numero} className="group cursor-default">
                <span className={`${titulo} text-3xl italic text-mata/25 transition-colors duration-300 group-hover:text-terra`}>
                  {passo.numero}
                </span>
                <span className="mt-2 block h-px w-8 bg-mata/30 transition-all duration-500 group-hover:w-full group-hover:bg-terra" />
                <p className="mt-3 font-semibold text-mata">{passo.titulo}</p>
                <p className="mt-1 text-sm leading-6 text-mata/65">{passo.texto}</p>
              </li>
            ))}
          </ol>
        </div>

        {/* Caderno de campo: foto colada e ficha do talhão */}
        <div className="relative mx-auto w-full max-w-sm lg:max-w-none">
          <figure className="absolute -top-10 right-2 z-10 w-40 rotate-6 bg-white p-2 pb-7 shadow-[0_12px_30px_rgba(41,75,41,0.18)] transition duration-500 hover:rotate-0 hover:scale-105 sm:w-44">
            <span className="absolute -top-3 left-1/2 h-6 w-16 -translate-x-1/2 -rotate-3 bg-folha/30" />
            <img src={fotoCampo} alt="Produtores consultando dados no meio da lavoura" className="aspect-square w-full object-cover" />
            <figcaption className={`${anotacao} absolute inset-x-0 bottom-1 text-center text-lg text-mata/70`}>visita de campo</figcaption>
          </figure>

          <article className="relative mt-16 -rotate-2 rounded-sm border border-mata/15 bg-[#fffdf6] p-7 shadow-[0_20px_45px_rgba(41,75,41,0.14)] transition duration-500 hover:-translate-y-1 hover:rotate-0">
            <div className="flex items-baseline justify-between border-b-2 border-double border-mata/20 pb-3">
              <p className="text-xs font-semibold uppercase tracking-[0.25em] text-terra">Ficha do talhão</p>
              <p className={`${titulo} text-2xl italic text-mata`}>nº 02</p>
            </div>

            <dl className="mt-5 space-y-3 text-sm">
              {fichaCampos.map(([rotulo, valor]) => (
                <div key={rotulo} className="group flex items-end gap-2">
                  <dt className="text-mata/60 transition-colors group-hover:text-mata">{rotulo}</dt>
                  <span className="mb-1 flex-1 border-b border-dotted border-mata/25" />
                  <dd className={`${titulo} text-lg font-semibold text-mata`}>{valor}</dd>
                </div>
              ))}
            </dl>

            <div className="mt-6 rounded-sm bg-neblina/70 p-4">
              <p className="text-xs font-semibold uppercase tracking-[0.2em] text-terra">Próxima rotação</p>
              <p className={`${titulo} mt-1 text-xl text-mata`}>
                Feijão <span className="text-mata/40">→</span> Brássicas
              </p>
              <p className={`${anotacao} mt-1 text-xl leading-6 text-terra`}>fazer calagem antes do plantio!</p>
            </div>

            <span
              className={`${titulo} absolute -right-4 bottom-20 rotate-[-14deg] rounded border-2 border-terra/60 px-3 py-1 text-sm font-semibold uppercase tracking-[0.2em] text-terra/70`}
            >
              Analisado
            </span>
          </article>
        </div>
      </div>
    </section>
  );
}
