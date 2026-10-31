package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.PlantioEncerramentoRequest;
import br.com.cultivaserra.dto.PlantioOcorrenciaRequest;
import br.com.cultivaserra.dto.PlantioOcorrenciaResponse;
import br.com.cultivaserra.dto.PlantioRequest;
import br.com.cultivaserra.dto.PlantioResponse;
import br.com.cultivaserra.service.PlantioService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class PlantioController {

    private final PlantioService plantioService;

    @GetMapping("/api/plantios")
    public List<PlantioResponse> listar() {
        return plantioService.listarDoUsuario();
    }

    @PostMapping("/api/talhoes/{talhaoId}/plantios")
    @ResponseStatus(HttpStatus.CREATED)
    public PlantioResponse criar(@PathVariable Long talhaoId, @Valid @RequestBody PlantioRequest request) {
        return plantioService.criar(talhaoId, request);
    }

    @GetMapping("/api/talhoes/{talhaoId}/plantios")
    public List<PlantioResponse> listarPorTalhao(@PathVariable Long talhaoId) {
        return plantioService.listarPorTalhao(talhaoId);
    }

    @GetMapping("/api/plantios/{id}")
    public PlantioResponse buscarPorId(@PathVariable Long id) {
        return plantioService.buscarPorId(id);
    }

    @PutMapping("/api/plantios/{id}")
    public PlantioResponse atualizar(@PathVariable Long id, @Valid @RequestBody PlantioRequest request) {
        return plantioService.atualizar(id, request);
    }

    @PatchMapping("/api/plantios/{id}/encerrar")
    public PlantioResponse encerrar(@PathVariable Long id, @Valid @RequestBody PlantioEncerramentoRequest request) {
        return plantioService.encerrar(id, request);
    }

    @DeleteMapping("/api/plantios/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        plantioService.remover(id);
    }

    @PostMapping("/api/plantios/{id}/ocorrencias")
    @ResponseStatus(HttpStatus.CREATED)
    public PlantioOcorrenciaResponse registrarOcorrencia(@PathVariable Long id, @Valid @RequestBody PlantioOcorrenciaRequest request) {
        return plantioService.registrarOcorrencia(id, request);
    }

    @DeleteMapping("/api/plantios/{id}/ocorrencias/{ocorrenciaId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removerOcorrencia(@PathVariable Long id, @PathVariable Long ocorrenciaId) {
        plantioService.removerOcorrencia(id, ocorrenciaId);
    }
}
