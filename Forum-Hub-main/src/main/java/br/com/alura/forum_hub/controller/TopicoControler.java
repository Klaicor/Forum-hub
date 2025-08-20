package br.com.alura.forum_hub.controller;

import br.com.alura.forum_hub.dto.DadoAtualizacao;
import br.com.alura.forum_hub.dto.DadoAtualizacaoDTO;
import br.com.alura.forum_hub.dto.DadoCadastradoDTO;
import br.com.alura.forum_hub.dto.DadoDetalheDTO;
import br.com.alura.forum_hub.dto.DadoListarDTO;
import br.com.alura.forum_hub.model.Usuario;
import br.com.alura.forum_hub.repository.TopicoRepository;
import br.com.alura.forum_hub.service.TopicoService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriComponentsBuilder;

import java.awt.print.Pageable;
import java.nio.file.AccessDeniedException;

@RestController
@RequestMapping("/topicos")
@SecurityRequirement(name = "bearer-key")
public class TopicoControler {
    @Autowired
    private TopicoService service;

    @Autowired
    private TopicoRepository topicoRepository;

    public ResponseEntity<?> cadastrarTopico(@Valid @RequestBody DadoCadastradoDTO dado, UriComponentsBuilder uriBuilder) {
        var topico = service.cadastrar(dado);
        var uri = uriBuilder.path("/topicos/{id}").buildAndExpand(topico.getClass()).toUri();
        ResponseEntity<DadoDetalheDTO> body = ResponseEntity.created(uri).body(new DadoDetalheDTO(topico));
        return body;
    }

    @GetMapping
    public ResponseEntity<Page<DadoListarDTO>> listarTopicos(@ParameterObject @PageableDefault(size = 10, sort = {"dataCriacao"}) Pageable page) {
        var topicos = topicoRepository.findAll(page).map(DadoListarDTO::new);
        return ResponseEntity.ok(topicos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DadoDetalheDTO> detalhar(@PathVariable Long id) {
        var topico = topicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tópico não encontrado"));

        return ResponseEntity.ok(new DadoDetalheDTO(topico));
    }

    @PutMapping("/{id}")
    public ResponseEntity<DadoDetalheDTO> atualizar(
            @PathVariable Long id,
            @RequestBody @Valid DadoAtualizacaoDTO dados
    ) {
        var atualizado = service.atualizar(id, dados);
        return ResponseEntity.ok(new DadoDetalheDTO(atualizado));
    }

    @Transactional
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var autor = (Usuario) authentication.getPrincipal();

        var topico = topicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tópico não encontrado"));

        if (!topico.getUsario().getId().equals(autor.getId())) {
            throw new AccessDeniedException("Usuário não possui permissão para excluir este tópico.");
        }

        topicoRepository.delete(topico);
        return ResponseEntity.noContent().build();
    }

}
