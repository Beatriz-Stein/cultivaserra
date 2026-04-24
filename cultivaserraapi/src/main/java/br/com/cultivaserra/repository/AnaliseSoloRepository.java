package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.AnaliseSolo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnaliseSoloRepository extends JpaRepository<AnaliseSolo, Long> {

    List<AnaliseSolo> findByTalhaoIdOrderByDataAnaliseDesc(Long talhaoId);
}
