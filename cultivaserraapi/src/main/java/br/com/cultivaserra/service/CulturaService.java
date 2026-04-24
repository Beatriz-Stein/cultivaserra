package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.CulturaRequest;
import br.com.cultivaserra.dto.CulturaResponse;
import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.repository.CulturaRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CulturaService {

    private final CulturaRepository culturaRepository;

    public List<CulturaResponse> listar() {
        return culturaRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional
    public CulturaResponse criar(CulturaRequest request) {
        Cultura cultura = Cultura.builder()
                .nome(request.nome())
                .nomeCientifico(request.nomeCientifico())
                .cicloDias(request.cicloDias())
                .exigenciaHidrica(request.exigenciaHidrica())
                .exigenciaNutricional(request.exigenciaNutricional())
                .impactoSolo(request.impactoSolo())
                .familiaBotanica(request.familiaBotanica())
                .rentabilidadeMedia(request.rentabilidadeMedia())
                .descricao(request.descricao())
                .build();
        return toResponse(culturaRepository.save(cultura));
    }

    public CulturaResponse toResponse(Cultura cultura) {
        return new CulturaResponse(
                cultura.getId(),
                cultura.getNome(),
                cultura.getNomeCientifico(),
                cultura.getCicloDias(),
                cultura.getExigenciaHidrica(),
                cultura.getExigenciaNutricional(),
                cultura.getImpactoSolo(),
                cultura.getFamiliaBotanica(),
                cultura.getRentabilidadeMedia(),
                cultura.getDescricao()
        );
    }
}
