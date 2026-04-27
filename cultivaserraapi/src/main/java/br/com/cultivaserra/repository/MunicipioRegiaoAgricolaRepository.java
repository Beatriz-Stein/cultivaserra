package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.MunicipioRegiaoAgricola;
import br.com.cultivaserra.entity.MunicipioRegiaoAgricolaId;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MunicipioRegiaoAgricolaRepository extends JpaRepository<MunicipioRegiaoAgricola, MunicipioRegiaoAgricolaId> {

    @Query("""
            SELECT mra
            FROM MunicipioRegiaoAgricola mra
            WHERE mra.municipio.id = :municipioId
            AND mra.ativo = true
            """)
    List<MunicipioRegiaoAgricola> findByMunicipioIdAndAtivoTrue(@Param("municipioId") Long municipioId);

    @Query("""
            SELECT mra
            FROM MunicipioRegiaoAgricola mra
            WHERE mra.regiaoAgricola.id = :regiaoAgricolaId
            AND mra.ativo = true
            """)
    List<MunicipioRegiaoAgricola> findByRegiaoAgricolaIdAndAtivoTrue(@Param("regiaoAgricolaId") Long regiaoAgricolaId);

    @Query("""
            SELECT COUNT(mra) > 0
            FROM MunicipioRegiaoAgricola mra
            WHERE mra.municipio.id = :municipioId
            AND mra.regiaoAgricola.id = :regiaoAgricolaId
            """)
    boolean existsByMunicipioIdAndRegiaoAgricolaId(
            @Param("municipioId") Long municipioId,
            @Param("regiaoAgricolaId") Long regiaoAgricolaId);

    Optional<MunicipioRegiaoAgricola> findFirstByMunicipio_IdAndAtivoTrue(Long municipioId);

    Optional<MunicipioRegiaoAgricola> findByMunicipio_IdAndRegiaoAgricola_Id(Long municipioId, Long regiaoAgricolaId);
}
