package com.intermodular.vulnfollowup.dto.comment;

import com.intermodular.vulnfollowup.entity.CommentType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CommentRequest(
        @NotBlank @Size(max = 500) // la columna es TEXT: el límite es una regla de la API, no de la BD
        String text,
        @NotNull
        CommentType type
) {
}
