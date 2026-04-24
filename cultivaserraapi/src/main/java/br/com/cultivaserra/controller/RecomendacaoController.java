package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.GerarRecomendacaoRequest;
import br.com.cultivaserra.dto.RecomendacaoResponse;
import br.com.cultivaserra.service.RecomendacaoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recomendacoes")
@RequiredArgsConstructor
public class RecomendacaoController {

    private final RecomendacaoService recomendacaoService;

    @PostMapping("/gerar")
    public RecomendacaoResponse gerar(@Valid @RequestBody GerarRecomendacaoRequest request) {
        return recomendacaoService.gerar(request);
    }

    @GetMapping
    public List<RecomendacaoResponse> listar() {
        return recomendacaoService.listar();
    }
}
