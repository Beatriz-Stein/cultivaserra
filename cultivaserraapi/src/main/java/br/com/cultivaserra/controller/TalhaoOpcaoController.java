package br.com.cultivaserra.controller;

import br.com.cultivaserra.dto.OpcaoSelectResponse;
import br.com.cultivaserra.enums.ExposicaoSolarEnum;
import br.com.cultivaserra.enums.RiscoDeErosaoEnum;
import br.com.cultivaserra.repository.TipoIrrigacaoRepository;
import br.com.cultivaserra.repository.TipoSoloRepository;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TalhaoOpcaoController {

    private final TipoSoloRepository tipoSoloRepository;
    private final TipoIrrigacaoRepository tipoIrrigacaoRepository;

    @GetMapping("/api/tipos-solo")
    public List<OpcaoSelectResponse> listarTiposSolo() {
        return tipoSoloRepository.findAll().stream()
                .map(tipoSolo -> new OpcaoSelectResponse(
                        tipoSolo.getId().toString(),
                        formatarLabel(tipoSolo.getNome(), tipoSolo.getDescricao())))
                .toList();
    }

    @GetMapping("/api/tipos-irrigacao")
    public List<OpcaoSelectResponse> listarTiposIrrigacao() {
        return tipoIrrigacaoRepository.findAll().stream()
                .map(tipoIrrigacao -> new OpcaoSelectResponse(
                        tipoIrrigacao.getId().toString(),
                        formatarLabel(tipoIrrigacao.getNome(), tipoIrrigacao.getDescricao())))
                .toList();
    }

    @GetMapping("/api/exposicoes-solares")
    public List<OpcaoSelectResponse> listarExposicoesSolares() {
        return Arrays.stream(ExposicaoSolarEnum.values())
                .map(opcao -> new OpcaoSelectResponse(opcao.name(), opcao.getDescricao()))
                .toList();
    }

    @GetMapping("/api/riscos-erosao")
    public List<OpcaoSelectResponse> listarRiscosErosao() {
        return Arrays.stream(RiscoDeErosaoEnum.values())
                .map(opcao -> new OpcaoSelectResponse(opcao.name(), opcao.getDescricao()))
                .toList();
    }

    private String formatarLabel(String nome, String descricao) {
        if (descricao == null || descricao.isBlank()) {
            return nome;
        }
        return nome + " -> " + descricao;
    }
}
