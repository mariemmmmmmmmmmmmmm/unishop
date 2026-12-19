package tn.unishop.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletResponse;
import tn.unishop.exception.NotFoundException;
import tn.unishop.exception.StockInsuffisantException;
import tn.unishop.exception.ValidationException;
import java.io.IOException;
import java.util.Map;

public final class JsonUtil {
    public static final ObjectMapper MAPPER = new ObjectMapper()
            .configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);

    private JsonUtil() { }

    public static void ecrire(HttpServletResponse resp, int status, Object corps) throws IOException {
        resp.setStatus(status);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        MAPPER.writeValue(resp.getWriter(), corps);
    }

    /** Traduit une exception en réponse JSON avec le bon code HTTP. */
    public static void erreur(HttpServletResponse resp, Exception e) throws IOException {
        int status;
        String message = e.getMessage();
        if (e instanceof NotFoundException) status = 404;
        else if (e instanceof ValidationException || e instanceof JsonProcessingException) {
            status = 400;
            if (e instanceof JsonProcessingException) message = "Corps JSON invalide.";
        }
        else if (e instanceof StockInsuffisantException) status = 409;
        else { status = 500; message = "Erreur interne du serveur."; }
        ecrire(resp, status, Map.of("status", status, "erreur", message));
    }
}
