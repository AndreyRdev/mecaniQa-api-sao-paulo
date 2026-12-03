package br.com.mecaniQA.api.exception;

/** Recurso não encontrado -> HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }

    public ResourceNotFoundException(String recurso, Object id) {
        super(recurso + " não encontrado(a) com id " + id);
    }
}
