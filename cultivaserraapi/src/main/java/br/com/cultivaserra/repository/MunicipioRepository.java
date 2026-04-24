package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.Municipio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MunicipioRepository extends JpaRepository<Municipio, Long> {

    List<Municipio> findByRegiaoAgricolaId(Long regiaoAgricolaId);
}
