package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.Talhao;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TalhaoRepository extends JpaRepository<Talhao, Long> {

    List<Talhao> findByPropriedadeId(Long propriedadeId);

    List<Talhao> findByPropriedadeIdIn(Collection<Long> propriedadeIds);
}
