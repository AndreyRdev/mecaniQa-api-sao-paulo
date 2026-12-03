package br.com.mecaniQA.api.exception;

import java.time.LocalDateTime;

/** Payload JSON padronizado devolvido em qualquer erro da API. */
public record ApiError(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path
) {
}
