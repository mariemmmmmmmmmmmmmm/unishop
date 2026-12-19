package tn.unishop.catalogue.exception;

/** Données invalides (400). */
public class ValidationException extends RuntimeException {
    public ValidationException(String message) { super(message); }
}
