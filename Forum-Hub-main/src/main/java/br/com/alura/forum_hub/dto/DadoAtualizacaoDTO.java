package br.com.alura.forum_hub.dto;

import br.com.alura.forum_hub.model.Status;

public record DadoAtualizacaoDTO(Long id,
                                 String titulo,
                                 String mensagem,
                                 Status status,
                                 String curso) {
}
