package com.intermodular.vulnfollowup.service;

import com.intermodular.vulnfollowup.dto.comment.CommentRequest;
import com.intermodular.vulnfollowup.dto.comment.CommentResponse;
import com.intermodular.vulnfollowup.entity.AppUser;
import com.intermodular.vulnfollowup.entity.Comment;
import com.intermodular.vulnfollowup.entity.Vulnerability;
import com.intermodular.vulnfollowup.exception.ResourceNotFoundException;
import com.intermodular.vulnfollowup.repository.AppUserRepository;
import com.intermodular.vulnfollowup.repository.CommentRepository;
import com.intermodular.vulnfollowup.repository.VulnerabilityRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// Comentarios y evidencias de una vulnerabilidad.
// Solo se crean y se consultan: no se editan, no se borran y no se ocultan,
// porque son la documentación de cómo se resolvió cada vulnerabilidad.
@Service
public class CommentService {

    private final CommentRepository commentRepository;
    private final VulnerabilityRepository vulnerabilityRepository;
    private final AppUserRepository appUserRepository;

    public CommentService(CommentRepository commentRepository,
                          VulnerabilityRepository vulnerabilityRepository,
                          AppUserRepository appUserRepository) {
        this.commentRepository = commentRepository;
        this.vulnerabilityRepository = vulnerabilityRepository;
        this.appUserRepository = appUserRepository;
    }

    // Comentarios de una vulnerabilidad, del más antiguo al más nuevo.
    // Si la vulnerabilidad no existe, 404 (igual que en el resto de la API). Si existe pero no tiene comentarios, lista vacía.
    @Transactional(readOnly = true)
    public List<CommentResponse> findByVulnerability(Long vulnerabilityId) {
        if (!vulnerabilityRepository.existsById(vulnerabilityId)) {
            throw new ResourceNotFoundException("Vulnerabilidad", vulnerabilityId);
        }

        return commentRepository.findByVulnerabilityIdOrderByCreatedAtAsc(vulnerabilityId).stream()
                .map(CommentResponse::from)
                .toList();
    }

    // Añade un comentario o evidencia a una vulnerabilidad.
    // El autor no lo manda el cliente: el controller pasa el username del usuario autenticado.
    // Así el service no depende de cómo se haga el login, y nadie puede comentar en nombre de otro.
    @Transactional
    public CommentResponse create(Long vulnerabilityId, CommentRequest request, String username) {
        Vulnerability vulnerability = vulnerabilityRepository.findById(vulnerabilityId)
                .orElseThrow(() -> new ResourceNotFoundException("Vulnerabilidad", vulnerabilityId));

        // Si ha pasado el login, el usuario existe. Si no aparece, es un fallo nuestro y no del cliente.
        AppUser author = appUserRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalStateException("El usuario autenticado no existe en la BD"));

        Comment comment = new Comment(vulnerability, author, request.text(), request.type());

        return CommentResponse.from(commentRepository.save(comment));
    }
}
