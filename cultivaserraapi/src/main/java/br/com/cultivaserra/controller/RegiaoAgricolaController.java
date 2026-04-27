package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.MunicipioResponseDTO;
import br.com.cultivaserra.dto.RegiaoAgricolaResponseDTO;
import br.com.cultivaserra.service.RegiaoAgricolaService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/regioes-agricolas")
@RequiredArgsConstructor
public class RegiaoAgricolaController {

    private final RegiaoAgricolaService regiaoAgricolaService;

    @GetMapping
    public List<RegiaoAgricolaResponseDTO> listar() {
        return regiaoAgricolaService.listar();
    }

    @GetMapping("/{id}")
    public RegiaoAgricolaResponseDTO buscarPorId(@PathVariable Long id) {
        return regiaoAgricolaService.buscarPorId(id);
    }

    @GetMapping("/{id}/municipios")
    public List<MunicipioResponseDTO> listarMunicipios(@PathVariable Long id) {
        return regiaoAgricolaService.listarMunicipios(id);
    }
}
