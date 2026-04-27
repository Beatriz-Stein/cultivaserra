package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.RecomendacaoAgricolaRequestDTO;
import br.com.cultivaserra.dto.RecomendacaoAgricolaResponseDTO;
import br.com.cultivaserra.service.RecomendacaoAgricolaInteligenteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recomendacoes-agricolas")
@RequiredArgsConstructor
public class RecomendacaoAgricolaController {

    private final RecomendacaoAgricolaInteligenteService recomendacaoAgricolaInteligenteService;

    @PostMapping("/regiao")
    public RecomendacaoAgricolaResponseDTO gerarPorRegiao(@Valid @RequestBody RecomendacaoAgricolaRequestDTO request) {
        return recomendacaoAgricolaInteligenteService.gerar(request);
    }
}
