package com.intermodular.vulnfollowup.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

// DAO con JDBC (JdbcTemplate) para dejar constancia de cada importación en audit_logs.
//
// Por qué JDBC y no JPA aquí: es un INSERT simple, sin entidad que cargar ni relaciones que gestionar.
// Y, sobre todo, se llama FUERA de la transacción de la importación (desde el hilo trabajador,
// después de que esta haya terminado). Así el registro se guarda aunque la importación haya hecho rollback:
// queda constancia de quién intentó importar y por qué falló.
@Repository
public class ImportAuditDao {

    private final JdbcTemplate jdbcTemplate;

    public ImportAuditDao(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // registro = número de vulnerabilidades guardadas (0 si se deshizo todo).
    public void record(String username, int imported, String summary) {
        jdbcTemplate.update("""
                INSERT INTO audit_logs (usuario, entidad, registro, campo, valor_antiguo, valor_nuevo)
                SELECT id, 'ImportacionJSON', ?, 'resultado', NULL, ?
                FROM users WHERE usuario = ?
                """, imported, summary, username);
    }
}
