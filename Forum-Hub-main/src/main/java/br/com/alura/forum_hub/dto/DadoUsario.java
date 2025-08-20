package br.com.alura.forum_hub.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record DadoUsario(@NotBlank
                         String nome,

                         @NotBlank
                         @Email
                         String email,

                         @NotBlank
                         String senha) {
}
