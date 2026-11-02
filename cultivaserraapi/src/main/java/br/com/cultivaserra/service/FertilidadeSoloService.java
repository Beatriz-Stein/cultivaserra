package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.FertilidadeSoloResponse;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FertilidadeSoloService {

    private static final BigDecimal CEM = new BigDecimal("100");
    /** K e Na chegam em mg/dm³ (padrão dos laudos do Incaper) e entram na soma de bases em cmolc/dm³. */
    private static final BigDecimal FATOR_CONVERSAO_K = new BigDecimal("391");
    private static final BigDecimal FATOR_CONVERSAO_NA = new BigDecimal("230");
    private static final int ESCALA_CALCULO = 6;
    private static final int ESCALA_RESPOSTA = 2;

    private final AnaliseSoloRepository analiseSoloRepository;
    private final TalhaoService talhaoService;

    public FertilidadeSoloResponse calcular(Long analiseSoloId) {
        AnaliseSolo analise = analiseSoloRepository.findById(analiseSoloId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Análise de solo não encontrada."));

        talhaoService.obterEntidadeDoUsuario(analise.getTalhao().getId());

        BigDecimal somaBases = calcularSomaBases(analise);
        BigDecimal ctcTotal = calcularCtcTotal(analise);
        BigDecimal ctcEfetiva = calcularCtcEfetiva(analise);
        BigDecimal saturacaoBases = calcularPercentual(somaBases, ctcTotal);
        BigDecimal saturacaoAluminio = calcularPercentual(valor(analise.getAluminio()), ctcEfetiva);

        String classificacaoPh = classificarPh(analise.getPh());
        String classificacaoMateriaOrganica = classificarMateriaOrganica(analise.getMateriaOrganica());
        String classificacaoFosforo = classificarFosforo(analise.getFosforo(), analise.getPRem());
        String classificacaoPotassio = classificarPotassio(analise.getPotassio());
        String classificacaoCalcio = classificarCalcio(analise.getCalcio());
        String classificacaoMagnesio = classificarMagnesio(analise.getMagnesio());
        String classificacaoAluminio = classificarAluminio(analise.getAluminio());
        String classificacaoSaturacaoBases = classificarSaturacaoBases(saturacaoBases);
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
                recomendarCalagem(saturacaoBases),
                recomendarGessagem(analise),
                recomendarFosforo(classificacaoFosforo),
                recomendarPotassio(classificacaoPotassio),
                recomendarMateriaOrganica(classificacaoMateriaOrganica),
                diagnosticar(classificacaoIndiceFertilidade)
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

    private BigDecimal calcularPercentual(BigDecimal numerador, BigDecimal denominador) {
        if (denominador.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return numerador.multiply(CEM).divide(denominador, ESCALA_CALCULO, RoundingMode.HALF_UP);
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

    private String classificarPh(BigDecimal ph) {
        BigDecimal valor = valor(ph);
        if (valor.compareTo(new BigDecimal("5.0")) < 0) return "Muito ácido";
        if (valor.compareTo(new BigDecimal("5.5")) < 0) return "Ácido";
        if (valor.compareTo(new BigDecimal("6.5")) <= 0) return "Adequado";
        if (valor.compareTo(new BigDecimal("7.5")) <= 0) return "Alcalino";
        return "Muito alcalino";
    }

    private String classificarMateriaOrganica(BigDecimal materiaOrganica) {
        BigDecimal valor = valor(materiaOrganica);
        if (valor.compareTo(new BigDecimal("1.5")) < 0) return "Baixa";
        if (valor.compareTo(new BigDecimal("3.0")) <= 0) return "Média";
        return "Alta";
    }

    private String classificarFosforo(BigDecimal fosforo, BigDecimal pRem) {
        BigDecimal valor = valor(fosforo);
        boolean pRemAlto = pRem != null && pRem.compareTo(new BigDecimal("20")) >= 0;
        BigDecimal limiteBaixo = pRemAlto ? new BigDecimal("8") : new BigDecimal("5");
        BigDecimal limiteMedio = pRemAlto ? new BigDecimal("15") : new BigDecimal("10");

        if (valor.compareTo(limiteBaixo) < 0) return "Baixo";
        if (valor.compareTo(limiteMedio) <= 0) return "Médio";
        return "Alto";
    }

    private String classificarPotassio(BigDecimal potassio) {
        BigDecimal valor = valor(potassio);
        if (valor.compareTo(new BigDecimal("60")) < 0) return "Baixo";
        if (valor.compareTo(new BigDecimal("150")) <= 0) return "Médio";
        return "Alto";
    }

    private String classificarCalcio(BigDecimal calcio) {
        BigDecimal valor = valor(calcio);
        if (valor.compareTo(new BigDecimal("1.5")) < 0) return "Baixo";
        if (valor.compareTo(new BigDecimal("4.0")) <= 0) return "Médio";
        return "Alto";
    }

    private String classificarMagnesio(BigDecimal magnesio) {
        BigDecimal valor = valor(magnesio);
        if (valor.compareTo(new BigDecimal("0.5")) < 0) return "Baixo";
        if (valor.compareTo(new BigDecimal("1.5")) <= 0) return "Médio";
        return "Alto";
    }

    private String classificarAluminio(BigDecimal aluminio) {
        BigDecimal valor = valor(aluminio);
        if (valor.compareTo(BigDecimal.ZERO) == 0) return "Ausente";
        if (valor.compareTo(new BigDecimal("0.5")) <= 0) return "Baixo";
        if (valor.compareTo(new BigDecimal("1.0")) <= 0) return "Médio";
        return "Alto";
    }

    private String classificarSaturacaoBases(BigDecimal saturacaoBases) {
        if (saturacaoBases.compareTo(new BigDecimal("50")) < 0) return "Baixa";
        if (saturacaoBases.compareTo(new BigDecimal("70")) <= 0) return "Média";
        return "Alta";
    }

    private String classificarSaturacaoAluminio(BigDecimal saturacaoAluminio) {
        if (saturacaoAluminio.compareTo(new BigDecimal("50")) < 0) return "Baixa";
        if (saturacaoAluminio.compareTo(new BigDecimal("70")) <= 0) return "Média";
        return "Alta";
    }

    private String classificarIndiceFertilidade(BigDecimal indiceFertilidade) {
        if (indiceFertilidade.compareTo(new BigDecimal("40")) < 0) return "Baixa fertilidade";
        if (indiceFertilidade.compareTo(new BigDecimal("70")) < 0) return "Fertilidade média";
        return "Boa fertilidade";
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
            case "Muito alcalino" -> new BigDecimal("0.3");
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

    private String recomendarCalagem(BigDecimal saturacaoBases) {
        if (saturacaoBases.compareTo(new BigDecimal("60")) < 0) {
            return "Recomenda-se avaliar a necessidade de calagem para elevar a saturação por bases, considerando a cultura implantada.";
        }
        return "A saturação por bases encontra-se em faixa satisfatória, não indicando necessidade imediata de calagem pelo índice geral.";
    }

    private String recomendarGessagem(AnaliseSolo analise) {
        boolean profundidadeSubsuperficie = "20-40".equalsIgnoreCase(analise.getProfundidade());
        boolean aluminioElevado = valor(analise.getAluminio()).compareTo(new BigDecimal("0.5")) > 0;
        boolean calcioBaixo = valor(analise.getCalcio()).compareTo(new BigDecimal("0.5")) < 0;

        if (profundidadeSubsuperficie && (aluminioElevado || calcioBaixo)) {
            return "Há indicativo de avaliação para gessagem, especialmente pela presença de alumínio elevado e/ou baixo cálcio em subsuperfície.";
        }
        return "Não há indicativo geral de gessagem com base nos dados informados.";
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

    private BigDecimal escalaResposta(BigDecimal valor) {
        return valor.setScale(ESCALA_RESPOSTA, RoundingMode.HALF_UP);
    }

    private static BigDecimal valor(BigDecimal valor) {
        return valor == null ? BigDecimal.ZERO : valor;
    }
}
