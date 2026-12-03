package br.com.mecaniQA.api.exception;

/** Violação de regra de negócio / conflito de estado (ex.: CPF duplicado, pedido já pago) -> HTTP 409. */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
