package br.com.cultivaserra.repository;

import br.com.cultivaserra.entity.RecomendacaoRotacao;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecomendacaoRotacaoRepository extends JpaRepository<RecomendacaoRotacao, Long> {

    List<RecomendacaoRotacao> findByUsuarioIdOrderByDataGeracaoDesc(Long usuarioId);
}
