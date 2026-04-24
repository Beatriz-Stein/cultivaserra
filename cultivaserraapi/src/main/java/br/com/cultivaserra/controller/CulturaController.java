package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.CulturaRequest;
import br.com.cultivaserra.dto.CulturaResponse;
import br.com.cultivaserra.service.CulturaService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/culturas")
@RequiredArgsConstructor
public class CulturaController {

    private final CulturaService culturaService;

    @GetMapping
    public List<CulturaResponse> listar() {
        return culturaService.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CulturaResponse criar(@Valid @RequestBody CulturaRequest request) {
        return culturaService.criar(request);
    }
}
