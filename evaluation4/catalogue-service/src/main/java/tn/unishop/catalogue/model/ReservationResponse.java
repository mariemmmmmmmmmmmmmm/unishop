package tn.unishop.catalogue.model;

import java.math.BigDecimal;

/**
 * Réponse à une réservation. Elle contient le nom et le prix du produit : le commande-service
 * n'a pas besoin d'un second appel et ne risque pas de lire un prix différent de celui du stock réservé.
 */
public record ReservationResponse(int produitId, String nom, BigDecimal prixUnitaire, int quantite, int stockRestant) { }
