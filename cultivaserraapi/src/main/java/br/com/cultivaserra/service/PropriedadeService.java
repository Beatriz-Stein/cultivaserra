package br.com.cultivaserra.service;

import br.com.cultivaserra.dto.PropriedadeRequest;
import br.com.cultivaserra.dto.PropriedadeComTalhoesResponseDTO;
import br.com.cultivaserra.dto.PropriedadeResponse;
import br.com.cultivaserra.dto.TalhaoResumoResponseDTO;
import br.com.cultivaserra.entity.Municipio;
import br.com.cultivaserra.entity.Propriedade;
import br.com.cultivaserra.entity.RegiaoAgricola;
import br.com.cultivaserra.entity.Talhao;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.exception.RecursoNaoEncontradoException;
import br.com.cultivaserra.exception.RegraNegocioException;
import br.com.cultivaserra.repository.MunicipioRepository;
import br.com.cultivaserra.repository.PlantioRepository;
import br.com.cultivaserra.repository.PropriedadeRepository;
import br.com.cultivaserra.repository.TalhaoRepository;
import jakarta.transaction.Transactional;
import java.util.Base64;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class PropriedadeService {

    private static final Pattern FOTO_SUGERIDA = Pattern.compile("sugerida:[a-z0-9-]{1,40}");
    private static final Pattern FOTO_ENVIADA = Pattern.compile("data:image/(jpeg|png|webp);base64,");

    private final PropriedadeRepository propriedadeRepository;
    private final MunicipioRepository municipioRepository;
    private final TalhaoRepository talhaoRepository;
    private final PlantioRepository plantioRepository;
    private final UsuarioService usuarioService;
    private final MunicipioRegiaoAgricolaService municipioRegiaoAgricolaService;

    @Transactional
    public PropriedadeResponse criar(PropriedadeRequest request) {
        Usuario usuario = usuarioService.getUsuarioAutenticado();
        Municipio municipio = municipioRepository.findById(request.municipioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Município não encontrado."));

        Propriedade propriedade = Propriedade.builder()
                .usuario(usuario)
                .municipio(municipio)
                .nome(request.nome())
                .localizacao(request.localizacao())
                .areaTotal(request.areaTotal())
                .areaCultivavel(request.areaCultivavel())
                .altitude(request.altitude())
                .declividade(request.declividade())
                .observacoes(request.observacoes())
                .foto(validarFoto(request.foto()))
                .build();

        Propriedade salva = propriedadeRepository.save(propriedade);
        log.info("Propriedade criada: {} para usuário {}", salva.getNome(), usuario.getEmail());
        return toResponse(salva);
    }

    public List<PropriedadeResponse> listar() {
        return propriedadeRepository.findByUsuarioId(usuarioService.getUsuarioAutenticado().getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public List<PropriedadeComTalhoesResponseDTO> listarMinhasComTalhoes() {
        Long usuarioId = usuarioService.getUsuarioAutenticado().getId();
        List<Propriedade> propriedades = propriedadeRepository.findByUsuarioId(usuarioId);
        List<Long> propriedadeIds = propriedades.stream().map(Propriedade::getId).toList();
        Map<Long, List<Talhao>> talhoesPorPropriedade = propriedadeIds.isEmpty()
                ? Map.of()
                : talhaoRepository.findByPropriedadeIdIn(propriedadeIds)
                        .stream()
                        .collect(Collectors.groupingBy(talhao -> talhao.getPropriedade().getId()));

        return propriedades.stream()
                .map(propriedade -> toResponseComTalhoes(
                        propriedade,
                        talhoesPorPropriedade.getOrDefault(propriedade.getId(), List.of())))
                .toList();
    }

    public PropriedadeResponse buscarPorId(Long id) {
        return toResponse(obterEntidadeDoUsuario(id));
    }

    @Transactional
    public PropriedadeResponse atualizar(Long id, PropriedadeRequest request) {
        Propriedade propriedade = obterEntidadeDoUsuario(id);
        Municipio municipio = municipioRepository.findById(request.municipioId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Município não encontrado."));
        propriedade.setMunicipio(municipio);
        propriedade.setNome(request.nome());
        propriedade.setLocalizacao(request.localizacao());
        propriedade.setAreaTotal(request.areaTotal());
        propriedade.setAreaCultivavel(request.areaCultivavel());
        propriedade.setAltitude(request.altitude());
        propriedade.setDeclividade(request.declividade());
        propriedade.setObservacoes(request.observacoes());
        propriedade.setFoto(validarFoto(request.foto()));
        return toResponse(propriedadeRepository.save(propriedade));
    }

    @Transactional
    public void remover(Long id) {
        Propriedade propriedade = obterEntidadeDoUsuario(id);
        propriedadeRepository.delete(propriedade);
    }

    /** Aceita só uma foto sugerida pelo sistema ou uma imagem JPEG, PNG ou WebP enviada pelo produtor. */
    static String validarFoto(String foto) {
        if (foto == null || foto.isBlank()) return null;
        if (FOTO_SUGERIDA.matcher(foto).matches()) return foto;
        int virgula = foto.indexOf(",");
        if (virgula > 0 && FOTO_ENVIADA.matcher(foto.substring(0, virgula + 1)).matches()) {
            try {
                Base64.getDecoder().decode(foto.substring(virgula + 1));
                return foto;
            } catch (IllegalArgumentException ignorada) {
                // segue para a mensagem abaixo
            }
        }
        throw new RegraNegocioException("Não foi possível usar essa foto. Envie uma imagem JPG ou PNG.");
    }

    public Propriedade obterEntidadeDoUsuario(Long id) {
        Long usuarioId = usuarioService.getUsuarioAutenticado().getId();
        return propriedadeRepository.findById(id)
                .filter(propriedade -> propriedade.getUsuario().getId().equals(usuarioId))
                .orElseThrow(() -> new RecursoNaoEncontradoException("Propriedade não encontrada."));
    }

    public PropriedadeResponse toResponse(Propriedade propriedade) {
        RegiaoAgricola regiaoAgricola = municipioRegiaoAgricolaService.obterRegiaoAtivaDoMunicipio(propriedade.getMunicipio().getId());
        return new PropriedadeResponse(
                propriedade.getId(),
                propriedade.getUsuario().getId(),
                propriedade.getMunicipio().getId(),
                propriedade.getMunicipio().getNome(),
                regiaoAgricola.getId(),
                regiaoAgricola.getNome(),
                propriedade.getNome(),
                propriedade.getLocalizacao(),
                propriedade.getAreaTotal(),
                propriedade.getAreaCultivavel(),
                propriedade.getAltitude(),
                propriedade.getDeclividade(),
                propriedade.getObservacoes(),
                propriedade.getFoto(),
                propriedade.getDataCriacao(),
                propriedade.getDataAtualizacao()
        );
    }

    private PropriedadeComTalhoesResponseDTO toResponseComTalhoes(Propriedade propriedade, List<Talhao> talhoes) {
        RegiaoAgricola regiaoAgricola = municipioRegiaoAgricolaService.obterRegiaoAtivaDoMunicipio(propriedade.getMunicipio().getId());
        return new PropriedadeComTalhoesResponseDTO(
                propriedade.getId(),
                propriedade.getUsuario().getId(),
                propriedade.getMunicipio().getId(),
                propriedade.getMunicipio().getNome(),
                regiaoAgricola.getId(),
                regiaoAgricola.getNome(),
                propriedade.getNome(),
                propriedade.getLocalizacao(),
                propriedade.getAreaTotal(),
                propriedade.getAreaCultivavel(),
                propriedade.getAltitude(),
                propriedade.getDeclividade(),
                propriedade.getObservacoes(),
                propriedade.getFoto(),
                talhoes.stream().map(this::toTalhaoResumo).toList()
        );
    }

    private TalhaoResumoResponseDTO toTalhaoResumo(Talhao talhao) {
        List<TalhaoResumoResponseDTO.PlantioAtual> atuais = plantiosAtuais(talhao);
        return new TalhaoResumoResponseDTO(
                talhao.getId(),
                talhao.getNome(),
                talhao.getArea(),
                talhao.getTipoSolo() != null ? talhao.getTipoSolo().getId() : null,
                talhao.getTipoSolo() != null ? talhao.getTipoSolo().getNome() : null,
                talhao.getTipoIrrigacao() != null ? talhao.getTipoIrrigacao().getId() : null,
                talhao.getTipoIrrigacao() != null ? talhao.getTipoIrrigacao().getNome() : null,
                atuais.isEmpty() ? null : atuais.getFirst().culturaNome(),
                atuais,
                talhao.getObservacoes()
        );
    }

    /** Plantios ainda não encerrados, do mais recente para o mais antigo. */
    private List<TalhaoResumoResponseDTO.PlantioAtual> plantiosAtuais(Talhao talhao) {
        return plantioRepository.findByTalhaoIdOrderByDataInicioDesc(talhao.getId())
                .stream()
                .filter(plantio -> !plantio.getStatus().isEncerrado())
                .map(plantio -> new TalhaoResumoResponseDTO.PlantioAtual(plantio.getId(), plantio.getCultura().getNome()))
                .toList();
    }
}
