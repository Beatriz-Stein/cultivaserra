package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.PropriedadeRequest;
import br.com.cultivaserra.dto.PropriedadeComTalhoesResponseDTO;
import br.com.cultivaserra.dto.PropriedadeResponse;
import br.com.cultivaserra.service.PropriedadeService;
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
@RequestMapping("/api/propriedades")
@RequiredArgsConstructor
public class PropriedadeController {

    private final PropriedadeService propriedadeService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PropriedadeResponse criar(@Valid @RequestBody PropriedadeRequest request) {
        return propriedadeService.criar(request);
    }

    @GetMapping
    public List<PropriedadeResponse> listar() {
        return propriedadeService.listar();
    }

    @GetMapping("/minhas-com-talhoes")
    public List<PropriedadeComTalhoesResponseDTO> listarMinhasComTalhoes() {
        return propriedadeService.listarMinhasComTalhoes();
    }

    @GetMapping("/{id}")
    public PropriedadeResponse buscarPorId(@PathVariable Long id) {
        return propriedadeService.buscarPorId(id);
    }

    @PutMapping("/{id}")
    public PropriedadeResponse atualizar(@PathVariable Long id, @Valid @RequestBody PropriedadeRequest request) {
        return propriedadeService.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        propriedadeService.remover(id);
    }
}
