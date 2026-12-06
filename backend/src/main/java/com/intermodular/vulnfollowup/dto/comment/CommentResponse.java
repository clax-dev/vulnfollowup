package com.intermodular.vulnfollowup.dto.comment;

import com.intermodular.vulnfollowup.entity.Comment;
import com.intermodular.vulnfollowup.entity.CommentType;

import java.time.Instant;

public record CommentResponse(
        Long id,
        String text,
        CommentType type,
        Instant createdAt,
        Long authorId,
        Long vulnerabilityId
) {

    // Pasa un comentario de la BD a la respuesta que ve el cliente.
    // Del autor y de la vulnerabilidad solo cogemos el id, así Hibernate no tiene que cargarlos enteros.
    public static CommentResponse from(Comment comment) {
        return new CommentResponse(
                comment.getId(),
                comment.getText(),
                comment.getType(),
                comment.getCreatedAt(),
                comment.getAuthor().getId(),
                comment.getVulnerability().getId());
    }
}
