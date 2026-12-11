package com.intermodular.vulnfollowup.exception;

// Se lanza cuando se pide algo que no existe (un proveedor, un activo, una vulnerabilidad...).
// Los services solo la lanzan; más adelante un manejador global la convertirá en un 404 para toda la API.
public class ResourceNotFoundException extends RuntimeException {

    // Ejemplo: new ResourceNotFoundException("Proveedor", 7) -> "Proveedor con id 7 no encontrado"
    public ResourceNotFoundException(String resource, Long id) {
        super(resource + " con id " + id + " no encontrado");
    }

    // Para recursos que no se identifican con un id numérico (por ejemplo, una importación, con UUID)
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
