package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.MunicipioResponseDTO;
import br.com.cultivaserra.entity.Municipio;
import br.com.cultivaserra.entity.RegiaoAgricola;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.MunicipioRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MunicipioService {

    private final MunicipioRepository municipioRepository;
    private final MunicipioRegiaoAgricolaService municipioRegiaoAgricolaService;

    public List<MunicipioResponseDTO> listar() {
        return municipioRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public MunicipioResponseDTO buscarPorId(Long id) {
        return toResponse(obterEntidade(id));
    }

    public Municipio obterEntidade(Long id) {
        return municipioRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Município não encontrado."));
    }

    private MunicipioResponseDTO toResponse(Municipio municipio) {
        RegiaoAgricola regiaoAgricola = municipioRegiaoAgricolaService.obterRegiaoAtivaDoMunicipio(municipio.getId());
        return new MunicipioResponseDTO(
                municipio.getId(),
                municipio.getNome(),
                municipio.getEstado(),
                municipio.getCodigoIbge(),
                municipio.getAltitudeMedia(),
                regiaoAgricola.getId(),
                regiaoAgricola.getNome(),
                true
        );
    }
}
