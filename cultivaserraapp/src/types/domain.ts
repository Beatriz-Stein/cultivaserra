export interface Propriedade {
  id: number;
  usuarioId: number;
  municipioId: number;
  municipioNome: string;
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
  nitrogenio?: number;
  fosforo?: number;
  potassio?: number;
  calcio?: number;
  magnesio?: number;
  enxofre?: number;
  aluminio?: number;
  saturacaoBases?: number;
  textura?: string;
  observacoes?: string;
  arquivoLaudo?: string;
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
