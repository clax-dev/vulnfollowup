package com.intermodular.vulnfollowup.controller;

import com.intermodular.vulnfollowup.dto.importer.ImportItem;
import com.intermodular.vulnfollowup.dto.importer.ImportJobResponse;
import com.intermodular.vulnfollowup.service.JsonImportService;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

// Importación masiva de vulnerabilidades desde un fichero JSON (CU4).
// Importar: ADMIN y ANALYST. Consultar el estado: todos los roles (reglas en SecurityConfig).
@RestController
@RequestMapping("/api/imports")
public class ImportController {

    private final JsonImportService jsonImportService;

    public ImportController(JsonImportService jsonImportService) {
        this.jsonImportService = jsonImportService;
    }

    // El cuerpo es el contenido del fichero (una lista JSON). Con curl:
    // curl -k -H "Authorization: Bearer <token>" -H "Content-Type: application/json"
    //      --data-binary @data/vulnerabilidades.json https://localhost:8443/api/imports/vulnerabilities
    // 202 Accepted: aceptada, pero se procesa en segundo plano. La cabecera Location dice dónde consultar el resultado.
    @PostMapping(value = "/vulnerabilities", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<ImportJobResponse> importVulnerabilities(@RequestBody List<ImportItem> items,
                                                                   Authentication authentication) {
        ImportJobResponse job = jsonImportService.start(items, authentication.getName());
        return ResponseEntity.accepted()
                .location(URI.create("/api/imports/" + job.jobId()))
                .body(job);
    }

    // Estado e informe: PENDING / RUNNING / COMPLETED / FAILED, con la lista de errores si falló.
    @GetMapping("/{jobId}")
    public ImportJobResponse status(@PathVariable UUID jobId) {
        return jsonImportService.status(jobId);
    }
}
