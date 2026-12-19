package tn.unishop.commande.exception;

/** Stock insuffisant (409). */
public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(String message) { super(message); }
}
