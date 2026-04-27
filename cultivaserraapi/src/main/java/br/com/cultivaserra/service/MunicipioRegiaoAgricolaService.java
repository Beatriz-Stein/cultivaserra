package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.MunicipioRegiaoAgricolaResponseDTO;
import br.com.cultivaserra.entity.Municipio;
import br.com.cultivaserra.entity.MunicipioRegiaoAgricola;
import br.com.cultivaserra.entity.MunicipioRegiaoAgricolaId;
import br.com.cultivaserra.entity.RegiaoAgricola;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.MunicipioRegiaoAgricolaRepository;
import br.com.cultivaserra.repository.MunicipioRepository;
import br.com.cultivaserra.repository.RegiaoAgricolaRepository;
import jakarta.transaction.Transactional;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MunicipioRegiaoAgricolaService {

    private final MunicipioRegiaoAgricolaRepository municipioRegiaoAgricolaRepository;
    private final MunicipioRepository municipioRepository;
    private final RegiaoAgricolaRepository regiaoAgricolaRepository;

    public List<MunicipioRegiaoAgricola> listarVinculosAtivosPorRegiao(Long regiaoAgricolaId) {
        return municipioRegiaoAgricolaRepository.findByRegiaoAgricolaIdAndAtivoTrue(regiaoAgricolaId);
    }

    public RegiaoAgricola obterRegiaoAtivaDoMunicipio(Long municipioId) {
        return municipioRegiaoAgricolaRepository.findFirstByMunicipio_IdAndAtivoTrue(municipioId)
                .map(MunicipioRegiaoAgricola::getRegiaoAgricola)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Região agrícola do município não encontrada."));
    }

    public MunicipioRegiaoAgricolaResponseDTO obterVinculoAtivoDoMunicipio(Long municipioId) {
        return municipioRegiaoAgricolaRepository.findFirstByMunicipio_IdAndAtivoTrue(municipioId)
                .map(this::toResponse)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Região agrícola do município não encontrada."));
    }

    @Transactional
    public MunicipioRegiaoAgricolaResponseDTO atualizarVinculo(Long municipioId, Long regiaoAgricolaId) {
        Municipio municipio = municipioRepository.findById(municipioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Município não encontrado."));
        RegiaoAgricola regiaoAgricola = regiaoAgricolaRepository.findById(regiaoAgricolaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Região agrícola não encontrada."));

        municipioRegiaoAgricolaRepository.findByMunicipioIdAndAtivoTrue(municipioId)
                .forEach(vinculo -> {
                    vinculo.setAtivo(false);
                    municipioRegiaoAgricolaRepository.save(vinculo);
                });

        MunicipioRegiaoAgricola vinculo = municipioRegiaoAgricolaRepository
                .findByMunicipio_IdAndRegiaoAgricola_Id(municipioId, regiaoAgricolaId)
                .orElseGet(() -> MunicipioRegiaoAgricola.builder()
                        .id(new MunicipioRegiaoAgricolaId(municipioId, regiaoAgricolaId))
                        .municipio(municipio)
                        .regiaoAgricola(regiaoAgricola)
                        .build());

        vinculo.setMunicipio(municipio);
        vinculo.setRegiaoAgricola(regiaoAgricola);
        vinculo.setAtivo(true);
        return toResponse(municipioRegiaoAgricolaRepository.save(vinculo));
    }

    public MunicipioRegiaoAgricolaResponseDTO toResponse(MunicipioRegiaoAgricola vinculo) {
        return new MunicipioRegiaoAgricolaResponseDTO(
                vinculo.getMunicipio().getId(),
                vinculo.getMunicipio().getNome(),
                vinculo.getRegiaoAgricola().getId(),
                vinculo.getRegiaoAgricola().getNome(),
                vinculo.getAtivo(),
                vinculo.getDataCriacao(),
                vinculo.getDataAtualizacao()
        );
    }
}
