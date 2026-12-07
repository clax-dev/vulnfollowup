package com.intermodular.vulnfollowup.repository;

import com.intermodular.vulnfollowup.entity.Comment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {

    // Comentarios de una vulnerabilidad, del más antiguo al más nuevo.
    // No hace falta traer el autor: la respuesta solo usa su id, y ese ya viene en el comentario.
    List<Comment> findByVulnerabilityIdOrderByCreatedAtAsc(Long vulnerabilityId);
}
