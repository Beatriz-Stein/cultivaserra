package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.CulturasDoUsuarioRequest;
import br.com.cultivaserra.dto.UsuarioResponse;
import br.com.cultivaserra.service.UsuarioService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {

    private final UsuarioService usuarioService;

    @GetMapping("/me")
    public UsuarioResponse me() {
        return usuarioService.me();
    }

    /** Ids das culturas que o produtor planta ou consegue plantar. */
    @GetMapping("/me/culturas")
    public List<Long> culturasQuePlanto() {
        return usuarioService.culturasQuePlanto();
    }

    @PutMapping("/me/culturas")
    public List<Long> salvarCulturasQuePlanto(@RequestBody CulturasDoUsuarioRequest request) {
        return usuarioService.salvarCulturasQuePlanto(request.culturaIds());
    }
}
