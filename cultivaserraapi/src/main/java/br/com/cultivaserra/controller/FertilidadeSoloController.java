package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.FertilidadeSoloResponse;
import br.com.cultivaserra.service.FertilidadeSoloService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class FertilidadeSoloController {

    private final FertilidadeSoloService fertilidadeSoloService;

    @GetMapping("/api/analises-solo/{id}/fertilidade")
    public ResponseEntity<FertilidadeSoloResponse> calcular(@PathVariable Long id) {
        return ResponseEntity.ok(fertilidadeSoloService.calcular(id));
    }
}
