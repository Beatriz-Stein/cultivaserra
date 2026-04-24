package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.AnaliseSoloRequest;
import br.com.cultivaserra.dto.AnaliseSoloResponse;
import br.com.cultivaserra.entity.AnaliseSolo;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.repository.AnaliseSoloRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnaliseSoloService {

    private final AnaliseSoloRepository analiseSoloRepository;
    private final TalhaoService talhaoService;

    @Transactional
    public AnaliseSoloResponse criar(Long talhaoId, AnaliseSoloRequest request) {
        Talhao talhao = talhaoService.obterEntidadeDoUsuario(talhaoId);
        AnaliseSolo analise = AnaliseSolo.builder()
                .talhao(talhao)
                .dataAnalise(request.dataAnalise())
                .ph(request.ph())
                .materiaOrganica(request.materiaOrganica())
                .nitrogenio(request.nitrogenio())
                .fosforo(request.fosforo())
                .potassio(request.potassio())
                .calcio(request.calcio())
                .magnesio(request.magnesio())
                .enxofre(request.enxofre())
                .aluminio(request.aluminio())
                .saturacaoBases(request.saturacaoBases())
                .textura(request.textura())
                .observacoes(request.observacoes())
                .arquivoLaudo(request.arquivoLaudo())
                .build();
        return toResponse(analiseSoloRepository.save(analise));
    }

    public List<AnaliseSoloResponse> listar(Long talhaoId) {
        talhaoService.obterEntidadeDoUsuario(talhaoId);
        return analiseSoloRepository.findByTalhaoIdOrderByDataAnaliseDesc(talhaoId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public AnaliseSoloResponse toResponse(AnaliseSolo analise) {
        return new AnaliseSoloResponse(
                analise.getId(),
                analise.getTalhao().getId(),
                analise.getDataAnalise(),
                analise.getPh(),
                analise.getMateriaOrganica(),
                analise.getNitrogenio(),
                analise.getFosforo(),
                analise.getPotassio(),
                analise.getCalcio(),
                analise.getMagnesio(),
                analise.getEnxofre(),
                analise.getAluminio(),
                analise.getSaturacaoBases(),
                analise.getTextura(),
                analise.getObservacoes(),
                analise.getArquivoLaudo()
        );
    }
}
