package com.intermodular.vulnfollowup.dto.comment;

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
}
