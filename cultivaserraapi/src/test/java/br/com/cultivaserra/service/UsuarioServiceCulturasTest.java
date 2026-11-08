package br.com.cultivaserra.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import br.com.cultivaserra.entity.Cultura;
import br.com.cultivaserra.entity.Usuario;
import br.com.cultivaserra.repository.CulturaRepository;
import br.com.cultivaserra.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceCulturasTest {

    @Mock
    private UsuarioRepository usuarioRepository;
    @Mock
    private UsuarioMapper usuarioMapper;
    @Mock
    private CulturaRepository culturaRepository;
    @InjectMocks
    private UsuarioService service;

    @BeforeEach
    void logado() {
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("ana@sitio.com", null, List.of()));
        when(usuarioRepository.findByEmail("ana@sitio.com")).thenReturn(Optional.of(Usuario.builder().id(7L).email("ana@sitio.com").build()));
    }

    @AfterEach
    void sair() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void salvaSoAsCulturasQueExistemESubstituiALista() {
        // 99 não existe: é ignorado. A lista anterior é apagada antes de gravar a nova.
        when(culturaRepository.findAllById(List.of(1L, 3L, 99L)))
                .thenReturn(List.of(Cultura.builder().id(1L).build(), Cultura.builder().id(3L).build()));
        when(culturaRepository.idsDasCulturasDoUsuario(7L)).thenReturn(List.of(1L, 3L));

        assertThat(service.salvarCulturasQuePlanto(List.of(1L, 3L, 99L))).containsExactly(1L, 3L);

        verify(culturaRepository).apagarCulturasDoUsuario(7L);
        verify(culturaRepository).adicionarCulturaDoUsuario(7L, 1L);
        verify(culturaRepository).adicionarCulturaDoUsuario(7L, 3L);
        verify(culturaRepository, never()).adicionarCulturaDoUsuario(7L, 99L);
    }

    @Test
    void listaVaziaLimpaAsCulturas() {
        when(culturaRepository.idsDasCulturasDoUsuario(7L)).thenReturn(List.of());

        assertThat(service.salvarCulturasQuePlanto(List.of())).isEmpty();

        verify(culturaRepository).apagarCulturasDoUsuario(7L);
        verify(culturaRepository, never()).adicionarCulturaDoUsuario(anyLong(), anyLong());
    }
}
