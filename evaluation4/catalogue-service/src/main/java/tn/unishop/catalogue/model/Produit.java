package tn.unishop.catalogue.model;

import java.math.BigDecimal;

public record Produit(int id, String nom, String description, BigDecimal prix, String categorie, int stock) { }
