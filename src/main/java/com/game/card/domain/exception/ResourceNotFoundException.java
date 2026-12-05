package com.game.card.domain.exception;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String entidad, Long id) {
        super("No se encontró la entidad " + entidad + " con id " + id);
    }

    public ResourceNotFoundException(String entidad) {
        super("No se encontró la entidad " + entidad);
    }
}
