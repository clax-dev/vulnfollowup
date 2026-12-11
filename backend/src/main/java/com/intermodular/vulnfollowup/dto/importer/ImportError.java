package com.intermodular.vulnfollowup.dto.importer;

// Un error del informe de importación: en qué posición del fichero (empezando en 1), qué identificador y qué pasa.
public record ImportError(int position, String identifier, String message) {
}
