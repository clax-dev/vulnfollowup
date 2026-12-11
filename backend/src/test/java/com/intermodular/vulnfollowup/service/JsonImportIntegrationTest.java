package com.intermodular.vulnfollowup.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.client.RestClient;

// Prueba de punta a punta del importador (CU4), con el servidor arrancado de verdad:
// login con JWT → POST del fichero → 202 → consulta del estado hasta que el hilo trabajador termina.
// Usa los ficheros de ejemplo de data/.
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class JsonImportIntegrationTest {

    private static final Path VALID_FILE = Path.of("../data/vulnerabilidades.json");
    private static final Path INVALID_FILE = Path.of("../data/vulnerabilidades-con-errores.json");
    private static final Pattern IDENTIFIER = Pattern.compile("\"identifier\"\\s*:\\s*\"([^\"]+)\"");

    @Value("${local.server.port}")
    private int port;

    @Autowired
    private JdbcTemplate jdbc;

    private RestClient api;

    @BeforeEach
    void setUp() throws IOException {
        api = RestClient.create("http://localhost:" + port + "/api");
        deleteImported(); // por si una ejecución anterior dejó datos
    }

    @AfterEach
    void cleanUp() throws IOException {
        deleteImported();
    }

    @Test
    void ficheroCorrectoSeImportaEntero() throws Exception {
        String token = login("analyst", "Analyst2026!");
        List<String> ids = identifiersIn(VALID_FILE);
        assertThat(ids).hasSizeGreaterThanOrEqualTo(20);

        ResponseEntity<Map> accepted = startImport(token, VALID_FILE);
        assertThat(accepted.getStatusCode().value()).isEqualTo(202); // aceptada, se procesa en segundo plano
        assertThat(accepted.getHeaders().getLocation()).isNotNull();

        Map<?, ?> job = waitUntilFinished(token, (String) accepted.getBody().get("jobId"));
        assertThat(job.get("status")).isEqualTo("COMPLETED");
        assertThat(job.get("imported")).isEqualTo(ids.size());
        assertThat(countInDatabase(ids)).isEqualTo(ids.size());
    }

    @Test
    void ficheroConErroresNoGuardaNadaYDevuelveElInforme() throws Exception {
        String token = login("analyst", "Analyst2026!");

        ResponseEntity<Map> accepted = startImport(token, INVALID_FILE);
        Map<?, ?> job = waitUntilFinished(token, (String) accepted.getBody().get("jobId"));

        assertThat(job.get("status")).isEqualTo("FAILED");
        assertThat((List<?>) job.get("errors")).hasSizeGreaterThanOrEqualTo(6); // un error por cada fallo del fichero
        // Rollback completo: ni siquiera la vulnerabilidad correcta del fichero se ha guardado.
        assertThat(countInDatabase(List.of("VF-2026-201"))).isZero();
    }

    @Test
    void unViewerNoPuedeImportar() throws Exception {
        String token = login("viewer", "Viewer2026!");
        HttpStatusCode status = api.post().uri("/imports/vulnerabilities")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Files.readString(VALID_FILE))
                .retrieve()
                .onStatus(s -> true, (request, response) -> { }) // no lanzar excepción con 4xx: queremos ver el código
                .toBodilessEntity()
                .getStatusCode();
        assertThat(status.value()).isEqualTo(403);
    }

    private String login(String username, String password) {
        Map<?, ?> response = api.post().uri("/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of("username", username, "password", password))
                .retrieve()
                .body(Map.class);
        return (String) response.get("token");
    }

    private ResponseEntity<Map> startImport(String token, Path file) throws IOException {
        return api.post().uri("/imports/vulnerabilities")
                .header("Authorization", "Bearer " + token)
                .contentType(MediaType.APPLICATION_JSON)
                .body(Files.readString(file))
                .retrieve()
                .toEntity(Map.class);
    }

    // Consulta el estado cada 200 ms hasta que el hilo trabajador termina (máximo 20 s).
    private Map<?, ?> waitUntilFinished(String token, String jobId) throws InterruptedException {
        for (int i = 0; i < 100; i++) {
            Map<?, ?> job = api.get().uri("/imports/{id}", jobId)
                    .header("Authorization", "Bearer " + token)
                    .retrieve()
                    .body(Map.class);
            Object status = job.get("status");
            if ("COMPLETED".equals(status) || "FAILED".equals(status)) {
                return job;
            }
            Thread.sleep(200);
        }
        throw new AssertionError("La importación " + jobId + " no terminó en 20 segundos");
    }

    private int countInDatabase(List<String> identifiers) {
        int total = 0;
        for (String id : identifiers) {
            Integer count = jdbc.queryForObject(
                    "SELECT count(*) FROM vulnerabilities WHERE identificador = ?", Integer.class, id);
            total += count == null ? 0 : count;
        }
        return total;
    }

    private void deleteImported() throws IOException {
        for (Path file : List.of(VALID_FILE, INVALID_FILE)) {
            for (String id : identifiersIn(file)) {
                // CVE-2021-44228 está en el fichero de errores como duplicado a propósito: es de los datos de demostración
                if (!id.startsWith("CVE-2021-44228")) {
                    jdbc.update("DELETE FROM vulnerabilities WHERE identificador = ?", id);
                }
            }
        }
    }

    private static List<String> identifiersIn(Path file) throws IOException {
        Matcher matcher = IDENTIFIER.matcher(Files.readString(file));
        java.util.ArrayList<String> ids = new java.util.ArrayList<>();
        while (matcher.find()) {
            ids.add(matcher.group(1));
        }
        return ids;
    }
}
