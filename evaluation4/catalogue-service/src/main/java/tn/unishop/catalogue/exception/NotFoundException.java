package tn.unishop.catalogue.exception;

/** Produit ou ressource introuvable (404). */
public class NotFoundException extends RuntimeException {
    public NotFoundException(String message) { super(message); }
}
