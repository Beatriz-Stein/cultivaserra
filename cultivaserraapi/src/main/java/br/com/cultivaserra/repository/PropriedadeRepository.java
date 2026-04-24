package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.Propriedade;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PropriedadeRepository extends JpaRepository<Propriedade, Long> {

    List<Propriedade> findByUsuarioId(Long usuarioId);
}
