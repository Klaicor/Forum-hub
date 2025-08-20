package br.com.alura.forum_hub.dto;

import br.com.alura.forum_hub.model.Curso;
import br.com.alura.forum_hub.model.Status;
import jakarta.validation.constraints.NotBlank;

public record DadoCadastradoDTO(@NotBlank String titulo,
                             @NotBlank String mensagem,
                             Status status,
                             Curso curso) {
}
