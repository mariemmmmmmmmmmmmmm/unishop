package tn.unishop.commande.client;

import java.util.Map;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import tn.unishop.commande.exception.CatalogueIndisponibleException;
import tn.unishop.commande.exception.NotFoundException;
import tn.unishop.commande.exception.StockInsuffisantException;
import tn.unishop.commande.exception.ValidationException;
import tn.unishop.commande.model.ReservationResponse;

@Component
public class CatalogueClient {

    private final RestClient rest;

    public CatalogueClient(@Value("${catalogue.url}") String url) {
        SimpleClientHttpRequestFactory f = new SimpleClientHttpRequestFactory();
        f.setConnectTimeout(2000);   // 2 s pour se connecter
        f.setReadTimeout(3000);      // 3 s pour recevoir la réponse
        this.rest = RestClient.builder().baseUrl(url).requestFactory(f).build();
    }

    public ReservationResponse reserver(int produitId, int quantite) {
        try {
            return rest.post()
                    .uri("/api/produits/{id}/reservations", produitId)
                    .body(Map.of("quantite", quantite))
                    .retrieve()
                    .body(ReservationResponse.class);
        } catch (HttpClientErrorException.NotFound e) {
            throw new NotFoundException("Produit " + produitId + " introuvable.");
        } catch (HttpClientErrorException.Conflict e) {
            throw new StockInsuffisantException("Stock insuffisant pour le produit " + produitId + ".");
        } catch (HttpClientErrorException e) {
            throw new ValidationException("Requête refusée par le catalogue.");
        } catch (ResourceAccessException e) {
            throw new CatalogueIndisponibleException();   // service arrêté ou trop lent
        }
    }

    public void liberer(int produitId, int quantite) {
        try {
            rest.post()
                    .uri("/api/produits/{id}/liberations", produitId)
                    .body(Map.of("quantite", quantite))
                    .retrieve()
                    .toBodilessEntity();
        } catch (Exception e) {
            // La compensation a échoué : on la journalise (limite à citer dans le compte rendu)
            System.err.println("ALERTE : stock du produit " + produitId + " non libéré : " + e.getMessage());
        }
    }
}