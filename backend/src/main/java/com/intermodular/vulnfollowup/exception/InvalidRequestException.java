package com.intermodular.vulnfollowup.exception;

// Se lanza cuando la petición trae un dato que no tiene sentido, aunque tenga el formato correcto.
// Ejemplos: un responsable que no existe, o un rango CVSS con el mínimo mayor que el máximo.
// Más adelante el manejador global la convertirá en un 400.
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
