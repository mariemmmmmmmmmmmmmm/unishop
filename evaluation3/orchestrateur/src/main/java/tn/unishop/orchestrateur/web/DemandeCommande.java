package tn.unishop.orchestrateur.web;

/** Corps JSON de POST /orchestrateur/commandes. */
public record DemandeCommande(String nom, String email, int produitId, int quantite) { }
