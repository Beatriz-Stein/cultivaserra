package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.AnaliseSoloUnidadesDTO;
import br.com.cultivaserra.entity.AnaliseSolo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Converte os valores lidos do laudo para as unidades usadas pelo sistema.
 * A IA só copia o número e a unidade escrita no laudo; a conta fica aqui, sempre igual e testada
 * (nos testes, a IA aplicava o fator errado em parte das leituras quando ela mesma convertia).
 *
 * Unidades do sistema: K e Na em mg/dm³; Ca, Mg, Al, H+Al, SB e CTC em cmolc/dm³; matéria orgânica em dag/kg.
 */
final class ConversorUnidadesLaudo {

    private static final BigDecimal FATOR_K_CMOLC = new BigDecimal("391");
    private static final BigDecimal FATOR_NA_CMOLC = new BigDecimal("230");
    private static final BigDecimal FATOR_CARBONO_PARA_MO = new BigDecimal("1.724");

    private ConversorUnidadesLaudo() {
    }

    static void converter(AnaliseSolo analise, AnaliseSoloUnidadesDTO unidades, List<String> avisos) {
        if (unidades == null) return;

        paraMgDm3(avisos, "Potássio", unidades.potassio(), FATOR_K_CMOLC, analise::getPotassio, analise::setPotassio);
        paraMgDm3(avisos, "Sódio", unidades.sodio(), FATOR_NA_CMOLC, analise::getSodio, analise::setSodio);
        paraCmolc(avisos, "Cálcio", unidades.calcio(), analise::getCalcio, analise::setCalcio);
        paraCmolc(avisos, "Magnésio", unidades.magnesio(), analise::getMagnesio, analise::setMagnesio);
        paraCmolc(avisos, "Alumínio", unidades.aluminio(), analise::getAluminio, analise::setAluminio);
        paraCmolc(avisos, "Acidez potencial (H + Al)", unidades.hidrogenioAluminio(), analise::getHAl, analise::setHAl);
        paraCmolc(avisos, "Soma de bases", unidades.somaBases(), analise::getSomaBases, analise::setSomaBases);
        paraCmolc(avisos, "CTC efetiva", unidades.ctcEfetiva(), analise::getCtcEfetiva, analise::setCtcEfetiva);
        paraCmolc(avisos, "CTC a pH 7", unidades.ctcPotencial(), analise::getCtcTotal, analise::setCtcTotal);
        materiaOrganica(avisos, unidades.materiaOrganica(), analise);
    }

    /** K e Na: mg/dm³ fica igual; cmolc (ou meq/100 cm³) multiplica pelo fator; mmolc multiplica por fator/10. */
    private static void paraMgDm3(List<String> avisos, String nome, String unidade, BigDecimal fatorCmolc,
                                  Supplier<BigDecimal> leitura, Consumer<BigDecimal> escrita) {
        BigDecimal valor = leitura.get();
        String u = normalizar(unidade);
        if (valor == null || u.isEmpty() || u.startsWith("mg") || u.contains("ppm")) return;
        if (u.startsWith("mmol")) {
            escrita.accept(valor.multiply(fatorCmolc).divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP));
        } else if (u.startsWith("cmol") || u.startsWith("meq")) {
            escrita.accept(valor.multiply(fatorCmolc).setScale(2, RoundingMode.HALF_UP));
        } else {
            desconhecida(avisos, nome, unidade, escrita);
        }
    }

    /** Ca, Mg, Al, H+Al, SB e CTC: cmolc (ou meq/100 cm³) fica igual; mmolc divide por 10. */
    private static void paraCmolc(List<String> avisos, String nome, String unidade,
                                  Supplier<BigDecimal> leitura, Consumer<BigDecimal> escrita) {
        BigDecimal valor = leitura.get();
        String u = normalizar(unidade);
        if (valor == null || u.isEmpty() || u.startsWith("cmol") || u.startsWith("meq")) return;
        if (u.startsWith("mmol")) {
            escrita.accept(valor.divide(BigDecimal.TEN, 3, RoundingMode.HALF_UP));
        } else {
            desconhecida(avisos, nome, unidade, escrita);
        }
    }

    /** Matéria orgânica: dag/kg ou % fica igual; g/kg divide por 10; carbono orgânico multiplica por 1,724. */
    private static void materiaOrganica(List<String> avisos, String unidade, AnaliseSolo analise) {
        BigDecimal valor = analise.getMateriaOrganica();
        String u = normalizar(unidade);
        if (valor == null || u.isEmpty()) return;
        boolean carbono = u.contains("c.o") || u.contains("carbono") || u.startsWith("co ");
        String semCarbono = u.replace("c.o.", "").replace("c.o", "").replace("carbono organico", "").replace("carbono", "").trim();
        BigDecimal emDagKg;
        if (semCarbono.isEmpty() || semCarbono.startsWith("dag") || semCarbono.startsWith("%")) {
            emDagKg = valor;
        } else if (semCarbono.startsWith("g/kg") || semCarbono.startsWith("g kg")) {
            emDagKg = valor.divide(BigDecimal.TEN, 3, RoundingMode.HALF_UP);
        } else {
            desconhecida(avisos, "Matéria orgânica", unidade, analise::setMateriaOrganica);
            return;
        }
        analise.setMateriaOrganica((carbono ? emDagKg.multiply(FATOR_CARBONO_PARA_MO) : emDagKg).setScale(2, RoundingMode.HALF_UP));
    }

    private static void desconhecida(List<String> avisos, String nome, String unidade, Consumer<BigDecimal> escrita) {
        escrita.accept(null);
        avisos.add(nome + ": o laudo usa a unidade \"" + unidade + "\", que o sistema não reconhece. O valor ficou em branco; confira no laudo.");
    }

    private static String normalizar(String unidade) {
        if (unidade == null) return "";
        return Normalizer.normalize(unidade, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT).trim();
    }
}
