package tn.unishop.catalogue.exception;

/** Stock insuffisant (409). */
public class StockInsuffisantException extends RuntimeException {
    public StockInsuffisantException(String message) { super(message); }
}
