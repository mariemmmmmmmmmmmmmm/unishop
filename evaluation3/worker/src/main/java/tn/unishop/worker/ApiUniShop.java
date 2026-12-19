package tn.unishop.worker;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client HTTP de l'API REST UniShop (évaluation 2).
 * Le Worker n'embarque AUCUNE règle métier : il transporte les appels et traduit les codes HTTP.
 */
public class ApiUniShop {

    /** Réponse HTTP simplifiée : code + corps JSON. */
    public record Reponse(int status, JsonNode corps) {
        public boolean ok() { return status >= 200 && status < 300; }
        public String message() {
            return corps != null && corps.has("erreur") ? corps.get("erreur").asText() : "HTTP " + status;
        }
    }

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final String base;

    public ApiUniShop(String base) { this.base = base; }

    /** GET /api/produits/{id} */
    public Reponse getProduit(int id) throws IOException, InterruptedException {
        return envoyer(HttpRequest.newBuilder(URI.create(base + "/produits/" + id)).GET());
    }

    /** POST /api/commandes */
    public Reponse creerCommande(String nom, String email, int produitId, int quantite)
            throws IOException, InterruptedException {
        Map<String, Object> corps = new LinkedHashMap<>();
        corps.put("nom", nom);
        corps.put("email", email);
        corps.put("produitId", produitId);
        corps.put("quantite", quantite);
        HttpRequest.Builder b = HttpRequest.newBuilder(URI.create(base + "/commandes"))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(MAPPER.writeValueAsString(corps)));
        return envoyer(b);
    }

    /** GET /api/commandes/{id} */
    public Reponse getCommande(int id) throws IOException, InterruptedException {
        return envoyer(HttpRequest.newBuilder(URI.create(base + "/commandes/" + id)).GET());
    }

    private Reponse envoyer(HttpRequest.Builder builder) throws IOException, InterruptedException {
        HttpRequest requete = builder.timeout(Duration.ofSeconds(10)).header("Accept", "application/json").build();
        HttpResponse<String> r = http.send(requete, HttpResponse.BodyHandlers.ofString());
        JsonNode json = null;
        if (r.body() != null && !r.body().isBlank()) {
            try { json = MAPPER.readTree(r.body()); } catch (IOException ignore) { /* corps non JSON */ }
        }
        return new Reponse(r.statusCode(), json);
    }
}
