package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.Cultura;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CulturaRepository extends JpaRepository<Cultura, Long> {

    /** Culturas que o usuário marcou como "planto ou consigo plantar" (tabela usuario_culturas). */
    @Query(value = "SELECT cultura_id FROM usuario_culturas WHERE usuario_id = :usuarioId ORDER BY cultura_id", nativeQuery = true)
    List<Long> idsDasCulturasDoUsuario(@Param("usuarioId") Long usuarioId);

    @Modifying
    @Query(value = "DELETE FROM usuario_culturas WHERE usuario_id = :usuarioId", nativeQuery = true)
    void apagarCulturasDoUsuario(@Param("usuarioId") Long usuarioId);

    @Modifying
    @Query(value = "INSERT INTO usuario_culturas (usuario_id, cultura_id) VALUES (:usuarioId, :culturaId)", nativeQuery = true)
    void adicionarCulturaDoUsuario(@Param("usuarioId") Long usuarioId, @Param("culturaId") Long culturaId);
}
