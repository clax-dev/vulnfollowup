package com.intermodular.vulnfollowup.service;

import com.intermodular.vulnfollowup.dto.importer.ImportError;
import com.intermodular.vulnfollowup.dto.importer.ImportItem;
import com.intermodular.vulnfollowup.dto.vulnerability.VulnerabilityCreateRequest;
import com.intermodular.vulnfollowup.entity.Asset;
import com.intermodular.vulnfollowup.entity.AssetStatus;
import com.intermodular.vulnfollowup.exception.ImportValidationException;
import com.intermodular.vulnfollowup.repository.AssetRepository;
import com.intermodular.vulnfollowup.repository.VulnerabilityRepository;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

// La importación en sí, dentro de UNA sola transacción: o se guardan todas o ninguna.
//
// Va en su propio servicio (y no dentro de JsonImportService) porque Spring aplica @Transactional
// a través de un proxy: una llamada desde la misma clase (this.metodo()) no pasa por el proxy
// y la transacción no se abriría (ver docs/DEFENSA.md).
@Service
public class ImportTransactionService {

    private final VulnerabilityService vulnerabilityService;
    private final VulnerabilityRepository vulnerabilityRepository;
    private final AssetRepository assetRepository;
    private final Validator validator;

    public ImportTransactionService(VulnerabilityService vulnerabilityService,
                                    VulnerabilityRepository vulnerabilityRepository,
                                    AssetRepository assetRepository,
                                    Validator validator) {
        this.vulnerabilityService = vulnerabilityService;
        this.vulnerabilityRepository = vulnerabilityRepository;
        this.assetRepository = assetRepository;
        this.validator = validator;
    }

    // Devuelve cuántas se han guardado. Si hay cualquier error lanza ImportValidationException
    // (RuntimeException) y Spring deshace TODO lo guardado en esta transacción.
    @Transactional
    public int importAll(List<ImportItem> items) {
        Map<String, Asset> assetsByName = assetRepository.findAll().stream()
                .collect(Collectors.toMap(Asset::getName, Function.identity(), (a, b) -> a));

        // 1. Validar TODO antes de guardar nada, para devolver un informe con todos los errores a la vez
        //    (y no solo el primero).
        List<ImportError> errors = validate(items, assetsByName);
        if (!errors.isEmpty()) {
            throw new ImportValidationException(errors);
        }

        // 2. Guardar reutilizando el alta normal (mismas reglas que POST /api/vulnerabilities).
        //    create() es @Transactional y se une a ESTA transacción: si una falla (por ejemplo, otro usuario
        //    acaba de dar de alta el mismo identificador), se deshacen también las anteriores.
        int position = 0;
        for (ImportItem item : items) {
            position++;
            try {
                vulnerabilityService.create(toCreateRequest(item, assetsByName));
            } catch (RuntimeException e) {
                throw new ImportValidationException(List.of(new ImportError(position, item.identifier(), e.getMessage())));
            }
        }
        return items.size();
    }

    private List<ImportError> validate(List<ImportItem> items, Map<String, Asset> assetsByName) {
        List<ImportError> errors = new ArrayList<>();
        Set<String> seenInFile = new HashSet<>();
        int position = 0;

        for (ImportItem item : items) {
            position++;
            if (item == null) {
                errors.add(new ImportError(position, null, "Elemento vacío"));
                continue;
            }
            String id = item.identifier();

            // Reglas de los campos (@NotBlank, @Size, rango de la puntuación CVSS...), las mismas que la API
            for (ConstraintViolation<ImportItem> violation : validator.validate(item)) {
                errors.add(new ImportError(position, id, violation.getPropertyPath() + ": " + violation.getMessage()));
            }

            if (id != null && !id.isBlank()) {
                if (!seenInFile.add(id)) {
                    errors.add(new ImportError(position, id, "El identificador está repetido dentro del fichero"));
                } else if (vulnerabilityRepository.existsByIdentifier(id)) {
                    errors.add(new ImportError(position, id, "Ya existe una vulnerabilidad con este identificador"));
                }
            }

            if (item.cvss() != null && item.cvss().cvssVersion() != null && item.cvss().vector() != null
                    && !item.cvss().vector().startsWith("CVSS:" + item.cvss().cvssVersion() + "/")) {
                errors.add(new ImportError(position, id,
                        "El vector no corresponde a la versión " + item.cvss().cvssVersion() + " de CVSS"));
            }

            for (String assetName : item.assets() == null ? List.<String>of() : item.assets()) {
                Asset asset = assetsByName.get(assetName);
                if (asset == null) {
                    errors.add(new ImportError(position, id, "El activo '" + assetName + "' no existe"));
                } else if (asset.getStatus() == AssetStatus.INACTIVE) {
                    errors.add(new ImportError(position, id,
                            "El activo '" + assetName + "' está desactivado y no se le pueden asociar vulnerabilidades"));
                }
            }
        }
        return errors;
    }

    private VulnerabilityCreateRequest toCreateRequest(ImportItem item, Map<String, Asset> assetsByName) {
        Set<Long> assetIds = new LinkedHashSet<>();
        if (item.assets() != null) {
            item.assets().forEach(name -> assetIds.add(assetsByName.get(name).getId()));
        }
        return new VulnerabilityCreateRequest(item.identifier(), item.title(), item.description(),
                item.references(), null, item.targetDate(), assetIds, item.cvss());
    }
}
