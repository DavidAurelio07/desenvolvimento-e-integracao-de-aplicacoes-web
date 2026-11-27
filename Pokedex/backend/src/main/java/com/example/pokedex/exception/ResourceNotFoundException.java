package com.example.pokedex.exception;

/**
 * Lancada quando um recurso (pokemon, tipo, treinador) nao existe.
 * Mapeada para HTTP 404 pelo GlobalExceptionHandler.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
