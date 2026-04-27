package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.MunicipioResponseDTO;
import br.com.cultivaserra.dto.RegiaoAgricolaResponseDTO;
import br.com.cultivaserra.entity.Municipio;
import br.com.cultivaserra.entity.MunicipioRegiaoAgricola;
import br.com.cultivaserra.entity.RegiaoAgricola;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.repository.MunicipioRegiaoAgricolaRepository;
import br.com.cultivaserra.repository.RegiaoAgricolaRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RegiaoAgricolaService {

    private final RegiaoAgricolaRepository regiaoAgricolaRepository;
    private final MunicipioRegiaoAgricolaRepository municipioRegiaoAgricolaRepository;

    public List<RegiaoAgricolaResponseDTO> listar() {
        return regiaoAgricolaRepository.findByAtivoTrueOrderByNomeAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public RegiaoAgricolaResponseDTO buscarPorId(Long id) {
        return toResponse(obterEntidade(id));
    }

    public RegiaoAgricola obterEntidade(Long id) {
        return regiaoAgricolaRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Região agrícola não encontrada."));
    }

    public List<MunicipioResponseDTO> listarMunicipios(Long regiaoAgricolaId) {
        obterEntidade(regiaoAgricolaId);
        return municipioRegiaoAgricolaRepository.findByRegiaoAgricolaIdAndAtivoTrue(regiaoAgricolaId)
                .stream()
                .map(vinculo -> toMunicipioResponse(vinculo.getMunicipio(), vinculo.getRegiaoAgricola()))
                .toList();
    }

    public RegiaoAgricolaResponseDTO toResponse(RegiaoAgricola regiaoAgricola) {
        return new RegiaoAgricolaResponseDTO(
                regiaoAgricola.getId(),
                regiaoAgricola.getNome(),
                regiaoAgricola.getEstado(),
                regiaoAgricola.getDescricao(),
                regiaoAgricola.getCaracteristicas(),
                regiaoAgricola.getCulturasRecomendadas(),
                regiaoAgricola.getAtivo(),
                regiaoAgricola.getDataCriacao(),
                regiaoAgricola.getDataAtualizacao()
        );
    }

    private MunicipioResponseDTO toMunicipioResponse(Municipio municipio, RegiaoAgricola regiaoAgricola) {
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
