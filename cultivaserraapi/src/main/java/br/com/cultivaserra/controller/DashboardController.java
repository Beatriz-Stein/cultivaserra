package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.DashboardResponseDTO;
import br.com.cultivaserra.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping
    public DashboardResponseDTO obter() {
        return dashboardService.obter();
    }
}
