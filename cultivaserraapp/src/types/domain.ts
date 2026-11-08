export interface Propriedade {
  id: number;
  usuarioId: number;
  municipioId: number;
  municipioNome: string;
  regiaoAgricolaId?: number;
  regiaoAgricolaNome?: string;
  nome: string;
  localizacao?: string;
  areaTotal?: number;
  areaCultivavel?: number;
  altitude?: number;
  declividade?: number;
  observacoes?: string;
  /** "sugerida:<chave>" ou foto enviada (data URL). */
  foto?: string | null;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface Talhao {
  id: number;
  propriedadeId: number;
  nome: string;
  area?: number;
  tipoSoloId?: number;
  tipoSoloNome?: string;
  tipoIrrigacaoId?: number;
  tipoIrrigacaoNome?: string;
  altitude?: number;
  declividade?: number;
  exposicaoSolar?: string;
  riscoErosao?: string;
  observacoes?: string;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface AnaliseSolo {
  id: number;
  talhaoId: number;
  dataAnalise: string;
  ph?: number;
  materiaOrganica?: number;
  fosforo?: number;
  potassio?: number;
  calcio?: number;
  magnesio?: number;
  enxofre?: number;
  aluminio?: number;
  hAl?: number;
  sodio?: number;
  pRem?: number;
  ctcTotal?: number;
  ctcEfetiva?: number;
  textura?: string;
  profundidade?: string;
  observacoes?: string;
  arquivoLaudo?: string;
}

export interface AnaliseSoloImportacaoResponse {
  mensagem: string;
  analiseId: number;
  arquivo: string;
  /** Pontos que o produtor deve conferir no laudo (valores fora do normal, conversões, várias amostras). */
  avisos: string[];
}

export interface FertilidadeSoloResponse {
  analiseSoloId: number;
  talhaoId: number;
  dataAnalise: string;
  /** Nulos quando o laudo não traz o necessário para a conta (ex.: sem H + Al não há CTC total nem V%). */
  somaBases: number | null;
  ctcTotal: number | null;
  ctcEfetiva: number | null;
  saturacaoBases: number | null;
  saturacaoAluminio: number | null;
  indiceFertilidade: number;
  classificacaoPh: string;
  classificacaoMateriaOrganica: string;
  classificacaoFosforo: string;
  classificacaoPotassio: string;
  classificacaoCalcio: string;
  classificacaoMagnesio: string;
  classificacaoAluminio: string;
  classificacaoSaturacaoBases: string;
  classificacaoSaturacaoAluminio: string;
  classificacaoIndiceFertilidade: string;
  recomendacaoCalagem: string;
  recomendacaoGessagem: string;
  recomendacaoFosforo: string;
  recomendacaoPotassio: string;
  recomendacaoMateriaOrganica: string;
  diagnosticoGeral: string;
  /** Cultura do plantio do talhão usada como referência; null quando não há plantio. */
  culturaReferencia: string | null;
  baseInterpretacao: string;
  saturacaoBasesDesejada: number;
  /** Calcário PRNT 100% em t/ha (camada de 0 a 20 cm); null para amostra de 20 a 40 cm ou quando falta o H + Al. */
  necessidadeCalagem: number | null;
  referenciaFosforo: string;
  referenciaPotassio: string;
  fonte: string;
  /** Classes do Quadro 5 do Manual (p. 16), só informativas. */
  classificacaoAcidezPotencial: string;
  classificacaoSomaBases: string;
  classificacaoCtcTotal: string;
  classificacaoCtcEfetiva: string;
  classificacaoEnxofre: string;
  /** "dolomítico", "calcítico" ou "dolomítico ou calcítico", pela relação Ca:Mg; null sem Ca e Mg. */
  tipoCalcario: string | null;
  /** Dose máxima de calcário por aplicação, em t/ha (Manual, p. 46; 2 t/ha/ano para perenes, p. 223). */
  doseMaximaCalcarioPorAplicacao: number;
  /** Adubação do capítulo 6 do Manual para a cultura do talhão; null sem cultura ou sem tabela. */
  adubacao: {
    plantio: string[];
    cobertura: string[];
    /** Adubação da lavoura em produção (café e banana), pela produtividade esperada; vazia nas outras culturas. */
    producao: string[];
    observacoes: string[];
    fonte: string;
  } | null;
}

export interface Cultura {
  id: number;
  nome: string;
  nomeCientifico?: string;
  cicloDias?: number;
  exigenciaHidrica?: string;
  exigenciaNutricional?: string;
  impactoSolo?: string;
  familiaBotanica?: string;
  rentabilidadeMedia?: number;
  descricao?: string;
}

export interface RecomendacaoCenario {
  tipoCenario: string;
  culturasSugeridas: string[];
  pontuacaoSustentabilidade: number;
  pontuacaoRentabilidade: number;
  pontuacaoRisco: number;
  justificativas: string[];
  alertas: string[];
}

export interface RecomendacaoResultado {
  talhaoId: number;
  talhaoNome: string;
  objetivo: string | null;
  dataGeracao: string;
  cenarios: RecomendacaoCenario[];
}

export interface RegiaoAgricola {
  id: number;
  nome: string;
  estado: string;
  descricao?: string;
  caracteristicas?: string;
  culturasRecomendadas?: string;
  ativo: boolean;
  dataCriacao: string;
  dataAtualizacao: string;
}

export interface TalhaoResumo {
  id: number;
  nome: string;
  area?: number;
  tipoSoloId?: number;
  tipoSoloNome?: string;
  tipoIrrigacaoId?: number;
  tipoIrrigacaoNome?: string;
  culturaAtual?: string;
  /** Todos os plantios em andamento ou planejados (ex.: café e banana juntos). */
  plantiosAtuais?: Array<{ id: number; culturaNome: string }>;
  observacoes?: string;
}

export interface PropriedadeComTalhoes extends Propriedade {
  talhoes: TalhaoResumo[];
}

export interface Municipio {
  id: number;
  nome: string;
  estado: string;
  codigoIbge?: string;
  altitudeMedia?: number;
  regiaoAgricolaId?: number;
  regiaoAgricolaNome?: string;
  ativo: boolean;
}

export interface RecomendacaoAgricolaRequest {
  municipioId?: number;
  regiaoAgricolaId?: number;
  tipoSolo?: string;
  ph?: number;
  aluminio?: number;
  calcio?: number;
  magnesio?: number;
  potassio?: number;
  fosforo?: number;
  materiaOrganica?: number;
  saturacaoBases?: number;
  saturacaoAluminio?: number;
  ctc?: number;
  altitude?: number;
  culturaPretendida?: string;
  analiseSoloId?: number;
}

export interface RecomendacaoAgricolaResponse {
  regiaoAgricolaId: number;
  regiaoAgricolaNome: string;
  culturasRecomendadas: string[];
  culturasComAtencao: string[];
  culturasNaoRecomendadas: string[];
  justificativaTecnica: string;
  observacoesFertilidade: string[];
  necessidadeCalagem: boolean;
  atencaoAluminio: boolean;
  recomendacaoTextual: string;
}

export type SituacaoTalhao = "OK" | "ATENCAO" | "SEM_ANALISE";

export interface DashboardAlerta {
  tipo: "SEM_ANALISE" | "ANALISE_ANTIGA" | "CALAGEM" | "ALUMINIO" | "EROSAO" | "COLHEITA_ATRASADA";
  severidade: "ALTA" | "MEDIA";
  titulo: string;
  mensagem: string;
  talhaoId: number;
  talhaoNome: string;
  propriedadeNome: string;
  plantioId?: number;
}

export interface DashboardProximaColheita {
  plantioId: number;
  culturaNome: string;
  talhaoNome: string;
  propriedadeNome: string;
  dataPrevisaoColheita: string;
  diasParaColheita: number;
}

export interface DashboardTalhao {
  talhaoId: number;
  talhaoNome: string;
  propriedadeId: number;
  propriedadeNome: string;
  area?: number;
  ultimaAnaliseId?: number;
  ultimaAnaliseData?: string;
  ph?: number;
  saturacaoBases?: number;
  situacao: SituacaoTalhao;
  plantioAtualId?: number;
  culturaAtual?: string;
  diasParaColheita?: number;
}

export interface Dashboard {
  totalPropriedades: number;
  totalTalhoes: number;
  areaTotalTalhoes: number;
  totalAnalises: number;
  talhoesSemAnalise: number;
  totalRecomendacoes: number;
  totalPlantiosAtivos: number;
  ultimaAnalise?: {
    analiseId: number;
    talhaoId: number;
    talhaoNome: string;
    propriedadeNome: string;
    dataAnalise: string;
  };
  ultimaRecomendacao?: string;
  alertas: DashboardAlerta[];
  talhoes: DashboardTalhao[];
  proximasColheitas: DashboardProximaColheita[];
}

export type StatusPlantio = "PLANEJADO" | "EM_ANDAMENTO" | "COLHIDO" | "PERDIDO";

export type TipoOcorrenciaPlantio = "ADUBACAO" | "IRRIGACAO" | "PRAGA_DOENCA" | "TRATO_CULTURAL" | "CLIMA" | "OBSERVACAO";

export interface PlantioOcorrencia {
  id: number;
  tipo: TipoOcorrenciaPlantio;
  tipoDescricao: string;
  dataOcorrencia: string;
  descricao: string;
  dataRegistro: string;
}

export interface Plantio {
  id: number;
  talhaoId: number;
  talhaoNome: string;
  propriedadeId: number;
  propriedadeNome: string;
  culturaId: number;
  culturaNome: string;
  dataInicio: string;
  dataPrevisaoColheita?: string;
  dataFim?: string;
  areaPlantada?: number;
  produtividade?: number;
  /** Quanto o produtor espera colher: sacas/ha no café, t/ha na banana. */
  produtividadeEsperada?: number;
  status: StatusPlantio;
  statusDescricao: string;
  observacoes?: string;
  diasDesdePlantio: number;
  diasParaColheita?: number;
  progresso?: number;
  colheitaAtrasada: boolean;
  totalOcorrencias: number;
  ultimaOcorrencia?: PlantioOcorrencia;
  ocorrencias: PlantioOcorrencia[];
}

export interface SugestaoCultura {
  culturaId: number;
  culturaNome: string;
  cicloDias?: number;
  pontuacao: number;
  nivel: "Muito indicada" | "Indicada" | "Possível com cuidados" | "Não indicada agora";
  pontosPositivos: string[];
  cuidados: string[];
}

export interface GrupoSugestao {
  culturaAnterior: string;
  emAndamento: boolean;
  sugestoes: SugestaoCultura[];
}

export interface SugestaoPlantio {
  talhaoId: number;
  talhaoNome: string;
  propriedadeNome: string;
  municipioNome?: string;
  declividade?: number;
  irrigacao?: string;
  dataAnalise?: string;
  situacaoSolo: string;
  ultimaCultura?: string;
  culturaEmAndamento?: string;
  preparoSolo: string[];
  sugestoes: SugestaoCultura[];
  /** Uma lista por cultura em andamento no talhão (ex.: café e banana juntos). */
  porCultura?: GrupoSugestao[];
}
