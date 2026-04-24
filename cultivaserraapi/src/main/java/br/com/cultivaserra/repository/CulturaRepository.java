package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.Cultura;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CulturaRepository extends JpaRepository<Cultura, Long> {
}
