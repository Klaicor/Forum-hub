package br.com.alura.forum_hub.dto;

import br.com.alura.forum_hub.model.Categoria;
import br.com.alura.forum_hub.model.Status;
import com.fasterxml.jackson.annotation.JsonFormat;

import java.time.LocalDateTime;

public record DadoDetalheDTO(Long id,
                          String titulo,
                          String mensagem,
                          Status status,
                          String autor,
                          String curso,
                          Categoria categoria,
                          @JsonFormat(pattern = "dd-MM-yyyy")
                          LocalDateTime dataCriacao)
{ }
