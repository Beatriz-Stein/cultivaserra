package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.FertilidadeSoloResponse;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import br.com.cultivaserra.service.SugestaoPlantioService.Perfil;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Interpreta a análise de solo com as classes do Incaper para o Espírito Santo:
 * PREZOTTI, L. C. et al. Manual de recomendação de calagem e adubação para o Estado do Espírito Santo:
 * 5ª aproximação. Vitória: SEEA/Incaper/CEDAGRO, 2007; e PREZOTTI, L. C.; GUARÇONI M., A. Guia de
 * interpretação de análise de solo e foliar. Vitória: Incaper, 2013 (tabelas indicadas em cada método).
 *
 * O fósforo e o potássio dependem do tipo de cultura (perene, anual ou hortaliça), que vem do plantio do
 * talhão; o fósforo depende também do P-rem (ou da textura). A dose de calcário segue o método da saturação
 * por bases, com a V desejada de cada cultura.
 */
@Service
@RequiredArgsConstructor
public class FertilidadeSoloService {

    static final String FONTE = "Incaper: Prezotti et al. (2007), Manual de recomendação de calagem e adubação para o "
            + "Estado do Espírito Santo, 5ª aproximação; Prezotti e Guarçoni (2013), Guia de interpretação de análise de solo e foliar.";

    private static final BigDecimal CEM = new BigDecimal("100");
    /** Classe de um item que o laudo não traz (ou que não dá para calcular sem outro item). */
    static final String NAO_INFORMADO = "Não informado";
    /** Manual, p. 46: a dose não deve passar de 3 t/ha (300 g/m²) por aplicação, com intervalo de pelo menos 6 meses. */
    static final BigDecimal DOSE_MAXIMA_CALCARIO = new BigDecimal("3");
    /** K e Na chegam em mg/dm³ (padrão dos laudos do Incaper) e entram na soma de bases em cmolc/dm³. */
    private static final BigDecimal FATOR_CONVERSAO_K = new BigDecimal("391");
    private static final BigDecimal FATOR_CONVERSAO_NA = new BigDecimal("230");
    /** V desejada quando o talhão não tem plantio: culturas anuais e perenes pedem de 60% a 70% (Guia, p. 44). */
    private static final int SATURACAO_BASES_PADRAO = 60;
    private static final int ESCALA_CALCULO = 6;
    private static final int ESCALA_RESPOSTA = 2;

    private final AnaliseSoloRepository analiseSoloRepository;
    private final TalhaoService talhaoService;
    private final PlantioRepository plantioRepository;

    /** Grupos da Tabela 13 (fósforo) e da Tabela 15 (potássio). */
    enum GrupoCultura {
        PERENE("cultura perene"), ANUAL("cultura anual"), HORTALICA("hortaliça");

        final String descricao;

        GrupoCultura(String descricao) {
            this.descricao = descricao;
        }

        /**
         * Grupo conforme o capítulo 6 do Manual: gengibre e inhame estão entre as olerícolas (p. 193–194), logo são
         * hortaliças para P e K; a cana está entre as culturas temporárias (p. 242), logo é anual.
         */
        static GrupoCultura de(Perfil perfil) {
            if (perfil.hortalica || perfil == Perfil.GENGIBRE || perfil == Perfil.INHAME) return HORTALICA;
            if (perfil == Perfil.CANA) return ANUAL;
            return perfil.perene ? PERENE : ANUAL;
        }
    }

    /** Textura estimada pelo P-rem (Tabela 11): abaixo de 20 mg/L argilosa, de 20 a 40 média, acima de 40 arenosa. */
    enum Textura {
        ARGILOSA("argilosa"), MEDIA("média"), ARENOSA("arenosa");

        final String descricao;

        Textura(String descricao) {
            this.descricao = descricao;
        }
    }

    /** Limites de uma classe: abaixo de "baixo" é Baixo, até "alto" é Médio, acima é Alto. */
    record Faixa(BigDecimal baixo, BigDecimal alto) {
        static Faixa de(String baixo, String alto) {
            return new Faixa(new BigDecimal(baixo), new BigDecimal(alto));
        }

        String classificar(BigDecimal valor) {
            if (valor.compareTo(baixo) < 0) return "Baixo";
            if (valor.compareTo(alto) <= 0) return "Médio";
            return "Alto";
        }

        String bom(String unidade) {
            return "acima de " + numero(alto) + " " + unidade;
        }
    }

    /** Cultura que serve de referência: a do plantio em andamento ou, se não houver, a do último plantio. */
    record Referencia(String cultura, GrupoCultura grupo, int saturacaoBasesDesejada, Perfil perfil, boolean irrigado,
                      BigDecimal produtividadeEsperada) {
    }

    public FertilidadeSoloResponse calcular(Long analiseSoloId) {
        AnaliseSolo analise = analiseSoloRepository.findById(analiseSoloId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Análise de solo não encontrada."));

        talhaoService.obterEntidadeDoUsuario(analise.getTalhao().getId());

        Referencia referencia = referencia(analise.getTalhao());
        Textura textura = textura(analise);
        Faixa faixaFosforo = faixaFosforo(referencia.grupo(), textura == null ? Textura.MEDIA : textura);
        Faixa faixaPotassio = faixaPotassio(referencia.grupo());

        // Valor que falta no laudo NÃO vira zero: sem H + Al, por exemplo, a CTC total ficaria igual à soma de
        // bases, a V% daria 100% e o sistema diria que não precisa de calcário. O que não dá para calcular fica
        // nulo e aparece como "Não informado". Se o produtor não editou a leitura, valem os índices do laudo.
        boolean indicesDoLaudo = analise.getSaturacaoBases() != null;
        BigDecimal somaBases = temBases(analise) ? calcularSomaBases(analise) : (indicesDoLaudo ? analise.getSomaBases() : null);
        BigDecimal ctcTotal = somaBases != null && analise.getHAl() != null ? somaBases.add(analise.getHAl()) : null;
        BigDecimal saturacaoBases = percentualOuNulo(somaBases, ctcTotal);
        if (saturacaoBases == null && indicesDoLaudo) {
            saturacaoBases = analise.getSaturacaoBases();
            ctcTotal = analise.getCtcTotal();
        }
        BigDecimal ctcEfetiva = somaBases != null && analise.getAluminio() != null ? somaBases.add(analise.getAluminio()) : null;
        BigDecimal saturacaoAluminio = analise.getAluminio() == null ? null : percentualOuNulo(analise.getAluminio(), ctcEfetiva);
        if (saturacaoAluminio == null && analise.getSaturacaoAluminio() != null) {
            saturacaoAluminio = analise.getSaturacaoAluminio();
            ctcEfetiva = analise.getCtcEfetiva();
        }
        BigDecimal saturacaoDesejada = BigDecimal.valueOf(referencia.saturacaoBasesDesejada());
        BigDecimal necessidadeCalagem = saturacaoBases == null || ctcTotal == null
                ? null
                : necessidadeCalagem(saturacaoDesejada, saturacaoBases, ctcTotal);

        String classificacaoPh = classificarPh(analise.getPh());
        String classificacaoMateriaOrganica = feminino(classificar(Faixa.de("1.5", "3.0"), analise.getMateriaOrganica()));
        String classificacaoFosforo = classificar(faixaFosforo, analise.getFosforo());
        String classificacaoPotassio = classificar(faixaPotassio, analise.getPotassio());
        String classificacaoCalcio = classificar(Faixa.de("1.5", "4.0"), analise.getCalcio());
        String classificacaoMagnesio = classificar(Faixa.de("0.5", "1.0"), analise.getMagnesio());
        String classificacaoAluminio = classificarAluminio(analise.getAluminio());
        String classificacaoSaturacaoBases = feminino(classificar(Faixa.de("50", "70"), saturacaoBases));
        String classificacaoSaturacaoAluminio = saturacaoAluminio == null ? NAO_INFORMADO : classificarSaturacaoAluminio(saturacaoAluminio);
        // Quadro 5 do Manual (p. 16) = Tabelas 4 a 7 e 18 do Guia: só informativas, não entram na nota.
        String classificacaoAcidezPotencial = feminino(classificar(Faixa.de("2.5", "5.0"), analise.getHAl()));
        String classificacaoSomaBases = feminino(classificar(Faixa.de("2.0", "5.0"), somaBases));
        String classificacaoCtcTotal = feminino(classificar(Faixa.de("4.5", "10"), ctcTotal));
        String classificacaoCtcEfetiva = feminino(classificar(Faixa.de("2.5", "6.0"), ctcEfetiva));
        String classificacaoEnxofre = classificar(Faixa.de("5.0", "10"), analise.getEnxofre());

        BigDecimal indiceFertilidade = calcularIndiceFertilidade(
                classificacaoPh,
                classificacaoMateriaOrganica,
                classificacaoFosforo,
                classificacaoPotassio,
                classificacaoCalcio,
                classificacaoMagnesio,
                classificacaoAluminio,
                classificacaoSaturacaoBases,
                classificacaoSaturacaoAluminio
        );
        String classificacaoIndiceFertilidade = classificarIndiceFertilidade(indiceFertilidade);

        return new FertilidadeSoloResponse(
                analise.getId(),
                analise.getTalhao().getId(),
                analise.getDataAnalise(),
                escalaResposta(somaBases),
                escalaResposta(ctcTotal),
                escalaResposta(ctcEfetiva),
                escalaResposta(saturacaoBases),
                escalaResposta(saturacaoAluminio),
                indiceFertilidade,
                classificacaoPh,
                classificacaoMateriaOrganica,
                classificacaoFosforo,
                classificacaoPotassio,
                classificacaoCalcio,
                classificacaoMagnesio,
                classificacaoAluminio,
                classificacaoSaturacaoBases,
                classificacaoSaturacaoAluminio,
                classificacaoIndiceFertilidade,
                recomendarCalagem(analise, referencia, necessidadeCalagem, tipoCalcario(analise)),
                recomendarGessagem(analise, referencia, necessidadeCalagem, saturacaoAluminio),
                recomendarFosforo(classificacaoFosforo),
                recomendarPotassio(classificacaoPotassio),
                recomendarMateriaOrganica(classificacaoMateriaOrganica),
                diagnosticar(classificacaoIndiceFertilidade),
                referencia.cultura(),
                baseInterpretacao(referencia, textura, analise.getPRem() != null) + itensSemValor(
                        classificacaoPh, classificacaoMateriaOrganica, classificacaoFosforo, classificacaoPotassio,
                        classificacaoCalcio, classificacaoMagnesio, classificacaoAluminio, classificacaoSaturacaoBases),
                saturacaoDesejada,
                emCamadaSuperficial(analise) ? necessidadeCalagem : null,
                faixaFosforo.bom("mg/dm³"),
                faixaPotassio.bom("mg/dm³"),
                FONTE,
                classificacaoAcidezPotencial,
                classificacaoSomaBases,
                classificacaoCtcTotal,
                classificacaoCtcEfetiva,
                classificacaoEnxofre,
                tipoCalcario(analise),
                doseMaximaCalcario(referencia),
                adubacao(referencia, textura, classificacaoFosforo, classificacaoPotassio, analise)
        );
    }

    public BigDecimal calcularCtcTotal(AnaliseSolo analise) {
        return calcularSomaBases(analise).add(valor(analise.getHAl()));
    }

    public BigDecimal calcularCtcEfetiva(AnaliseSolo analise) {
        return calcularSomaBases(analise).add(valor(analise.getAluminio()));
    }

    public BigDecimal calcularSomaBases(AnaliseSolo analise) {
        BigDecimal potassioCmolc = valor(analise.getPotassio()).divide(FATOR_CONVERSAO_K, ESCALA_CALCULO, RoundingMode.HALF_UP);
        BigDecimal sodioCmolc = valor(analise.getSodio()).divide(FATOR_CONVERSAO_NA, ESCALA_CALCULO, RoundingMode.HALF_UP);
        return valor(analise.getCalcio())
                .add(valor(analise.getMagnesio()))
                .add(potassioCmolc)
                .add(sodioCmolc);
    }

    private Referencia referencia(Talhao talhao) {
        List<Plantio> plantios = plantioRepository.findByTalhaoIdOrderByDataInicioDesc(talhao.getId());
        Plantio plantio = plantios.stream()
                .filter(p -> !PlantioService.statusAtual(p).isEncerrado())
                .findFirst()
                .orElse(plantios.isEmpty() ? null : plantios.getFirst());
        boolean irrigado = irrigado(talhao);
        if (plantio == null || plantio.getCultura() == null) {
            return new Referencia(null, GrupoCultura.ANUAL, SATURACAO_BASES_PADRAO, null, irrigado, null);
        }
        Perfil perfil = Perfil.de(plantio.getCultura().getNome());
        return new Referencia(plantio.getCultura().getNome(), GrupoCultura.de(perfil), perfil.saturacaoBases(irrigado), perfil, irrigado,
                plantio.getProdutividadeEsperada());
    }

    /** Irrigado = talhão com tipo de irrigação cadastrado que não seja "Sequeiro" (mesma regra das sugestões de plantio). */
    private static boolean irrigado(Talhao talhao) {
        return talhao.getTipoIrrigacao() != null && talhao.getTipoIrrigacao().getNome() != null
                && !talhao.getTipoIrrigacao().getNome().toLowerCase(Locale.ROOT).contains("sequeiro");
    }

    /**
     * Dose máxima por aplicação: 3 t/ha no capítulo 2 do Manual (p. 46); nas culturas permanentes já implantadas ou em
     * área declivosa, o calcário na superfície não deve passar de 2 t/ha/ano (p. 223).
     */
    static BigDecimal doseMaximaCalcario(Referencia referencia) {
        return referencia.grupo() == GrupoCultura.PERENE && referencia.cultura() != null ? new BigDecimal("2") : DOSE_MAXIMA_CALCARIO;
    }

    /** Adubação de plantio e cobertura das tabelas do capítulo 6 do Manual; null sem cultura ou sem tabela. */
    private static FertilidadeSoloResponse.Adubacao adubacao(Referencia referencia, Textura textura, String classeP, String classeK, AnaliseSolo analise) {
        if (referencia.perfil() == null || !emCamadaSuperficial(analise)) return null;
        AdubacaoManual.Recomendacao r = AdubacaoManual.recomendar(referencia.perfil(), referencia.irrigado(), classeP, classeK,
                textura, analise.getFosforo(), analise.getPotassio());
        if (r == null) return null;
        List<String> producao = AdubacaoManual.producao(referencia.perfil(), referencia.cultura(), referencia.irrigado(),
                referencia.produtividadeEsperada(), classeP, classeK, textura, analise.getFosforo(), analise.getPotassio());
        return new FertilidadeSoloResponse.Adubacao(r.plantio(), r.cobertura(), producao, r.observacoes(), r.fonte());
    }

    /** P-rem do laudo; sem ele, a textura escrita no laudo (ou deduzida da argila). */
    static Textura textura(AnaliseSolo analise) {
        BigDecimal pRem = analise.getPRem();
        if (pRem != null) {
            if (pRem.compareTo(new BigDecimal("20")) < 0) return Textura.ARGILOSA;
            return pRem.compareTo(new BigDecimal("40")) <= 0 ? Textura.MEDIA : Textura.ARENOSA;
        }
        String escrita = analise.getTextura() == null ? "" : analise.getTextura().toLowerCase(Locale.ROOT);
        if (escrita.contains("argil")) return Textura.ARGILOSA;
        if (escrita.contains("aren")) return Textura.ARENOSA;
        if (escrita.contains("méd") || escrita.contains("med")) return Textura.MEDIA;
        return null;
    }

    /** Tabela 13: fósforo (Mehlich-1) conforme a cultura e o P-rem. */
    static Faixa faixaFosforo(GrupoCultura grupo, Textura textura) {
        return switch (grupo) {
            case PERENE -> switch (textura) {
                case ARGILOSA -> Faixa.de("5", "10");
                case MEDIA -> Faixa.de("10", "20");
                case ARENOSA -> Faixa.de("20", "30");
            };
            case ANUAL -> switch (textura) {
                case ARGILOSA -> Faixa.de("20", "40");
                case MEDIA -> Faixa.de("40", "60");
                case ARENOSA -> Faixa.de("60", "80");
            };
            case HORTALICA -> switch (textura) {
                case ARGILOSA -> Faixa.de("30", "60");
                case MEDIA -> Faixa.de("60", "100");
                case ARENOSA -> Faixa.de("100", "150");
            };
        };
    }

    /** Tabela 15: potássio (Mehlich-1), perenes e anuais de 60 a 150 mg/dm³, hortaliças de 80 a 200. */
    static Faixa faixaPotassio(GrupoCultura grupo) {
        return grupo == GrupoCultura.HORTALICA ? Faixa.de("80", "200") : Faixa.de("60", "150");
    }

    private String baseInterpretacao(Referencia referencia, Textura textura, boolean temPRem) {
        String cultura = referencia.cultura() == null
                ? "O talhão ainda não tem plantio: usamos a referência de culturas anuais."
                : "Referência para " + referencia.cultura() + " (" + referencia.grupo().descricao + ").";
        String solo;
        if (textura == null) {
            solo = " O laudo não traz P-rem nem textura: consideramos solo de textura média para o fósforo.";
        } else {
            solo = " Solo de textura " + textura.descricao + (temPRem ? ", estimada pelo P-rem." : ", conforme o laudo.");
        }
        return cultura + solo;
    }

    /** Percentual só quando os dois valores existem e o denominador é positivo; senão, nulo (não dá para calcular). */
    private static BigDecimal percentualOuNulo(BigDecimal numerador, BigDecimal denominador) {
        if (numerador == null || denominador == null || denominador.signum() <= 0) {
            return null;
        }
        return numerador.multiply(CEM).divide(denominador, ESCALA_CALCULO, RoundingMode.HALF_UP);
    }

    /** A soma de bases só faz sentido com cálcio e magnésio; potássio e sódio ausentes contam como zero. */
    private static boolean temBases(AnaliseSolo analise) {
        return analise.getCalcio() != null && analise.getMagnesio() != null;
    }

    private static String classificar(Faixa faixa, BigDecimal valor) {
        return valor == null ? NAO_INFORMADO : faixa.classificar(valor);
    }

    private static String itensSemValor(String ph, String mo, String p, String k, String ca, String mg, String al, String v) {
        List<String> faltam = new java.util.ArrayList<>();
        if (NAO_INFORMADO.equals(ph)) faltam.add("pH");
        if (NAO_INFORMADO.equals(mo)) faltam.add("matéria orgânica");
        if (NAO_INFORMADO.equals(p)) faltam.add("fósforo");
        if (NAO_INFORMADO.equals(k)) faltam.add("potássio");
        if (NAO_INFORMADO.equals(ca)) faltam.add("cálcio");
        if (NAO_INFORMADO.equals(mg)) faltam.add("magnésio");
        if (NAO_INFORMADO.equals(al)) faltam.add("alumínio");
        if (NAO_INFORMADO.equals(v)) faltam.add("saturação por bases (falta o H + Al)");
        if (faltam.isEmpty()) return "";
        return " Sem valor no laudo: " + String.join(", ", faltam) + ". Esses itens ficam fora da nota de fertilidade.";
    }

    /** Método da saturação por bases: NC (t/ha, calcário PRNT 100%, camada de 0 a 20 cm) = (V2 - V1) x T / 100. */
    static BigDecimal necessidadeCalagem(BigDecimal saturacaoDesejada, BigDecimal saturacaoAtual, BigDecimal ctcTotal) {
        BigDecimal nc = saturacaoDesejada.subtract(saturacaoAtual).multiply(ctcTotal).divide(CEM, ESCALA_RESPOSTA, RoundingMode.HALF_UP);
        return nc.signum() > 0 ? nc : BigDecimal.ZERO.setScale(ESCALA_RESPOSTA);
    }

    private BigDecimal calcularIndiceFertilidade(
            String classificacaoPh,
            String classificacaoMateriaOrganica,
            String classificacaoFosforo,
            String classificacaoPotassio,
            String classificacaoCalcio,
            String classificacaoMagnesio,
            String classificacaoAluminio,
            String classificacaoSaturacaoBases,
            String classificacaoSaturacaoAluminio
    ) {
        // Média ponderada só dos itens que o laudo traz: um item sem valor não puxa a nota para cima nem para baixo.
        BigDecimal[][] itens = {
                item("0.10", classificacaoPh, notaPh(classificacaoPh)),
                item("0.10", classificacaoMateriaOrganica, notaIndicadorPositivo(classificacaoMateriaOrganica)),
                item("0.15", classificacaoFosforo, notaIndicadorPositivo(classificacaoFosforo)),
                item("0.10", classificacaoPotassio, notaIndicadorPositivo(classificacaoPotassio)),
                item("0.10", classificacaoCalcio, notaIndicadorPositivo(classificacaoCalcio)),
                item("0.10", classificacaoMagnesio, notaIndicadorPositivo(classificacaoMagnesio)),
                item("0.10", classificacaoAluminio, notaAluminio(classificacaoAluminio)),
                item("0.15", classificacaoSaturacaoBases, notaIndicadorPositivo(classificacaoSaturacaoBases)),
                item("0.10", classificacaoSaturacaoAluminio, notaSaturacaoAluminio(classificacaoSaturacaoAluminio))
        };
        BigDecimal soma = BigDecimal.ZERO;
        BigDecimal pesos = BigDecimal.ZERO;
        for (BigDecimal[] item : itens) {
            if (item == null) continue;
            soma = soma.add(item[0].multiply(item[1]));
            pesos = pesos.add(item[0]);
        }
        if (pesos.signum() == 0) {
            return BigDecimal.ZERO.setScale(ESCALA_RESPOSTA);
        }
        return soma.multiply(CEM).divide(pesos, ESCALA_RESPOSTA, RoundingMode.HALF_UP);
    }

    /** {peso, nota}; nulo quando o item não veio no laudo. */
    private static BigDecimal[] item(String peso, String classificacao, BigDecimal nota) {
        return NAO_INFORMADO.equals(classificacao) ? null : new BigDecimal[] {new BigDecimal(peso), nota};
    }

    /**
     * pH em água. Quadro 1 do Manual (p. 15) / Tabela 1 do Guia: acidez elevada abaixo de 5,0 ("Muito ácido"), média de
     * 5,0 a 5,9 ("Ácido"), fraca de 6,0 a 6,9. Dentro da acidez fraca, a faixa adequada para a maioria das culturas é de
     * 6,0 a 6,5 (Figura 1 do Manual, p. 44; Guia, p. 17): acima de 6,5 cai a disponibilidade de Zn, Cu, Fe e Mn.
     */
    static String classificarPh(BigDecimal valor) {
        if (valor == null) return NAO_INFORMADO;
        if (valor.compareTo(new BigDecimal("5.0")) < 0) return "Muito ácido";
        if (valor.compareTo(new BigDecimal("6.0")) < 0) return "Ácido";
        if (valor.compareTo(new BigDecimal("6.5")) <= 0) return "Adequado";
        if (valor.compareTo(new BigDecimal("7.0")) <= 0) return "Acima do ideal";
        return "Alcalino";
    }

    /** Tabela 3: alumínio trocável baixo abaixo de 0,3 cmolc/dm³, médio de 0,3 a 1,0, alto acima de 1,0. */
    private String classificarAluminio(BigDecimal valor) {
        if (valor == null) return NAO_INFORMADO;
        if (valor.compareTo(BigDecimal.ZERO) == 0) return "Ausente";
        return Faixa.de("0.3", "1.0").classificar(valor);
    }

    /**
     * Saturação por alumínio (m), Quadro 5 do Manual (p. 16): baixa abaixo de 20%, média de 20% a 40%, alta acima
     * de 40%. (A Tabela 9 do Guia de 2013 repete por engano os limites da saturação por bases.)
     */
    static String classificarSaturacaoAluminio(BigDecimal saturacaoAluminio) {
        return feminino(Faixa.de("20", "40").classificar(saturacaoAluminio));
    }

    private String classificarIndiceFertilidade(BigDecimal indiceFertilidade) {
        if (indiceFertilidade.compareTo(new BigDecimal("40")) < 0) return "Baixa fertilidade";
        if (indiceFertilidade.compareTo(new BigDecimal("70")) < 0) return "Fertilidade média";
        return "Boa fertilidade";
    }

    private static String feminino(String classe) {
        return switch (classe) {
            case "Baixo" -> "Baixa";
            case "Médio" -> "Média";
            case "Alto" -> "Alta";
            default -> classe;
        };
    }

    private BigDecimal notaIndicadorPositivo(String classificacao) {
        return switch (classificacao) {
            case "Baixa", "Baixo" -> new BigDecimal("0.3");
            case "Média", "Médio" -> new BigDecimal("0.7");
            case "Alta", "Alto" -> BigDecimal.ONE;
            default -> BigDecimal.ZERO;
        };
    }

    private BigDecimal notaPh(String classificacao) {
        return switch (classificacao) {
            case "Muito ácido" -> new BigDecimal("0.2");
            case "Ácido" -> new BigDecimal("0.5");
            case "Adequado" -> BigDecimal.ONE;
            case "Acima do ideal" -> new BigDecimal("0.8");
            case "Alcalino" -> new BigDecimal("0.6");
            default -> BigDecimal.ZERO;
        };
    }

    private BigDecimal notaAluminio(String classificacao) {
        return switch (classificacao) {
            case "Ausente" -> BigDecimal.ONE;
            case "Baixo" -> new BigDecimal("0.8");
            case "Médio" -> new BigDecimal("0.4");
            case "Alto" -> new BigDecimal("0.1");
            default -> BigDecimal.ZERO;
        };
    }

    private BigDecimal notaSaturacaoAluminio(String classificacao) {
        return switch (classificacao) {
            case "Baixa" -> BigDecimal.ONE;
            case "Média" -> new BigDecimal("0.5");
            case "Alta" -> new BigDecimal("0.1");
            default -> BigDecimal.ZERO;
        };
    }

    private static boolean emCamadaSuperficial(AnaliseSolo analise) {
        return !"20-40".equals(profundidade(analise));
    }

    private static String profundidade(AnaliseSolo analise) {
        return analise.getProfundidade() == null ? "" : analise.getProfundidade().replace(" ", "");
    }

    /**
     * Manual, p. 46: a maioria das culturas exige Ca:Mg de 3:1 a 4:1 e Ca e Mg não inferiores a 1,5 e 0,5 cmolc/dm³.
     * Relação alta (muito Ca, pouco Mg) pede calcário dolomítico; relação baixa, calcítico.
     */
    static String tipoCalcario(AnaliseSolo analise) {
        BigDecimal ca = analise.getCalcio();
        BigDecimal mg = analise.getMagnesio();
        if (ca == null || mg == null) return null;
        if (mg.compareTo(new BigDecimal("0.5")) < 0) return "dolomítico";
        BigDecimal relacao = ca.divide(mg, 2, RoundingMode.HALF_UP);
        if (relacao.compareTo(new BigDecimal("4")) > 0) return "dolomítico";
        if (relacao.compareTo(new BigDecimal("3")) < 0) return "calcítico";
        return "dolomítico ou calcítico";
    }

    private String recomendarCalagem(AnaliseSolo analise, Referencia referencia, BigDecimal nc, String tipoCalcario) {
        if (!emCamadaSuperficial(analise)) {
            return "Esta amostra é da camada de 20 a 40 cm: a dose de calcário é calculada com a análise de 0 a 20 cm.";
        }
        String paraQuem = referencia.cultura() == null ? "culturas anuais" : referencia.cultura();
        if (nc == null) {
            return "Não dá para calcular a dose de calcário: falta a acidez potencial (H + Al) ou o cálcio e o magnésio, "
                    + "necessários para a CTC total e a saturação por bases. Confira esses valores no laudo e complete a análise.";
        }
        if (nc.signum() == 0) {
            return "A saturação por bases já atinge os " + referencia.saturacaoBasesDesejada() + "% indicados para "
                    + paraQuem + ": não há necessidade de calagem.";
        }
        StringBuilder texto = new StringBuilder("Para " + paraQuem + ", a saturação por bases deve chegar a " + referencia.saturacaoBasesDesejada()
                + "%. Necessidade de calagem: " + numero(nc) + " t/ha de calcário com PRNT 100% (" + numero(nc.multiply(CEM).setScale(0, RoundingMode.HALF_UP))
                + " g por metro quadrado), incorporado na camada de 0 a 20 cm em área total. "
                + "Fórmula do Manual (p. 45): NC = T × (V2 − V1) × p ÷ PRNT, com p = 0,5 para aplicação na superfície sem "
                + "incorporar (terreno declivoso ou cultura perene), 1 para incorporar a 20 cm e 2 para incorporar a 30 cm.");
        if (nc.compareTo(DOSE_MAXIMA_CALCARIO) > 0) {
            texto.append(" A dose passa de 3 t/ha: aplique no máximo 3 t/ha (300 g/m²) de cada vez, com intervalo de pelo menos 6 meses (Manual, p. 46).");
        }
        if (tipoCalcario != null) {
            texto.append(" Pela relação Ca:Mg do solo, use calcário ").append(tipoCalcario).append(" (Manual, p. 46).");
        }
        return texto.toString();
    }

    /**
     * Gesso, pela análise de 20 a 40 cm. Critério do Manual (p. 47, repetido no café, p. 113, e nas fruteiras, p. 121):
     * Ca igual ou inferior a 0,5 cmolc/dm³ e/ou saturação por alumínio (m) acima de 40%. Dose: QG = 0,3 × QC da camada de
     * 20 a 40 cm (p. 47); no café, um terço (p. 113). O Guia de 2013 (p. 49) usa outro critério, Al acima de 0,5
     * cmolc/dm³ e/ou Ca abaixo de 0,5: quando só ele indica, o texto avisa, sem calcular dose.
     */
    private String recomendarGessagem(AnaliseSolo analise, Referencia referencia, BigDecimal nc, BigDecimal saturacaoAluminio) {
        String texto = avaliarGesso(analise, referencia, nc, saturacaoAluminio);
        // Manual, p. 47: o gesso é mais apropriado para perenes (café, fruteiras, florestas) e deve ser evitado em
        // hortaliças e culturas anuais, de raiz superficial.
        if (referencia.cultura() != null && referencia.grupo() != GrupoCultura.PERENE && texto.startsWith("Há indicação")) {
            texto += " Atenção: para " + referencia.grupo().descricao + " o Manual recomenda evitar o gesso, porque a raiz é superficial.";
        }
        return texto;
    }

    private String avaliarGesso(AnaliseSolo analise, Referencia referencia, BigDecimal nc, BigDecimal m) {
        if (emCamadaSuperficial(analise)) {
            return "A necessidade de gesso é avaliada com a análise da camada de 20 a 40 cm.";
        }
        // Sem o valor no laudo, o critério não é avaliado (antes, cálcio em branco virava 0 e indicava gesso).
        if (m == null && analise.getCalcio() == null) {
            return "Não dá para avaliar o gesso: o laudo da camada de 20 a 40 cm não traz o cálcio nem a saturação por alumínio.";
        }
        boolean calcioBaixo = analise.getCalcio() != null && analise.getCalcio().compareTo(new BigDecimal("0.5")) <= 0;
        boolean aluminioSaturado = m != null && m.compareTo(new BigDecimal("40")) > 0;
        if (!calcioBaixo && !aluminioSaturado) {
            boolean guia = analise.getAluminio() != null && analise.getAluminio().compareTo(new BigDecimal("0.5")) > 0;
            return "Não há necessidade de gesso pelo Manual: na camada de 20 a 40 cm o cálcio está acima de 0,5 cmolc/dm³ e a "
                    + "saturação por alumínio não passa de 40%."
                    + (guia ? " Observação: o alumínio passa de 0,5 cmolc/dm³, o que no critério do Guia de 2013 indicaria gesso; confirme com um técnico." : "");
        }
        String motivo = calcioBaixo && aluminioSaturado ? "cálcio baixo e saturação por alumínio alta"
                : calcioBaixo ? "cálcio baixo" : "saturação por alumínio acima de 40%";
        if (nc == null) {
            return "Há indicação de gesso (" + motivo + " na camada de 20 a 40 cm), mas a dose depende da necessidade de "
                    + "calagem dessa camada, que exige o H + Al. Complete o H + Al da análise para ver a quantidade.";
        }
        boolean cafe = referencia.perfil() == Perfil.CAFE;
        BigDecimal fracao = cafe ? BigDecimal.ONE.divide(new BigDecimal("3"), 6, RoundingMode.HALF_UP) : new BigDecimal("0.3");
        BigDecimal gesso = nc.multiply(fracao).setScale(ESCALA_RESPOSTA, RoundingMode.HALF_UP);
        return "Há indicação de gesso (" + motivo + " na camada de 20 a 40 cm): cerca de " + numero(gesso) + " t/ha ("
                + (cafe ? "um terço" : "30%") + " da necessidade de calagem dessa camada), a lanço, de preferência três meses depois da calagem.";
    }

    private String recomendarFosforo(String classificacao) {
        return switch (classificacao) {
            case NAO_INFORMADO -> "O laudo não traz o fósforo: não dá para indicar a adubação fosfatada.";
            case "Baixo" -> "O fósforo encontra-se baixo. Recomenda-se adubação fosfatada conforme cultura, produtividade esperada e orientação técnica.";
            case "Médio" -> "O fósforo encontra-se em nível médio. Recomenda-se manutenção ou correção moderada conforme cultura.";
            default -> "O fósforo encontra-se em nível alto. Recomenda-se evitar excesso de adubação fosfatada.";
        };
    }

    private String recomendarPotassio(String classificacao) {
        return switch (classificacao) {
            case NAO_INFORMADO -> "O laudo não traz o potássio: não dá para indicar a adubação potássica.";
            case "Baixo" -> "O potássio encontra-se baixo. Recomenda-se adubação potássica conforme cultura e produtividade esperada.";
            case "Médio" -> "O potássio encontra-se em nível médio. Recomenda-se adubação de manutenção.";
            default -> "O potássio encontra-se alto. Recomenda-se monitoramento para evitar desequilíbrio nutricional.";
        };
    }

    private String recomendarMateriaOrganica(String classificacao) {
        return switch (classificacao) {
            case NAO_INFORMADO -> "O laudo não traz a matéria orgânica.";
            case "Baixa" -> "A matéria orgânica encontra-se baixa. Recomenda-se uso de adubação verde, compostagem, cobertura morta e manejo conservacionista.";
            case "Média" -> "A matéria orgânica encontra-se em nível médio. Recomenda-se manter práticas de conservação do solo.";
            default -> "A matéria orgânica encontra-se em bom nível, indicando condição favorável à estrutura e atividade biológica do solo.";
        };
    }

    private String diagnosticar(String classificacaoIndiceFertilidade) {
        return switch (classificacaoIndiceFertilidade) {
            case "Baixa fertilidade" -> "O solo apresenta baixa fertilidade geral, exigindo planejamento de correção e adubação antes da implantação ou continuidade da cultura.";
            case "Fertilidade média" -> "O solo apresenta fertilidade intermediária, com necessidade de ajustes pontuais conforme os nutrientes limitantes.";
            default -> "O solo apresenta boa fertilidade geral, devendo-se priorizar manutenção, monitoramento e manejo sustentável.";
        };
    }

    private static String numero(BigDecimal valor) {
        DecimalFormat formato = new DecimalFormat("#,##0.##", DecimalFormatSymbols.getInstance(Locale.forLanguageTag("pt-BR")));
        return formato.format(valor);
    }

    private BigDecimal escalaResposta(BigDecimal valor) {
        return valor == null ? null : valor.setScale(ESCALA_RESPOSTA, RoundingMode.HALF_UP);
    }

    private static BigDecimal valor(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
