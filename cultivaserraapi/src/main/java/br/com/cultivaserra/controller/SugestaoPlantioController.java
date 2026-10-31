package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.SugestaoPlantioResponseDTO;
import br.com.cultivaserra.service.SugestaoPlantioService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class SugestaoPlantioController {

    private final SugestaoPlantioService sugestaoPlantioService;

    @GetMapping("/api/talhoes/{talhaoId}/sugestao-plantio")
    public SugestaoPlantioResponseDTO sugerir(@PathVariable Long talhaoId) {
        return sugestaoPlantioService.sugerir(talhaoId);
    }
}
