package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.Fertilizante;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FertilizanteRepository extends JpaRepository<Fertilizante, Long> {
}
