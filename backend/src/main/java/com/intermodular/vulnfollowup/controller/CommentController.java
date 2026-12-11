package com.intermodular.vulnfollowup.controller;

import com.intermodular.vulnfollowup.dto.comment.CommentRequest;
import com.intermodular.vulnfollowup.dto.comment.CommentResponse;
import com.intermodular.vulnfollowup.service.CommentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Comentarios y evidencias de una vulnerabilidad. La ruta cuelga de la vulnerabilidad porque
// un comentario no existe sin ella. Consultan todos los roles; comentar ADMIN y ANALYST.
@RestController
@RequestMapping("/api/vulnerabilities/{vulnerabilityId}/comments")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping
    public List<CommentResponse> findByVulnerability(@PathVariable Long vulnerabilityId) {
        return commentService.findByVulnerability(vulnerabilityId);
    }

    // El autor es quien ha hecho login (sale del token), no algo que mande el cliente.
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(@PathVariable Long vulnerabilityId,
                                  @Valid @RequestBody CommentRequest request,
                                  Authentication authentication) {
        return commentService.create(vulnerabilityId, request, authentication.getName());
    }
}
