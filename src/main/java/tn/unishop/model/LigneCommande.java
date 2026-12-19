package tn.unishop.model;

import java.math.BigDecimal;

public class LigneCommande {
    private int produitId;
    private String nomProduit;
    private int quantite;
    private BigDecimal prixUnitaire;

    public LigneCommande() { }
    public LigneCommande(int produitId, String nomProduit, int quantite, BigDecimal prixUnitaire) {
        this.produitId = produitId; this.nomProduit = nomProduit; this.quantite = quantite; this.prixUnitaire = prixUnitaire;
    }
    public int getProduitId() { return produitId; }
    public void setProduitId(int produitId) { this.produitId = produitId; }
    public String getNomProduit() { return nomProduit; }
    public void setNomProduit(String nomProduit) { this.nomProduit = nomProduit; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    public BigDecimal getPrixUnitaire() { return prixUnitaire; }
    public void setPrixUnitaire(BigDecimal prixUnitaire) { this.prixUnitaire = prixUnitaire; }
}
