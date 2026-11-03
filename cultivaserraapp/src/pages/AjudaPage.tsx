import { Link } from "react-router-dom";

/**
 * Orientação sobre o sistema: passo a passo, o que cada tela faz, glossário e dúvidas comuns.
 * Responde à falta de orientação sobre os serviços apontada em avaliações de sistemas agrícolas
 * (Alencar et al., 2023) e ao ganho de uso com material de apoio (Reffatti, Porto e Barbosa, 2023).
 */

const passos = [
  { titulo: "Cadastre a propriedade", texto: "O nome do sítio e o município. Se quiser, escolha uma foto.", para: "/propriedades/nova", acao: "Cadastrar propriedade" },
  { titulo: "Cadastre os talhões", texto: "Cada área de plantio: nome, tamanho, como é o terreno e se tem irrigação.", para: "/propriedades", acao: "Ver propriedades" },
  { titulo: "Registre a análise de solo", texto: "Envie o PDF do laboratório ou uma foto do laudo de papel (o sistema lê os números sozinho), ou digite os valores.", para: "/propriedades", acao: "Escolher talhão" },
  { titulo: "Veja o resultado e o que plantar", texto: "O sistema explica o que a terra precisa e sugere culturas, sempre dizendo o porquê.", para: "/recomendacoes", acao: "O que plantar" },
  { titulo: "Acompanhe o plantio até a colheita", texto: "Anote adubação, irrigação, pragas e o clima. No fim, registre a colheita.", para: "/plantios", acao: "Ver plantios" },
];

const telas = [
  { nome: "Início", texto: "O resumo da propriedade: o que precisa de atenção, os talhões e as próximas colheitas." },
  { nome: "Propriedades", texto: "Seus sítios e talhões. No botão ⋯ de cada talhão você envia o laudo, edita ou exclui." },
  { nome: "Plantios", texto: "Tudo o que está plantado, com quanto falta para colher e o histórico de cada lavoura." },
  { nome: "O que plantar", texto: "Escolha um talhão e veja as culturas mais indicadas para o solo, a altitude e o que já foi plantado." },
  { nome: "Culturas", texto: "Informações de cada cultura: tempo até a colheita, água, adubo e efeito no solo." },
];

const glossario: Array<[string, string]> = [
  ["Talhão", "Cada área de plantio dentro da propriedade, como \"Talhão do café\" ou \"Horta de baixo\"."],
  ["Hectare (ha)", "Medida de área: 10.000 m², mais ou menos um campo de futebol."],
  ["Laudo de solo", "O resultado que o laboratório entrega depois de analisar a terra coletada no talhão."],
  ["pH", "Mostra se a terra está ácida (\"azeda\"). Para a maioria das plantas, o bom fica entre 6,0 e 7,0."],
  ["Calagem", "Jogar calcário na terra para corrigir a acidez. Deve ser feita de 60 a 90 dias antes de plantar."],
  ["Matéria orgânica", "Restos de plantas e esterco no solo. Deixa a terra fofa e guarda água."],
  ["Alumínio", "Elemento que, em excesso, queima as raízes. Quanto menos, melhor."],
  ["Saturação por bases (V%)", "Quanto do solo está ocupado por nutrientes bons. É usada para calcular o calcário."],
  ["Rotação de culturas", "Plantar culturas diferentes em sequência no mesmo talhão, para cansar menos a terra e diminuir pragas."],
  ["Adubação verde", "Plantas como crotalária e mucuna, plantadas para proteger e alimentar o solo, não para vender."],
  ["Sequeiro", "Lavoura sem irrigação, que depende só da chuva."],
];

const duvidas: Array<[string, string]> = [
  [
    "A leitura do laudo pode errar?",
    "Pode, principalmente com foto tremida ou escura. Por isso, depois de ler o laudo o sistema mostra a tela \"Confira os valores lidos do laudo\": compare cada número com o papel e corrija o que estiver diferente. Se não gostar da leitura, use \"Descartar leitura\".",
  ],
  [
    "Quem decide o que fazer no solo?",
    "Regras fixas, com as faixas de interpretação do Incaper para o Espírito Santo (Prezotti et al., 2007). A dose de calcário é calculada pelo método da saturação por bases, conforme a cultura do talhão. A leitura automática só copia os números do laudo; ela não decide nada. As doses de calcário e adubo devem ser confirmadas com um técnico ou com o Incaper.",
  ],
  [
    "Como coloco o CultivaSerra na tela do celular?",
    "Abra o sistema no navegador do celular. No Android, toque nos três pontinhos e em \"Adicionar à tela inicial\". No iPhone, toque em compartilhar e em \"Adicionar à Tela de Início\".",
  ],
  [
    "Preciso de internet?",
    "Sim, para salvar e consultar os dados. O sistema foi feito para gastar pouca internet; enviar o laudo é a parte que mais usa. Fotos são reduzidas antes de enviar.",
  ],
  [
    "Meus dados ficam com quem?",
    "Cada pessoa só vê as próprias propriedades. O laudo não fica guardado no serviço de leitura: o PDF é apagado de lá logo depois que os números são lidos, e a foto nem chega a ser guardada.",
  ],
];

function Numero({ n }: { n: number }) {
  return <span className="flex h-8 w-8 shrink-0 items-center justify-center rounded-full bg-mata text-sm font-semibold text-white">{n}</span>;
}

export function AjudaPage() {
  return (
    <div className="mx-auto grid max-w-4xl gap-6">
      <div>
        <h1 className="text-xl font-semibold text-mata md:text-2xl">Ajuda</h1>
        <p className="mt-1 text-sm text-mata/60">Como usar o CultivaSerra, o que cada tela faz e o significado das palavras do laudo.</p>
      </div>

      <section className="rounded-lg border border-black/10 bg-white p-5 md:p-6">
        <h2 className="font-semibold text-mata">Passo a passo</h2>
        <ol className="mt-4 grid gap-4">
          {passos.map((passo, indice) => (
            <li key={passo.titulo} className="flex flex-col gap-3 sm:flex-row sm:items-center sm:justify-between">
              <div className="flex gap-3">
                <Numero n={indice + 1} />
                <div>
                  <p className="font-semibold text-mata">{passo.titulo}</p>
                  <p className="text-sm text-mata/65">{passo.texto}</p>
                </div>
              </div>
              <Link
                to={passo.para}
                className="ml-11 shrink-0 self-start rounded-full border border-mata/30 px-4 py-2 text-sm font-semibold text-mata transition hover:border-mata hover:bg-mata/5 sm:ml-0 sm:self-center"
              >
                {passo.acao}
              </Link>
            </li>
          ))}
        </ol>
      </section>

      <section className="rounded-lg border border-black/10 bg-white p-5 md:p-6">
        <h2 className="font-semibold text-mata">O que cada tela faz</h2>
        <dl className="mt-4 grid gap-3 sm:grid-cols-2">
          {telas.map((tela) => (
            <div key={tela.nome} className="rounded-md bg-[#f3f2ee] p-4">
              <dt className="font-semibold text-mata">{tela.nome}</dt>
              <dd className="mt-1 text-sm text-mata/70">{tela.texto}</dd>
            </div>
          ))}
        </dl>
      </section>

      <section className="rounded-lg border border-black/10 bg-white p-5 md:p-6">
        <h2 className="font-semibold text-mata">Palavras do laudo e do campo</h2>
        <dl className="mt-4 divide-y divide-black/10">
          {glossario.map(([termo, significado]) => (
            <div key={termo} className="grid gap-1 py-3 sm:grid-cols-[200px_1fr] sm:gap-4">
              <dt className="font-semibold text-mata">{termo}</dt>
              <dd className="text-sm text-mata/70">{significado}</dd>
            </div>
          ))}
        </dl>
      </section>

      <section className="rounded-lg border border-black/10 bg-white p-5 md:p-6">
        <h2 className="font-semibold text-mata">Dúvidas comuns</h2>
        <div className="mt-3 grid gap-2">
          {duvidas.map(([pergunta, resposta]) => (
            <details key={pergunta} className="group rounded-md border border-black/10 px-4 py-3 open:bg-[#f3f2ee]">
              <summary className="flex cursor-pointer list-none items-center justify-between gap-3 font-semibold text-mata">
                {pergunta}
                <span className="text-mata/50 transition-transform group-open:rotate-180" aria-hidden="true">
                  ⌄
                </span>
              </summary>
              <p className="mt-2 text-sm leading-6 text-mata/75">{resposta}</p>
            </details>
          ))}
        </div>
      </section>
    </div>
  );
}
