package com.intermodular.vulnfollowup.entity;

/**
 * Tipo de comentario. Coincide con el CHECK de comments en schema.sql.
 * COMMENT = nota de seguimiento · EVIDENCE = prueba de remediación.
 */
public enum CommentType {
    COMMENT,
    EVIDENCE
}
