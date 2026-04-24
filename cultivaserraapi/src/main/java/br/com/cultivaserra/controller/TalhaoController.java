package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.TalhaoRequest;
import br.com.cultivaserra.dto.TalhaoResponse;
import br.com.cultivaserra.service.TalhaoService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TalhaoController {

    private final TalhaoService talhaoService;

    @PostMapping("/api/propriedades/{propriedadeId}/talhoes")
    @ResponseStatus(HttpStatus.CREATED)
    public TalhaoResponse criar(@PathVariable Long propriedadeId, @Valid @RequestBody TalhaoRequest request) {
        return talhaoService.criar(propriedadeId, request);
    }

    @GetMapping("/api/propriedades/{propriedadeId}/talhoes")
    public List<TalhaoResponse> listarPorPropriedade(@PathVariable Long propriedadeId) {
        return talhaoService.listarPorPropriedade(propriedadeId);
    }

    @GetMapping("/api/talhoes/{id}")
    public TalhaoResponse buscarPorId(@PathVariable Long id) {
        return talhaoService.buscarPorId(id);
    }

    @PutMapping("/api/talhoes/{id}")
    public TalhaoResponse atualizar(@PathVariable Long id, @Valid @RequestBody TalhaoRequest request) {
        return talhaoService.atualizar(id, request);
    }

    @DeleteMapping("/api/talhoes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        talhaoService.remover(id);
    }
}
