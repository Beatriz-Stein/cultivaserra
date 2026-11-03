package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.FertilidadeSoloResponse;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Plantio;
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

        static GrupoCultura de(Perfil perfil) {
            if (perfil.hortalica) return HORTALICA;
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
    record Referencia(String cultura, GrupoCultura grupo, int saturacaoBasesDesejada) {
    }

    public FertilidadeSoloResponse calcular(Long analiseSoloId) {
        AnaliseSolo analise = analiseSoloRepository.findById(analiseSoloId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Análise de solo não encontrada."));

        talhaoService.obterEntidadeDoUsuario(analise.getTalhao().getId());

        Referencia referencia = referencia(analise.getTalhao().getId());
        Textura textura = textura(analise);
        Faixa faixaFosforo = faixaFosforo(referencia.grupo(), textura == null ? Textura.MEDIA : textura);
        Faixa faixaPotassio = faixaPotassio(referencia.grupo());

        BigDecimal somaBases = calcularSomaBases(analise);
        BigDecimal ctcTotal = calcularCtcTotal(analise);
        BigDecimal ctcEfetiva = calcularCtcEfetiva(analise);
        BigDecimal saturacaoBases = calcularPercentual(somaBases, ctcTotal);
        BigDecimal saturacaoAluminio = calcularPercentual(valor(analise.getAluminio()), ctcEfetiva);
        BigDecimal saturacaoDesejada = BigDecimal.valueOf(referencia.saturacaoBasesDesejada());
        BigDecimal necessidadeCalagem = necessidadeCalagem(saturacaoDesejada, saturacaoBases, ctcTotal);

        String classificacaoPh = classificarPh(analise.getPh());
        String classificacaoMateriaOrganica = feminino(Faixa.de("1.5", "3.0").classificar(valor(analise.getMateriaOrganica())));
        String classificacaoFosforo = faixaFosforo.classificar(valor(analise.getFosforo()));
        String classificacaoPotassio = faixaPotassio.classificar(valor(analise.getPotassio()));
        String classificacaoCalcio = Faixa.de("1.5", "4.0").classificar(valor(analise.getCalcio()));
        String classificacaoMagnesio = Faixa.de("0.5", "1.0").classificar(valor(analise.getMagnesio()));
        String classificacaoAluminio = classificarAluminio(analise.getAluminio());
        String classificacaoSaturacaoBases = feminino(Faixa.de("50", "70").classificar(saturacaoBases));
        String classificacaoSaturacaoAluminio = classificarSaturacaoAluminio(saturacaoAluminio);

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
                recomendarCalagem(analise, referencia, necessidadeCalagem),
                recomendarGessagem(analise, necessidadeCalagem),
                recomendarFosforo(classificacaoFosforo),
                recomendarPotassio(classificacaoPotassio),
                recomendarMateriaOrganica(classificacaoMateriaOrganica),
                diagnosticar(classificacaoIndiceFertilidade),
                referencia.cultura(),
                baseInterpretacao(referencia, textura, analise.getPRem() != null),
                saturacaoDesejada,
                emCamadaSuperficial(analise) ? necessidadeCalagem : null,
                faixaFosforo.bom("mg/dm³"),
                faixaPotassio.bom("mg/dm³"),
                FONTE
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

    private Referencia referencia(Long talhaoId) {
        List<Plantio> plantios = plantioRepository.findByTalhaoIdOrderByDataInicioDesc(talhaoId);
        Plantio plantio = plantios.stream()
                .filter(p -> !PlantioService.statusAtual(p).isEncerrado())
                .findFirst()
                .orElse(plantios.isEmpty() ? null : plantios.getFirst());
        if (plantio == null || plantio.getCultura() == null) {
            return new Referencia(null, GrupoCultura.ANUAL, SATURACAO_BASES_PADRAO);
        }
        Perfil perfil = Perfil.de(plantio.getCultura().getNome());
        return new Referencia(plantio.getCultura().getNome(), GrupoCultura.de(perfil), perfil.saturacaoBasesIdeal);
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

    private BigDecimal calcularPercentual(BigDecimal numerador, BigDecimal denominador) {
        if (denominador.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return numerador.multiply(CEM).divide(denominador, ESCALA_CALCULO, RoundingMode.HALF_UP);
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
        BigDecimal soma = BigDecimal.ZERO
                .add(peso("0.10", notaPh(classificacaoPh)))
                .add(peso("0.10", notaIndicadorPositivo(classificacaoMateriaOrganica)))
                .add(peso("0.15", notaIndicadorPositivo(classificacaoFosforo)))
                .add(peso("0.10", notaIndicadorPositivo(classificacaoPotassio)))
                .add(peso("0.10", notaIndicadorPositivo(classificacaoCalcio)))
                .add(peso("0.10", notaIndicadorPositivo(classificacaoMagnesio)))
                .add(peso("0.10", notaAluminio(classificacaoAluminio)))
                .add(peso("0.15", notaIndicadorPositivo(classificacaoSaturacaoBases)))
                .add(peso("0.10", notaSaturacaoAluminio(classificacaoSaturacaoAluminio)));

        return soma.multiply(CEM).setScale(ESCALA_RESPOSTA, RoundingMode.HALF_UP);
    }

    private BigDecimal peso(String peso, BigDecimal nota) {
        return new BigDecimal(peso).multiply(nota);
    }

    /** Tabela 1 (pH em água): acidez elevada abaixo de 5,0, média de 5,0 a 5,9, fraca de 6,0 a 6,9; 7,0 é neutro. */
    private String classificarPh(BigDecimal ph) {
        BigDecimal valor = valor(ph);
        if (valor.compareTo(new BigDecimal("5.0")) < 0) return "Muito ácido";
        if (valor.compareTo(new BigDecimal("6.0")) < 0) return "Ácido";
        if (valor.compareTo(new BigDecimal("7.0")) <= 0) return "Adequado";
        return "Alcalino";
    }

    /** Tabela 3: alumínio trocável baixo abaixo de 0,3 cmolc/dm³, médio de 0,3 a 1,0, alto acima de 1,0. */
    private String classificarAluminio(BigDecimal aluminio) {
        BigDecimal valor = valor(aluminio);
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

    private String recomendarCalagem(AnaliseSolo analise, Referencia referencia, BigDecimal nc) {
        if (!emCamadaSuperficial(analise)) {
            return "Esta amostra é da camada de 20 a 40 cm: a dose de calcário é calculada com a análise de 0 a 20 cm.";
        }
        String paraQuem = referencia.cultura() == null ? "culturas anuais" : referencia.cultura();
        if (nc.signum() == 0) {
            return "A saturação por bases já atinge os " + referencia.saturacaoBasesDesejada() + "% indicados para "
                    + paraQuem + ": não há necessidade de calagem.";
        }
        return "Para " + paraQuem + ", a saturação por bases deve chegar a " + referencia.saturacaoBasesDesejada()
                + "%. Necessidade de calagem: " + numero(nc) + " t/ha de calcário com PRNT 100% (" + numero(nc.multiply(CEM).setScale(0, RoundingMode.HALF_UP))
                + " g por metro quadrado), incorporado na camada de 0 a 20 cm em área total. "
                + "Com outro PRNT, divida pelo PRNT do calcário e multiplique por 100 (PRNT 80%: "
                + numero(nc.multiply(CEM).divide(new BigDecimal("80"), ESCALA_RESPOSTA, RoundingMode.HALF_UP)) + " t/ha). "
                + "Calculado pelo método da saturação por bases: NC = (V desejada − V atual) × CTC total ÷ 100.";
    }

    /** Gesso só com análise de 20 a 40 cm com Al acima de 0,5 ou Ca abaixo de 0,5 cmolc/dm³; dose = 30% da NC dessa camada. */
    private String recomendarGessagem(AnaliseSolo analise, BigDecimal nc) {
        if (emCamadaSuperficial(analise)) {
            return "A necessidade de gesso é avaliada com a análise da camada de 20 a 40 cm.";
        }
        boolean aluminioElevado = valor(analise.getAluminio()).compareTo(new BigDecimal("0.5")) > 0;
        boolean calcioBaixo = valor(analise.getCalcio()).compareTo(new BigDecimal("0.5")) < 0;
        if (!aluminioElevado && !calcioBaixo) {
            return "Não há necessidade de gesso: na camada de 20 a 40 cm o alumínio não passa de 0,5 e o cálcio não está abaixo de 0,5 cmolc/dm³.";
        }
        BigDecimal gesso = nc.multiply(new BigDecimal("0.3")).setScale(ESCALA_RESPOSTA, RoundingMode.HALF_UP);
        String motivo = aluminioElevado && calcioBaixo ? "alumínio alto e cálcio baixo" : aluminioElevado ? "alumínio alto" : "cálcio baixo";
        return "Há indicação de gesso pelo " + motivo + " na camada de 20 a 40 cm: cerca de " + numero(gesso)
                + " t/ha (30% da necessidade de calagem dessa camada), a lanço, pelo menos três meses depois da calagem.";
    }

    private String recomendarFosforo(String classificacao) {
        return switch (classificacao) {
            case "Baixo" -> "O fósforo encontra-se baixo. Recomenda-se adubação fosfatada conforme cultura, produtividade esperada e orientação técnica.";
            case "Médio" -> "O fósforo encontra-se em nível médio. Recomenda-se manutenção ou correção moderada conforme cultura.";
            default -> "O fósforo encontra-se em nível alto. Recomenda-se evitar excesso de adubação fosfatada.";
        };
    }

    private String recomendarPotassio(String classificacao) {
        return switch (classificacao) {
            case "Baixo" -> "O potássio encontra-se baixo. Recomenda-se adubação potássica conforme cultura e produtividade esperada.";
            case "Médio" -> "O potássio encontra-se em nível médio. Recomenda-se adubação de manutenção.";
            default -> "O potássio encontra-se alto. Recomenda-se monitoramento para evitar desequilíbrio nutricional.";
        };
    }

    private String recomendarMateriaOrganica(String classificacao) {
        return switch (classificacao) {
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
        return valor.setScale(ESCALA_RESPOSTA, RoundingMode.HALF_UP);
    }

    private static BigDecimal valor(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
