package br.com.alura.forum_hub.controller;

import br.com.alura.forum_hub.dto.DadoCadastradoDTO;
import br.com.alura.forum_hub.dto.DadoDetalheDTO;
import br.com.alura.forum_hub.dto.DadoUsario;
import br.com.alura.forum_hub.model.Usuario;
import br.com.alura.forum_hub.repository.PerfilRepository;
import br.com.alura.forum_hub.repository.UsuarioRepository;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

@RestController
@RequestMapping("/usuarios")
@SecurityRequirement(name = "bearer-key")
public class UsuarioController {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PerfilRepository perfilRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/cadastrar")
    @Transactional
    public ResponseEntity<DadoDetalheDTO> cadastrar(
            @RequestBody @Valid DadoUsario dado,
            UriComponentsBuilder uriBuilder) {

        // Busca perfil padrão (ex: ROLE_USER)
        var perfil = perfilRepository.findByNome("ROLE_USER")
                .orElseThrow(() -> new EntityNotFoundException("Perfil padrão não encontrado"));

        var usuario = new Usuario(dado);
        usuario.setPerfil(perfil);

        // Criptografa senha
        usuario.setSenha(passwordEncoder.encode(dado.senha()));

        usuarioRepository.save(usuario);

        var uri = uriBuilder.path("/usuarios/{id}")
                .buildAndExpand(usuario.getId())
                .toUri();

        return ResponseEntity.created(uri).body(new DadoDetalheDTO(usuario));
    }
}
