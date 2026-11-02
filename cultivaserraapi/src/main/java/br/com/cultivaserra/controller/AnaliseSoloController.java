package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.AnaliseSoloRequest;
import br.com.cultivaserra.dto.AnaliseSoloResponse;
import br.com.cultivaserra.dto.AnaliseSoloImportacaoErroResponseDTO;
import br.com.cultivaserra.dto.AnaliseSoloImportacaoResponseDTO;
import br.com.cultivaserra.exception.AutenticacaoException;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.service.AnaliseSoloImportacaoService;
import br.com.cultivaserra.service.AnaliseSoloService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
public class AnaliseSoloController {

    private final AnaliseSoloService analiseSoloService;
    private final AnaliseSoloImportacaoService analiseSoloImportacaoService;

    @PostMapping("/api/talhoes/{talhaoId}/analises-solo")
    @ResponseStatus(HttpStatus.CREATED)
    public AnaliseSoloResponse criar(@PathVariable Long talhaoId, @Valid @RequestBody AnaliseSoloRequest request) {
        return analiseSoloService.criar(talhaoId, request);
    }

    @GetMapping("/api/talhoes/{talhaoId}/analises-solo")
    public List<AnaliseSoloResponse> listar(@PathVariable Long talhaoId) {
        return analiseSoloService.listar(talhaoId);
    }

    @PostMapping("/api/propriedades/{propriedadeId}/talhoes/{talhaoId}/analises/importar")
    public ResponseEntity<?> importar(
            @PathVariable Long propriedadeId,
            @PathVariable Long talhaoId,
            @RequestParam("arquivo") MultipartFile arquivo
    ) {
        try {
            AnaliseSoloImportacaoResponseDTO response = analiseSoloImportacaoService.importar(propriedadeId, talhaoId, arquivo);
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
        } catch (RegraNegocioException ex) {
            return ResponseEntity.badRequest().body(new AnaliseSoloImportacaoErroResponseDTO(
                    analiseSoloImportacaoService.mensagemErroImportacao(),
                    ex.getMessage()
            ));
        } catch (RecursoNaoEncontradoException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new AnaliseSoloImportacaoErroResponseDTO(
                    analiseSoloImportacaoService.mensagemErroImportacao(),
                    ex.getMessage()
            ));
        } catch (AutenticacaoException ex) {
            throw ex;
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new AnaliseSoloImportacaoErroResponseDTO(
                    analiseSoloImportacaoService.mensagemErroImportacao(),
                    ex.getMessage()
            ));
        }
    }

    @GetMapping("/api/analises-solo/{id}")
    public AnaliseSoloResponse buscarPorId(@PathVariable Long id) {
        return analiseSoloService.buscarPorId(id);
    }

    @PutMapping("/api/analises-solo/{id}")
    public AnaliseSoloResponse atualizar(@PathVariable Long id, @Valid @RequestBody AnaliseSoloRequest request) {
        return analiseSoloService.atualizar(id, request);
    }

    @DeleteMapping("/api/analises-solo/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remover(@PathVariable Long id) {
        analiseSoloService.remover(id);
    }
}
