package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.AnaliseSoloRequest;
import br.com.cultivaserra.dto.AnaliseSoloResponse;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import jakarta.transaction.Transactional;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnaliseSoloService {

    private final AnaliseSoloRepository analiseSoloRepository;
    private final TalhaoService talhaoService;
    private final FertilidadeSoloService fertilidadeSoloService;

    @Transactional
    public AnaliseSoloResponse criar(Long talhaoId, AnaliseSoloRequest request) {
        Talhao talhao = talhaoService.obterEntidadeDoUsuario(talhaoId);

        AnaliseSolo analise = AnaliseSolo.builder()
                .talhao(talhao)
                .dataAnalise(request.dataAnalise())
                .ph(request.ph())
                .materiaOrganica(request.materiaOrganica())
                .fosforo(request.fosforo())
                .potassio(request.potassio())
                .calcio(request.calcio())
                .magnesio(request.magnesio())
                .enxofre(request.enxofre())
                .aluminio(request.aluminio())
                .hAl(request.hAl())
                .sodio(request.sodio())
                .pRem(request.pRem())
                .textura(request.textura())
                .profundidade(request.profundidade())
                .observacoes(request.observacoes())
                .arquivoLaudo(request.arquivoLaudo())
                .dataImportacao(LocalDateTime.now())
                .build();
        calcularCtcs(analise);

        return toResponse(analiseSoloRepository.save(analise));
    }

    /**
     * CTC total só com H + Al e CTC efetiva só com alumínio (e ambas com cálcio e magnésio). Antes, o valor em branco
     * entrava como zero e a CTC gravada ficava igual à soma de bases.
     */
    private void calcularCtcs(AnaliseSolo analise) {
        boolean bases = temBases(analise);
        analise.setCtcTotal(bases && analise.getHAl() != null ? arredondar(fertilidadeSoloService.calcularCtcTotal(analise)) : null);
        analise.setCtcEfetiva(bases && analise.getAluminio() != null ? arredondar(fertilidadeSoloService.calcularCtcEfetiva(analise)) : null);
    }

    private static boolean temBases(AnaliseSolo analise) {
        return analise.getCalcio() != null && analise.getMagnesio() != null;
    }

    /** Apaga a análise e o PDF do laudo guardado no servidor (usado ao descartar uma leitura da IA). */
    @Transactional
    public void remover(Long id) {
        AnaliseSolo analise = obterEntidadeDoUsuario(id);
        analiseSoloRepository.delete(analise);
        apagarPdf(analise.getArquivoPdfCaminho());
    }

    private void apagarPdf(String caminhoRelativo) {
        if (caminhoRelativo == null || caminhoRelativo.isBlank()) return;
        Path raizUpload = Path.of(System.getProperty("user.home"), "upload").normalize();
        Path arquivo = raizUpload.resolve(caminhoRelativo).normalize();
        if (!arquivo.startsWith(raizUpload)) return;
        try {
            Files.deleteIfExists(arquivo);
        } catch (IOException ex) {
            log.warn("Não foi possível apagar o PDF {}: {}", arquivo, ex.getMessage());
        }
    }

    public List<AnaliseSoloResponse> listar(Long talhaoId) {
        talhaoService.obterEntidadeDoUsuario(talhaoId);

        return analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(talhaoId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AnaliseSoloResponse buscarPorId(Long id) {
        return toResponse(obterEntidadeDoUsuario(id));
    }

    @Transactional
    public AnaliseSoloResponse atualizar(Long id, AnaliseSoloRequest request) {
        AnaliseSolo analise = obterEntidadeDoUsuario(id);
        analise.setDataAnalise(request.dataAnalise());
        analise.setPh(request.ph());
        analise.setMateriaOrganica(request.materiaOrganica());
        analise.setFosforo(request.fosforo());
        analise.setPotassio(request.potassio());
        analise.setCalcio(request.calcio());
        analise.setMagnesio(request.magnesio());
        analise.setEnxofre(request.enxofre());
        analise.setAluminio(request.aluminio());
        analise.setHAl(request.hAl());
        analise.setSodio(request.sodio());
        analise.setPRem(request.pRem());
        analise.setTextura(request.textura());
        analise.setProfundidade(request.profundidade());
        analise.setObservacoes(request.observacoes());
        analise.setArquivoLaudo(request.arquivoLaudo());
        calcularCtcs(analise);
        // Os índices lidos do laudo deixam de valer quando o produtor corrige os números:
        // sem eles, tela inicial e sugestões recalculam a partir dos valores editados.
        analise.setSomaBases(temBases(analise) ? arredondar(fertilidadeSoloService.calcularSomaBases(analise)) : null);
        analise.setSaturacaoBases(null);
        analise.setSaturacaoAluminio(null);

        return toResponse(analiseSoloRepository.save(analise));
    }

    private AnaliseSolo obterEntidadeDoUsuario(Long id) {
        AnaliseSolo analise = analiseSoloRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Análise de solo não encontrada."));
        talhaoService.obterEntidadeDoUsuario(analise.getTalhao().getId());
        return analise;
    }

    public AnaliseSoloResponse toResponse(AnaliseSolo analise) {
        return new AnaliseSoloResponse(
                analise.getId(),
                analise.getTalhao().getId(),
                analise.getDataAnalise(),

                analise.getPh(),
                analise.getMateriaOrganica(),

                analise.getFosforo(),
                analise.getPotassio(),
                analise.getCalcio(),
                analise.getMagnesio(),
                analise.getEnxofre(),

                analise.getAluminio(),
                analise.getHAl(),

                analise.getSodio(),

                analise.getPRem(),
                analise.getCtcTotal(),
                analise.getCtcEfetiva(),

                analise.getTextura(),
                analise.getProfundidade(),

                analise.getObservacoes(),
                analise.getArquivoLaudo()
        );
    }

    private BigDecimal arredondar(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP);
    }
}
