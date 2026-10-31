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
}

export interface FertilidadeSoloResponse {
  analiseSoloId: number;
  talhaoId: number;
  dataAnalise: string;
  somaBases: number;
  ctcTotal: number;
  ctcEfetiva: number;
  saturacaoBases: number;
  saturacaoAluminio: number;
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
  tipo: "SEM_ANALISE" | "ANALISE_ANTIGA" | "CALAGEM" | "ALUMINIO" | "EROSAO";
  severidade: "ALTA" | "MEDIA";
  titulo: string;
  mensagem: string;
  talhaoId: number;
  talhaoNome: string;
  propriedadeNome: string;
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
}

export interface Dashboard {
  totalPropriedades: number;
  totalTalhoes: number;
  areaTotalTalhoes: number;
  totalAnalises: number;
  talhoesSemAnalise: number;
  totalRecomendacoes: number;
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
}
