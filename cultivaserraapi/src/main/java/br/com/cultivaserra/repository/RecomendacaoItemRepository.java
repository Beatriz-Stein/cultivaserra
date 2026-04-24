package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.RecomendacaoItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecomendacaoItemRepository extends JpaRepository<RecomendacaoItem, Long> {
}
