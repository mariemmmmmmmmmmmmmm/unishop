package tn.unishop.orchestrateur.client;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * Seul point de contact avec UniShop : l'orchestrateur ne connait que le contrat HTTP/JSON
 * (faible couplage), jamais le code ni la base de UniShop.
 */
@Component
public class UniShopClient {
    private final HttpClient http;
    private final String baseUrl;
    private final Duration timeout;

    public UniShopClient(@Value("${unishop.api.base-url}") String baseUrl,
                         @Value("${unishop.api.timeout-seconds:5}") long timeoutSeconds) {
        this.baseUrl = baseUrl;
        this.timeout = Duration.ofSeconds(timeoutSeconds);
        this.http = HttpClient.newBuilder().connectTimeout(timeout).build();
    }

    public HttpResult get(String path) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(timeout).header("Accept", "application/json").GET().build();
        return send(request);
    }

    public HttpResult post(String path, String jsonBody) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder(URI.create(baseUrl + path))
                .timeout(timeout)
                .header("Content-Type", "application/json")
                .header("Accept", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                .build();
        return send(request);
    }

    private HttpResult send(HttpRequest request) throws IOException, InterruptedException {
        HttpResponse<String> response = http.send(request,
                HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        return new HttpResult(response.statusCode(), response.body());
    }
}
