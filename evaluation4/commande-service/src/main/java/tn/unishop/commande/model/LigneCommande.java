package tn.unishop.commande.model;

import java.math.BigDecimal;

public record LigneCommande(int produitId, String nomProduit, int quantite, BigDecimal prixUnitaire) { }