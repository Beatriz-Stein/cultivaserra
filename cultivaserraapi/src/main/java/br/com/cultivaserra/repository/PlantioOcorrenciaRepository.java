package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.PlantioOcorrencia;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlantioOcorrenciaRepository extends JpaRepository<PlantioOcorrencia, Long> {

    List<PlantioOcorrencia> findByPlantioIdOrderByDataOcorrenciaDescIdDesc(Long plantioId);

    long countByPlantioId(Long plantioId);

    void deleteByPlantioId(Long plantioId);
}
