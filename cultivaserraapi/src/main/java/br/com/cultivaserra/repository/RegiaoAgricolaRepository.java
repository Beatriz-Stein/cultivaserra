package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.RegiaoAgricola;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegiaoAgricolaRepository extends JpaRepository<RegiaoAgricola, Long> {

    Optional<RegiaoAgricola> findByNomeIgnoreCase(String nome);

    List<RegiaoAgricola> findByAtivoTrueOrderByNomeAsc();
}
