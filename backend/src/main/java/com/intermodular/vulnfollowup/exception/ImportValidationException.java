package com.intermodular.vulnfollowup.exception;

import com.intermodular.vulnfollowup.dto.importer.ImportError;
import java.util.List;

// La importación tiene errores. Es una RuntimeException a propósito: así @Transactional hace rollback
// de todo lo que se hubiera guardado (Spring solo deshace con RuntimeException por defecto).
public class ImportValidationException extends RuntimeException {

    private final List<ImportError> errors;

    public ImportValidationException(List<ImportError> errors) {
        super("La importación tiene " + errors.size() + " errores");
        this.errors = List.copyOf(errors);
    }

    public List<ImportError> getErrors() {
        return errors;
    }
}
