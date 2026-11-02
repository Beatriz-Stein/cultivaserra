package br.com.cultivaserra.service;

import br.com.cultivaserra.entity.AnaliseSolo;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Confere os valores que a IA leu do laudo antes de salvar.
 * Valor fora de uma faixa possível não é salvo (fica em branco para o produtor conferir);
 * dois enganos de unidade comuns e inconfundíveis são convertidos, sempre com aviso.
 */
final class LeituraLaudoValidador {

    private LeituraLaudoValidador() {
    }

    static List<String> revisar(AnaliseSolo analise) {
        List<String> avisos = new ArrayList<>();

        // Potássio abaixo de 3 só faz sentido em cmolc/dm³ (em mg/dm³ o mínimo comum passa de 10).
        BigDecimal potassio = analise.getPotassio();
        if (potassio != null && potassio.signum() > 0 && potassio.compareTo(new BigDecimal("3")) < 0) {
            BigDecimal convertido = potassio.multiply(new BigDecimal("391")).setScale(0, RoundingMode.HALF_UP);
            analise.setPotassio(convertido);
            avisos.add("O potássio parecia estar em cmolc/dm³ (" + potassio.toPlainString() + "). Convertemos para "
                    + convertido.toPlainString() + " mg/dm³. Confira no laudo.");
        }

        // Matéria orgânica acima de 15 só faz sentido em g/kg; o sistema usa dag/kg (%).
        BigDecimal materiaOrganica = analise.getMateriaOrganica();
        if (materiaOrganica != null && materiaOrganica.compareTo(new BigDecimal("15")) > 0
                && materiaOrganica.compareTo(new BigDecimal("150")) <= 0) {
            BigDecimal convertido = materiaOrganica.divide(BigDecimal.TEN, 2, RoundingMode.HALF_UP);
            analise.setMateriaOrganica(convertido);
            avisos.add("A matéria orgânica parecia estar em g/kg (" + materiaOrganica.toPlainString() + "). Convertemos para "
                    + convertido.toPlainString() + " dag/kg. Confira no laudo.");
        }

        faixa(avisos, "pH", analise::getPh, analise::setPh, "3", "9.5");
        faixa(avisos, "Fósforo", analise::getFosforo, analise::setFosforo, "0", "600");
        faixa(avisos, "Potássio", analise::getPotassio, analise::setPotassio, "0", "2000");
        faixa(avisos, "Sódio", analise::getSodio, analise::setSodio, "0", "500");
        faixa(avisos, "Cálcio", analise::getCalcio, analise::setCalcio, "0", "30");
        faixa(avisos, "Magnésio", analise::getMagnesio, analise::setMagnesio, "0", "15");
        faixa(avisos, "Alumínio", analise::getAluminio, analise::setAluminio, "0", "10");
        faixa(avisos, "Acidez potencial (H + Al)", analise::getHAl, analise::setHAl, "0", "40");
        faixa(avisos, "Matéria orgânica", analise::getMateriaOrganica, analise::setMateriaOrganica, "0", "15");
        faixa(avisos, "Enxofre", analise::getEnxofre, analise::setEnxofre, "0", "500");
        faixa(avisos, "Fósforo remanescente", analise::getPRem, analise::setPRem, "0", "60");
        faixa(avisos, "Soma de bases", analise::getSomaBases, analise::setSomaBases, "0", "60");
        faixa(avisos, "CTC efetiva", analise::getCtcEfetiva, analise::setCtcEfetiva, "0", "60");
        faixa(avisos, "CTC a pH 7", analise::getCtcTotal, analise::setCtcTotal, "0", "80");
        faixa(avisos, "Saturação por bases (V%)", analise::getSaturacaoBases, analise::setSaturacaoBases, "0", "100");
        faixa(avisos, "Saturação por alumínio (m%)", analise::getSaturacaoAluminio, analise::setSaturacaoAluminio, "0", "100");

        if (analise.getDataAnalise() != null && analise.getDataAnalise().isAfter(LocalDate.now())) {
            avisos.add("A data lida do laudo está no futuro. Confira a data da análise.");
        }
        if (analise.getPh() == null && analise.getCalcio() == null && analise.getPotassio() == null) {
            avisos.add("Não encontramos os valores principais (pH, cálcio, potássio). Preencha com os números do laudo.");
        }
        return avisos;
    }

    private static void faixa(List<String> avisos, String nome, Supplier<BigDecimal> leitura, Consumer<BigDecimal> escrita,
                              String minimo, String maximo) {
        BigDecimal valor = leitura.get();
        if (valor == null) return;
        if (valor.compareTo(new BigDecimal(minimo)) < 0 || valor.compareTo(new BigDecimal(maximo)) > 0) {
            escrita.accept(null);
            avisos.add(nome + ": o valor lido (" + valor.toPlainString().replace('.', ',')
                    + ") não parece correto e ficou em branco. Confira no laudo.");
        }
    }
}
