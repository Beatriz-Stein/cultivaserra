package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.MunicipioRegiaoAgricolaResponseDTO;
import br.com.cultivaserra.dto.MunicipioResponseDTO;
import br.com.cultivaserra.service.MunicipioRegiaoAgricolaService;
import br.com.cultivaserra.service.MunicipioService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/municipios")
@RequiredArgsConstructor
public class MunicipioController {

    private final MunicipioService municipioService;
    private final MunicipioRegiaoAgricolaService municipioRegiaoAgricolaService;

    @GetMapping
    public List<MunicipioResponseDTO> listar() {
        return municipioService.listar();
    }

    @GetMapping("/{id}")
    public MunicipioResponseDTO buscarPorId(@PathVariable Long id) {
        return municipioService.buscarPorId(id);
    }

    @GetMapping("/{id}/regiao-agricola")
    public MunicipioRegiaoAgricolaResponseDTO buscarRegiaoAgricola(@PathVariable Long id) {
        return municipioRegiaoAgricolaService.obterVinculoAtivoDoMunicipio(id);
    }

    @PostMapping("/{municipioId}/regiao-agricola/{regiaoAgricolaId}")
    @PreAuthorize("hasRole('ADMIN')")
    public MunicipioRegiaoAgricolaResponseDTO atualizarRegiaoAgricola(
            @PathVariable Long municipioId,
            @PathVariable Long regiaoAgricolaId
    ) {
        return municipioRegiaoAgricolaService.atualizarVinculo(municipioId, regiaoAgricolaId);
    }
}
