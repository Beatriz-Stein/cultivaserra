package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.Plantio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlantioRepository extends JpaRepository<Plantio, Long> {

    List<Plantio> findByTalhaoIdOrderByDataInicioDesc(Long talhaoId);

    List<Plantio> findByTalhaoPropriedadeUsuarioIdOrderByDataInicioDesc(Long usuarioId);
}
