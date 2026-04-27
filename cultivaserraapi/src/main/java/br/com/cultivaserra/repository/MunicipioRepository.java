package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.Municipio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MunicipioRepository extends JpaRepository<Municipio, Long> {

    @Query("""
            SELECT m
            FROM Municipio m
            JOIN MunicipioRegiaoAgricola mra ON mra.municipio = m
            WHERE mra.regiaoAgricola.id = :regiaoAgricolaId
            AND mra.ativo = true
            """)
    List<Municipio> findByRegiaoAgricolaId(@Param("regiaoAgricolaId") Long regiaoAgricolaId);
}
