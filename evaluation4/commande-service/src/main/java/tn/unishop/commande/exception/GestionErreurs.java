package tn.unishop.commande.exception;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.util.Map;

/** Traduit les exceptions en réponses JSON {"status": ..., "erreur": ...} (même format que l'API de l'Évaluation 2). */
@RestControllerAdvice
public class GestionErreurs {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Map<String, Object>> introuvable(NotFoundException e) {
        return reponse(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<Map<String, Object>> invalide(ValidationException e) {
        return reponse(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(StockInsuffisantException.class)
    public ResponseEntity<Map<String, Object>> stock(StockInsuffisantException e) {
        return reponse(HttpStatus.CONFLICT, e.getMessage());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<Map<String, Object>> identifiantInvalide(MethodArgumentTypeMismatchException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Identifiant invalide.");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Map<String, Object>> jsonInvalide(HttpMessageNotReadableException e) {
        return reponse(HttpStatus.BAD_REQUEST, "Corps JSON invalide.");
    }

    @ExceptionHandler(DataAccessException.class)
    public ResponseEntity<Map<String, Object>> base(DataAccessException e) {
        return reponse(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur interne du serveur.");
    }

    private ResponseEntity<Map<String, Object>> reponse(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("status", status.value(), "erreur", message));
    }
    @ExceptionHandler(CatalogueIndisponibleException.class)
public ResponseEntity<Map<String, Object>> catalogueIndisponible(CatalogueIndisponibleException e) {
    return ResponseEntity.status(503).body(Map.of("status", 503, "erreur", e.getMessage()));
}
}
