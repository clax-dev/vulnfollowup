package com.intermodular.vulnfollowup.exception;

// Se lanza cuando la petición es correcta pero choca con algo que ya existe en la BD.
// Ejemplos: registrar un CVE que ya está dado de alta, o editar una vulnerabilidad que otro usuario
// ha cambiado mientras tanto (bloqueo optimista).
// Más adelante el manejador global la convertirá en un 409.
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
