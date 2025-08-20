package br.com.alura.forum_hub.service;

import br.com.alura.forum_hub.dto.DadoAtualizacaoDTO;
import br.com.alura.forum_hub.dto.DadoCadastradoDTO;
import br.com.alura.forum_hub.model.Status;
import br.com.alura.forum_hub.model.Topico;
import br.com.alura.forum_hub.model.Usuario;
import br.com.alura.forum_hub.repository.CursoRepository;
import br.com.alura.forum_hub.repository.TopicoRepository;
import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.nio.file.AccessDeniedException;

@Service
public class TopicoService {
    @Autowired
    private TopicoRepository topicoRepository;

    @Autowired
    private CursoRepository cursoRepository;

    public Object cadastrar(@Valid DadoCadastradoDTO dado) {
        // 1. Pega o usuário logado
        var verificado = SecurityContextHolder.getContext().getAuthentication();
        Usuario autor = (Usuario) verificado.getPrincipal();

        // 2. Verifica se já existe um tópico igual
        boolean topicoExiste = topicoRepository.existsByTituloAndMensagem(dado.titulo(), dado.mensagem());
        if (topicoExiste) {
            throw new RuntimeException("Tópico já existente com mesmo título e mensagem");
        }

        // 3. Busca o curso pelo nome
        var curso = cursoRepository.findByNome((dado.curso().getNome())
                .orElseThrow(() -> new RuntimeException("Curso não encontrado!"));

        // 4. Cria novo tópico
        var topico = new Topico();
        topico.setTitulo(dado.titulo());
        topico.setMensagem(dado.mensagem());
        topico.setStatus(Status.NAO_RESOLVIDO); // enum
        topico.setCurso(curso);
        topico.setAutor(autor);

        // 5. Salva e retorna
        return topicoRepository.save(topico);
    }

    @Transactional
    public Topico atualizar(Long id, DadoAtualizacaoDTO dados) {
        var authentication = SecurityContextHolder.getContext().getAuthentication();
        var usuarioAutenticado = (Usuario) authentication.getPrincipal();

        var topico = topicoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Tópico não encontrado."));

        if (!topico.getUsario().getId().equals(usuarioAutenticado.getId())) {
            throw new AccessDeniedException("Usuário não possui permissão para atualizar este tópico.");
        }

        if (dados.curso() != null) {
            var curso = cursoRepository.findByNome(dados.curso())
                    .orElseThrow(() -> new EntityNotFoundException("Curso não encontrado."));
            topico.setCurso(curso);
        }

        if (dados.titulo() != null) {
            topico.setTitulo(dados.titulo());
        }

        if (dados.mensagem() != null) {
            topico.setMensagem(dados.mensagem());
        }

        if (dados.status() != null) {
            topico.setStatus(dados.status());
        }

        return topico;
    }

}
