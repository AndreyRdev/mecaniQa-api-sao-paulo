package br.com.mecaniQA.api.exception;

/** Requisição inválida (campos obrigatórios, valores fora do permitido) -> HTTP 400. */
public class InvalidRequestException extends RuntimeException {

    public InvalidRequestException(String message) {
        super(message);
    }
}
