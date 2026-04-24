package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.ParametroRegional;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParametroRegionalRepository extends JpaRepository<ParametroRegional, Long> {

    List<ParametroRegional> findByRegiaoAgricolaId(Long regiaoAgricolaId);
}
