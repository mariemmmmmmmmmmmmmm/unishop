package tn.unishop.exception;

/** Erreur technique d'accès aux données (enveloppe une SQLException). */
public class DataAccessException extends RuntimeException {
    public DataAccessException(String message, Throwable cause) { super(message, cause); }
}
