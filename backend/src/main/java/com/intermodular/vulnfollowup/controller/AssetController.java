package com.intermodular.vulnfollowup.controller;

import com.intermodular.vulnfollowup.dto.asset.AssetRequest;
import com.intermodular.vulnfollowup.dto.asset.AssetResponse;
import com.intermodular.vulnfollowup.service.AssetService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

// Activos. Consultan todos los roles; registrar, editar y desactivar ADMIN y ANALYST.
// No hay DELETE: los activos se desactivan para no perder a qué vulnerabilidades afectaban (D-008).
@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetService assetService;

    public AssetController(AssetService assetService) {
        this.assetService = assetService;
    }

    @GetMapping
    public List<AssetResponse> findAll() {
        return assetService.findAll();
    }

    @GetMapping("/{id}")
    public AssetResponse findById(@PathVariable Long id) {
        return assetService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AssetResponse create(@Valid @RequestBody AssetRequest request) {
        return assetService.create(request);
    }

    @PutMapping("/{id}")
    public AssetResponse update(@PathVariable Long id, @Valid @RequestBody AssetRequest request) {
        return assetService.update(id, request);
    }

    // PATCH y no DELETE: el activo sigue existiendo, solo cambia su estado a INACTIVE.
    @PatchMapping("/{id}/deactivate")
    public AssetResponse deactivate(@PathVariable Long id) {
        return assetService.deactivate(id);
    }
}
