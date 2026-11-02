// Cria (ou recria) uma conta de demonstração do CultivaSerra com dados realistas,
// para apresentação à banca e testes de usabilidade.
//
// Uso (com a API rodando):  node scripts/dados-demo.mjs
// Opcional:                 API_URL=http://localhost:8080/api node scripts/dados-demo.mjs
//
// Só mexe na conta de demonstração: apaga as propriedades DELA e cadastra tudo de novo.

const API = process.env.API_URL ?? "http://localhost:8080/api";
const CONTA = { nome: "João da Silva", email: "demo@cultivaserra.com", senha: "demo1234", perfil: "AGRICULTOR" };

let token = null;

async function chamar(metodo, caminho, corpo) {
  const resposta = await fetch(API + caminho, {
    method: metodo,
    headers: {
      "Content-Type": "application/json",
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
    },
    body: corpo ? JSON.stringify(corpo) : undefined,
  });
  if (!resposta.ok) {
    const texto = await resposta.text();
    throw new Error(`${metodo} ${caminho} -> ${resposta.status} ${texto}`);
  }
  return resposta.status === 204 ? null : resposta.json();
}

/** Data ISO (aaaa-mm-dd) deslocada em dias a partir de hoje. */
function dias(deslocamento) {
  const data = new Date();
  data.setDate(data.getDate() + deslocamento);
  data.setMinutes(data.getMinutes() - data.getTimezoneOffset());
  return data.toISOString().slice(0, 10);
}

function porNome(lista, nome, campo = "nome") {
  const alvo = nome.normalize("NFD").replace(/\p{M}/gu, "").toLowerCase();
  const item = lista.find((x) => String(x[campo]).normalize("NFD").replace(/\p{M}/gu, "").toLowerCase().startsWith(alvo));
  if (!item) throw new Error(`Não encontrei "${nome}"`);
  return item;
}

async function entrar() {
  try {
    await chamar("POST", "/auth/registrar", CONTA);
    console.log("Conta de demonstração criada.");
  } catch (erro) {
    if (!String(erro.message).includes("Já existe")) throw erro;
  }
  const login = await chamar("POST", "/auth/login", { email: CONTA.email, senha: CONTA.senha });
  token = login.token;
}

async function limpar() {
  const propriedades = await chamar("GET", "/propriedades");
  for (const propriedade of propriedades) {
    await chamar("DELETE", `/propriedades/${propriedade.id}`);
  }
  if (propriedades.length) console.log(`Removidas ${propriedades.length} propriedade(s) antigas da demonstração.`);
}

async function plantio(talhaoId, culturaId, dados, ocorrencias = [], encerramento = null) {
  const criado = await chamar("POST", `/talhoes/${talhaoId}/plantios`, { culturaId, ...dados });
  for (const ocorrencia of ocorrencias) {
    await chamar("POST", `/plantios/${criado.id}/ocorrencias`, ocorrencia);
  }
  if (encerramento) {
    await chamar("PATCH", `/plantios/${criado.id}/encerrar`, encerramento);
  }
  return criado;
}

async function main() {
  await entrar();
  await limpar();

  const [municipios, culturas, tiposSolo, tiposIrrigacao] = await Promise.all([
    chamar("GET", "/municipios"),
    chamar("GET", "/culturas"),
    chamar("GET", "/tipos-solo"),
    chamar("GET", "/tipos-irrigacao"),
  ]);
  const cultura = (nome) => porNome(culturas, nome).id;
  const solo = (nome) => Number(porNome(tiposSolo, nome, "label").value);
  const irrigacao = (nome) => Number(porNome(tiposIrrigacao, nome, "label").value);

  const sitio = await chamar("POST", "/propriedades", {
    nome: "Sítio Boa Vista",
    municipioId: porNome(municipios, "Venda Nova").id,
    localizacao: "Comunidade de Alto Bananeiras",
    areaTotal: 12,
    foto: "sugerida:cafezal",
  });

  const talhao = (dados) => chamar("POST", `/propriedades/${sitio.id}/talhoes`, dados);

  const cafe = await talhao({
    nome: "Talhão do Café",
    area: 4,
    altitude: 950,
    declividade: 25,
    tipoSoloId: solo("Latossolo"),
    tipoIrrigacaoId: irrigacao("Gotejamento"),
    exposicaoSolar: "SOLDAMANHA",
    riscoErosao: "ALTO",
    observacoes: "Encosta voltada para o nascente, plantio em nível.",
  });
  const horta = await talhao({
    nome: "Horta de Baixo",
    area: 0.8,
    altitude: 820,
    declividade: 5,
    tipoSoloId: solo("Cambissolo"),
    tipoIrrigacaoId: irrigacao("Asper"),
    exposicaoSolar: "SOLPLENO",
    riscoErosao: "BAIXO",
  });
  const meio = await talhao({
    nome: "Talhão do Meio",
    area: 2,
    altitude: 870,
    declividade: 12,
    tipoSoloId: solo("Argissolo"),
    tipoIrrigacaoId: irrigacao("Sequeiro"),
    exposicaoSolar: "SOLPLENO",
    riscoErosao: "MEDIO",
  });
  await talhao({ nome: "Área Nova", area: 1.5, altitude: 900, declividade: 15, riscoErosao: "MEDIO" });

  // Análises de solo: uma boa, uma ácida e uma intermediária
  await chamar("POST", `/talhoes/${cafe.id}/analises-solo`, {
    dataAnalise: dias(-120), ph: 5.9, materiaOrganica: 3.2, fosforo: 18, potassio: 160, calcio: 3.5, magnesio: 1.2,
    aluminio: 0, hAl: 3.0, pRem: 30, profundidade: "0-20", textura: "Argilosa",
  });
  await chamar("POST", `/talhoes/${horta.id}/analises-solo`, {
    dataAnalise: dias(-60), ph: 5.0, materiaOrganica: 2.4, fosforo: 9, potassio: 70, calcio: 1.4, magnesio: 0.5,
    aluminio: 0.6, hAl: 5.0, pRem: 35, profundidade: "0-20", textura: "Média",
  });
  await chamar("POST", `/talhoes/${meio.id}/analises-solo`, {
    dataAnalise: dias(-180), ph: 5.6, materiaOrganica: 2.0, fosforo: 6, potassio: 50, calcio: 2.5, magnesio: 0.8,
    aluminio: 0.1, hAl: 3.5, pRem: 28, profundidade: "0-20", textura: "Média",
  });

  // Café em produção há alguns anos
  await plantio(cafe.id, cultura("Café"), {
    dataInicio: dias(-3 * 365), dataPrevisaoColheita: dias(200), areaPlantada: 4,
    observacoes: "Catuaí Vermelho, espaçamento 2,5 x 0,8 m.",
  }, [
    { tipo: "ADUBACAO", dataOcorrencia: dias(-45), descricao: "Adubação de cobertura com 20-05-20, 150 g por planta." },
    { tipo: "PRAGA_DOENCA", dataOcorrencia: dias(-12), descricao: "Sinais de broca em alguns frutos na parte de cima do talhão." },
    { tipo: "TRATO_CULTURAL", dataOcorrencia: dias(-5), descricao: "Roçada nas entrelinhas, palhada mantida no solo." },
  ]);

  // Horta: brássicas já colhidas e alface quase pronta
  await plantio(horta.id, cultura("Brássicas"), { dataInicio: dias(-200), areaPlantada: 0.8 }, [
    { tipo: "IRRIGACAO", dataOcorrencia: dias(-150), descricao: "Irrigação por aspersão em dias alternados." },
  ], { status: "COLHIDO", dataFim: dias(-80), produtividade: 22000, observacoes: "Boa colheita de repolho." });
  await plantio(horta.id, cultura("Alface"), { dataInicio: dias(-50), areaPlantada: 0.6 }, [
    { tipo: "ADUBACAO", dataOcorrencia: dias(-48), descricao: "Esterco curtido nos canteiros antes do transplante." },
    { tipo: "IRRIGACAO", dataOcorrencia: dias(-3), descricao: "Aumentei a irrigação por causa do calor." },
    { tipo: "OBSERVACAO", dataOcorrencia: dias(-1), descricao: "Cabeças formando bem, algumas folhas com bordas queimadas." },
  ]);

  // Talhão do Meio: tomate colhido, agora livre para o próximo plantio
  await plantio(meio.id, cultura("Tomate"), { dataInicio: dias(-230), areaPlantada: 1.5 }, [
    { tipo: "PRAGA_DOENCA", dataOcorrencia: dias(-170), descricao: "Requeima nas folhas de baixo após semana chuvosa." },
    { tipo: "CLIMA", dataOcorrencia: dias(-150), descricao: "Granizo leve, poucos danos." },
  ], { status: "COLHIDO", dataFim: dias(-100), produtividade: 45000 });

  console.log("\nPronto! Entre no sistema com:");
  console.log(`  E-mail: ${CONTA.email}`);
  console.log(`  Senha:  ${CONTA.senha}`);
}

main().catch((erro) => {
  console.error("Falhou:", erro.message);
  process.exit(1);
});
