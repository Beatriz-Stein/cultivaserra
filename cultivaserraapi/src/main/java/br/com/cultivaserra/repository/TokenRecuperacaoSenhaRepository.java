package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.TokenRecuperacaoSenha;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TokenRecuperacaoSenhaRepository extends JpaRepository<TokenRecuperacaoSenha, Long> {

    Optional<TokenRecuperacaoSenha> findByTokenHash(String tokenHash);

    boolean existsByUsuarioIdAndCriadoEmAfter(Long usuarioId, LocalDateTime momento);

    void deleteByUsuarioId(Long usuarioId);
}
