package tn.unishop.commande.model;

public record CommandeRequest(String nomClient, String emailClient, int produitId, int quantite) { }