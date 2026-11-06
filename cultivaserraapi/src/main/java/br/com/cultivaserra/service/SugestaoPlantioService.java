package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.SugestaoPlantioResponseDTO;
import br.com.cultivaserra.dto.SugestaoPlantioResponseDTO.Sugestao;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.Plantio;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.enums.RiscoDeErosaoEnum;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import br.com.cultivaserra.repository.CulturaRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Sugere o que plantar em um talhão por regras agronômicas explicáveis:
 * cada ajuste de pontuação gera uma frase em linguagem simples para o produtor.
 */
@Service
@RequiredArgsConstructor
public class SugestaoPlantioService {

    private static final int PONTUACAO_BASE = 60;
    private static final BigDecimal DECLIVIDADE_ALTA = new BigDecimal("20");

    private final TalhaoService talhaoService;
    private final CulturaRepository culturaRepository;
    private final AnaliseSoloRepository analiseSoloRepository;
    private final PlantioRepository plantioRepository;
    private final FertilidadeSoloService fertilidadeSoloService;

    /**
     * Exigências de cada tipo de cultura usadas nas regras. A V desejada (sem irrigação / com irrigação) vem do capítulo
     * 6 do Manual do Incaper (Prezotti et al., 2007): café p. 113; banana p. 133 e 135; alface p. 172; brássicas p. 184;
     * gengibre p. 193; inhame p. 194; tomate p. 211; pimenta-do-reino p. 226; cana p. 242; feijão p. 245; mandioca
     * p. 249; milho p. 250. Adubação verde não está no Manual (valor do CultivaSerra); "outra" usa o mínimo de 60% que
     * o Guia (p. 44) indica para culturas anuais e perenes.
     */
    enum Perfil {
        CAFE(60, 60, false, false, true),
        MILHO(60, 70, false, false, false),
        FEIJAO(60, 70, true, false, false),
        TOMATE(70, 70, true, true, false),
        ALFACE(70, 70, true, true, false),
        BRASSICAS(70, 70, true, true, false),
        COBERTURA(40, 40, false, false, false),
        BANANA(70, 80, false, false, true),
        GENGIBRE(60, 60, true, false, false),
        INHAME(50, 50, false, false, false),
        AIPIM(50, 50, false, false, false),
        PIMENTA_DO_REINO(70, 70, false, false, true),
        CANA(60, 60, false, false, true),
        OUTRA(60, 60, false, false, false);

        /** V desejada sem irrigação. */
        final int saturacaoBasesIdeal;
        /** V desejada com irrigação (igual à de sequeiro quando o Manual não distingue). */
        final int saturacaoBasesIrrigado;
        final boolean sensivelAluminio;
        final boolean hortalica;
        final boolean perene;

        Perfil(int saturacaoBasesIdeal, int saturacaoBasesIrrigado, boolean sensivelAluminio, boolean hortalica, boolean perene) {
            this.saturacaoBasesIdeal = saturacaoBasesIdeal;
            this.saturacaoBasesIrrigado = saturacaoBasesIrrigado;
            this.sensivelAluminio = sensivelAluminio;
            this.hortalica = hortalica;
            this.perene = perene;
        }

        int saturacaoBases(boolean irrigado) {
            return irrigado ? saturacaoBasesIrrigado : saturacaoBasesIdeal;
        }

        static Perfil de(String nomeCultura) {
            String nome = normalizar(nomeCultura);
            if (nome.contains("cafe")) return CAFE;
            if (nome.contains("milho")) return MILHO;
            if (nome.contains("feijao")) return FEIJAO;
            if (nome.contains("tomate")) return TOMATE;
            if (nome.contains("alface")) return ALFACE;
            if (nome.contains("brassica") || nome.contains("repolho") || nome.contains("couve")) return BRASSICAS;
            if (nome.contains("cobertura") || nome.contains("adubacao verde")) return COBERTURA;
            if (nome.contains("banana")) return BANANA;
            if (nome.contains("gengibre")) return GENGIBRE;
            if (nome.contains("inhame") || nome.contains("taro")) return INHAME;
            if (nome.contains("aipim") || nome.contains("mandioca")) return AIPIM;
            if (nome.contains("pimenta-do-reino") || nome.contains("pimenta do reino")) return PIMENTA_DO_REINO;
            if (nome.contains("cana")) return CANA;
            return OUTRA;
        }

        boolean anual() {
            return !perene && this != COBERTURA;
        }
    }

    private record Contexto(
            Talhao talhao,
            AnaliseSolo analise,
            BigDecimal saturacaoBases,
            BigDecimal altitude,
            boolean terrenoInclinado,
            boolean irrigado,
            Plantio ultimoPlantio
    ) {
    }

    @Transactional(readOnly = true)
    public SugestaoPlantioResponseDTO sugerir(Long talhaoId) {
        Talhao talhao = talhaoService.obterEntidadeDoUsuario(talhaoId);
        List<AnaliseSolo> analises = analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(talhaoId);
        AnaliseSolo analise = analises.isEmpty() ? null : analises.getFirst();
        List<Plantio> plantios = plantioRepository.findByTalhaoIdOrderByDataInicioDesc(talhaoId);
        Plantio emAndamento = plantios.stream().filter(p -> !PlantioService.statusAtual(p).isEncerrado()).findFirst().orElse(null);

        Contexto contexto = new Contexto(
                talhao,
                analise,
                analise == null ? null : saturacaoBases(analise),
                altitude(talhao),
                (talhao.getDeclividade() != null && talhao.getDeclividade().compareTo(DECLIVIDADE_ALTA) > 0)
                        || talhao.getRiscoErosao() == RiscoDeErosaoEnum.ALTO,
                talhao.getTipoIrrigacao() != null && !normalizar(talhao.getTipoIrrigacao().getNome()).contains("sequeiro"),
                plantios.isEmpty() ? null : plantios.getFirst()
        );

        List<Sugestao> sugestoes = new ArrayList<>(culturaRepository.findAll().stream()
                .map(cultura -> avaliar(cultura, contexto))
                .toList());
        sugestoes.sort(Comparator.comparingInt(Sugestao::pontuacao).reversed());

        return new SugestaoPlantioResponseDTO(
                talhao.getId(),
                talhao.getNome(),
                talhao.getPropriedade().getNome(),
                talhao.getPropriedade().getMunicipio() == null ? null : talhao.getPropriedade().getMunicipio().getNome(),
                contexto.altitude(),
                talhao.getDeclividade(),
                talhao.getTipoIrrigacao() == null ? null : talhao.getTipoIrrigacao().getNome(),
                analise == null ? null : analise.getDataAnalise(),
                situacaoSolo(contexto),
                contexto.ultimoPlantio() == null ? null : contexto.ultimoPlantio().getCultura().getNome(),
                emAndamento == null ? null : emAndamento.getCultura().getNome(),
                preparoSolo(contexto),
                sugestoes
        );
    }

    Sugestao avaliar(Cultura cultura, Contexto contexto) {
        Perfil perfil = Perfil.de(cultura.getNome());
        List<String> positivos = new ArrayList<>();
        List<String> cuidados = new ArrayList<>();
        int pontos = PONTUACAO_BASE;

        // Altitude e clima
        BigDecimal altitude = contexto.altitude();
        if (altitude != null) {
            int metros = altitude.intValue();
            if (perfil == Perfil.CAFE) {
                if (metros >= 700) {
                    pontos += 20;
                    positivos.add("A altitude (" + metros + " m) é ótima para café arábica.");
                } else if (metros >= 500) {
                    pontos += 5;
                    positivos.add("A altitude (" + metros + " m) é aceitável para café arábica.");
                } else {
                    pontos -= 30;
                    cuidados.add("Em " + metros + " m de altitude o café arábica sofre com o calor. O conilon se adapta melhor.");
                }
            } else if ((perfil == Perfil.ALFACE || perfil == Perfil.BRASSICAS) && metros >= 600) {
                pontos += 10;
                positivos.add("O clima ameno da altitude favorece esta hortaliça.");
            } else if (perfil == Perfil.BANANA) {
                if (metros >= 1000) {
                    pontos -= 20;
                    cuidados.add("Acima de 1000 m o frio atrasa o cacho e a geada pode queimar as folhas da bananeira.");
                } else if (metros <= 700) {
                    pontos += 10;
                    positivos.add("O clima mais quente desta altitude (" + metros + " m) favorece a banana.");
                }
            } else if (perfil == Perfil.PIMENTA_DO_REINO) {
                if (metros >= 700) {
                    pontos -= 25;
                    cuidados.add("A pimenta-do-reino precisa de calor: em " + metros + " m ela cresce pouco e produz menos.");
                } else if (metros <= 400) {
                    pontos += 10;
                    positivos.add("A altitude baixa (" + metros + " m) tem o calor de que a pimenta-do-reino precisa.");
                }
            } else if ((perfil == Perfil.GENGIBRE || perfil == Perfil.INHAME) && metros >= 200 && metros <= 900) {
                pontos += 10;
                positivos.add("Cultura tradicional da região serrana nesta faixa de altitude.");
            } else if ((perfil == Perfil.CANA || perfil == Perfil.AIPIM) && metros >= 1000) {
                pontos -= 10;
                cuidados.add("Em " + metros + " m o frio deixa o desenvolvimento mais lento.");
            }
        }

        // Terreno inclinado e erosão
        if (contexto.terrenoInclinado()) {
            if (perfil == Perfil.COBERTURA) {
                pontos += 15;
                positivos.add("Protege o solo da encosta contra a erosão.");
            } else if (perfil.perene) {
                pontos += 5;
                positivos.add("Por ser perene, mantém o solo coberto na encosta.");
            } else if (perfil.anual()) {
                pontos -= 15;
                cuidados.add("O terreno é inclinado: plante em nível e mantenha palhada para evitar erosão.");
            }
        }

        // Fertilidade do solo
        if (contexto.analise() == null) {
            cuidados.add("Sem análise de solo, esta sugestão é menos precisa.");
        } else {
            AnaliseSolo analise = contexto.analise();
            BigDecimal v = contexto.saturacaoBases();
            if (v != null && perfil != Perfil.COBERTURA) {
                int diferenca = perfil.saturacaoBases(contexto.irrigado()) - v.intValue();
                if (diferenca > 0) {
                    pontos -= Math.min(25, diferenca / 2 + 5);
                    cuidados.add("O solo está ácido para esta cultura: aplique calcário antes de plantar.");
                } else {
                    pontos += 10;
                    positivos.add("A acidez do solo já está boa para esta cultura.");
                }
            }
            if (perfil.sensivelAluminio && maiorQue(analise.getAluminio(), "0.5")) {
                pontos -= 10;
                cuidados.add("Esta cultura é sensível ao alumínio, que está alto no solo.");
            }
            boolean materiaOrganicaBaixa = menorQue(analise.getMateriaOrganica(), "1.5");
            if (materiaOrganicaBaixa && (perfil == Perfil.GENGIBRE || perfil == Perfil.INHAME)) {
                pontos -= 10;
                cuidados.add("Precisa de solo rico em matéria orgânica: use esterco ou composto antes de plantar.");
            }
            if (perfil == Perfil.AIPIM && contexto.saturacaoBases() != null && contexto.saturacaoBases().intValue() < 50) {
                pontos += 5;
                positivos.add("O aipim tolera bem solo ácido.");
            }
            if (materiaOrganicaBaixa && perfil.hortalica) {
                pontos -= 10;
                cuidados.add("Hortaliças precisam de solo rico em matéria orgânica: use esterco ou composto.");
            }
            if (materiaOrganicaBaixa && perfil == Perfil.COBERTURA) {
                pontos += 20;
                positivos.add("Vai recuperar a matéria orgânica, que está baixa no solo.");
            }
        }

        // Água
        if (perfil.hortalica) {
            if (contexto.irrigado()) {
                pontos += 5;
                positivos.add("O talhão tem irrigação, essencial para hortaliças.");
            } else {
                pontos -= 10;
                cuidados.add("Precisa de irrigação frequente; sem ela, dependa das chuvas.");
            }
        }

        // Rotação de culturas
        Plantio ultimo = contexto.ultimoPlantio();
        if (ultimo != null && perfil != Perfil.CAFE) {
            Cultura anterior = ultimo.getCultura();
            String familiaAnterior = normalizar(anterior.getFamiliaBotanica());
            String familiaAtual = normalizar(cultura.getFamiliaBotanica());
            if (anterior.getId().equals(cultura.getId())) {
                pontos -= 25;
                cuidados.add("Repetir " + cultura.getNome() + " no mesmo talhão favorece pragas e doenças.");
            } else if (!familiaAtual.isBlank() && familiaAtual.equals(familiaAnterior) && !familiaAtual.equals("diversas")) {
                pontos -= 15;
                cuidados.add("É da mesma família de " + anterior.getNome() + ", plantada antes: pragas podem se repetir.");
            } else if ((perfil == Perfil.FEIJAO || perfil == Perfil.COBERTURA) && Perfil.de(anterior.getNome()) != Perfil.FEIJAO) {
                pontos += 15;
                positivos.add("Boa rotação depois de " + anterior.getNome() + ": devolve nitrogênio e descansa o solo.");
            } else if (perfil == Perfil.MILHO && Perfil.de(anterior.getNome()) == Perfil.FEIJAO) {
                pontos += 10;
                positivos.add("O milho aproveita o nitrogênio deixado pelo feijão.");
            } else {
                pontos += 5;
                positivos.add("Faz rotação com " + anterior.getNome() + ", plantada antes.");
            }
        }

        int pontuacao = Math.max(0, Math.min(100, pontos));
        return new Sugestao(cultura.getId(), cultura.getNome(), cultura.getCicloDias(), pontuacao, nivel(pontuacao), positivos, cuidados);
    }

    private List<String> preparoSolo(Contexto contexto) {
        List<String> passos = new ArrayList<>();
        AnaliseSolo analise = contexto.analise();
        if (analise == null) {
            passos.add("Faça uma análise de solo: com ela as sugestões ficam muito mais precisas.");
            return passos;
        }
        if (menorQue(contexto.saturacaoBases(), "50") || menorQue(analise.getPh(), "5.5")) {
            passos.add("Aplique calcário de 60 a 90 dias antes do plantio para corrigir a acidez.");
        }
        if (maiorQue(analise.getAluminio(), "0.5")) {
            passos.add("O alumínio está alto: o calcário (e, se indicado, o gesso) ajuda a neutralizá-lo.");
        }
        if (menorQue(analise.getFosforo(), "8")) {
            passos.add("Fósforo baixo: inclua adubo com fósforo no plantio.");
        }
        if (menorQue(analise.getPotassio(), "60")) {
            passos.add("Potássio baixo: inclua adubo com potássio.");
        }
        if (menorQue(analise.getMateriaOrganica(), "1.5")) {
            passos.add("Pouca matéria orgânica: use esterco, composto ou deixe a palhada no solo.");
        }
        return passos;
    }

    private String situacaoSolo(Contexto contexto) {
        if (contexto.analise() == null) return "Sem análise de solo";
        boolean acido = menorQue(contexto.saturacaoBases(), "50") || menorQue(contexto.analise().getPh(), "5.5");
        return acido ? "Solo ácido: precisa de correção" : "Solo em boas condições";
    }

    private String nivel(int pontuacao) {
        if (pontuacao >= 75) return "Muito indicada";
        if (pontuacao >= 60) return "Indicada";
        if (pontuacao >= 40) return "Possível com cuidados";
        return "Não indicada agora";
    }

    private BigDecimal saturacaoBases(AnaliseSolo analise) {
        if (analise.getSaturacaoBases() != null) return analise.getSaturacaoBases();
        if (analise.getCalcio() == null || analise.getHAl() == null) return null;
        BigDecimal ctc = fertilidadeSoloService.calcularCtcTotal(analise);
        if (ctc.signum() == 0) return null;
        return fertilidadeSoloService.calcularSomaBases(analise).multiply(BigDecimal.valueOf(100)).divide(ctc, 1, RoundingMode.HALF_UP);
    }

    private BigDecimal altitude(Talhao talhao) {
        if (talhao.getAltitude() != null) return talhao.getAltitude();
        if (talhao.getPropriedade().getAltitude() != null) return talhao.getPropriedade().getAltitude();
        return talhao.getPropriedade().getMunicipio() == null ? null : talhao.getPropriedade().getMunicipio().getAltitudeMedia();
    }

    private static boolean menorQue(BigDecimal valor, String limite) {
        return valor != null && valor.compareTo(new BigDecimal(limite)) < 0;
    }

    private static boolean maiorQue(BigDecimal valor, String limite) {
        return valor != null && valor.compareTo(new BigDecimal(limite)) > 0;
    }

    static String normalizar(String texto) {
        if (texto == null) return "";
        return Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
