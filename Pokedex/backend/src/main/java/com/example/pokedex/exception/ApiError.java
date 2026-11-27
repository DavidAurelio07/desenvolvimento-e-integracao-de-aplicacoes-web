package com.example.pokedex.exception;

import java.time.Instant;

/**
 * Corpo padronizado de resposta de erro da API.
 */
public record ApiError(Instant timestamp, int status, String error, String message, String path) {

    public static ApiError of(int status, String error, String message, String path) {
        return new ApiError(Instant.now(), status, error, message, path);
    }
}
