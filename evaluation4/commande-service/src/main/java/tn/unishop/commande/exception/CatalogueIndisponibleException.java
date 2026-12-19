package tn.unishop.commande.exception;

public class CatalogueIndisponibleException extends RuntimeException {
    public CatalogueIndisponibleException() {
        super("Le service catalogue est indisponible. Réessayez plus tard.");
    }
}