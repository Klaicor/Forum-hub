package br.com.alura.forum_hub.repository;

import br.com.alura.forum_hub.model.Topico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TopicoRepository extends JpaRepository<Topico, Long> {
    boolean existsByTituloAndMensagem(String titulo, String mensagem) {}

    Optional<Topico> findById(Long id);
}
