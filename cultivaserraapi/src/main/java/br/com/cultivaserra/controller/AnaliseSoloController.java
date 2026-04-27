package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.AnaliseSoloRequest;
import br.com.cultivaserra.dto.AnaliseSoloResponse;
import br.com.cultivaserra.service.AnaliseSoloService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class AnaliseSoloController {

    private final AnaliseSoloService analiseSoloService;

    @PostMapping("/api/talhoes/{talhaoId}/analises-solo")
    @ResponseStatus(HttpStatus.CREATED)
    public AnaliseSoloResponse criar(@PathVariable Long talhaoId, @Valid @RequestBody AnaliseSoloRequest request) {
        return analiseSoloService.criar(talhaoId, request);
    }

    @GetMapping("/api/talhoes/{talhaoId}/analises-solo")
    public List<AnaliseSoloResponse> listar(@PathVariable Long talhaoId) {
        return analiseSoloService.listar(talhaoId);
    }

    @GetMapping("/api/analises-solo/{id}")
    public AnaliseSoloResponse buscarPorId(@PathVariable Long id) {
        return analiseSoloService.buscarPorId(id);
    }

    @PutMapping("/api/analises-solo/{id}")
    public AnaliseSoloResponse atualizar(@PathVariable Long id, @Valid @RequestBody AnaliseSoloRequest request) {
        return analiseSoloService.atualizar(id, request);
    }
}
