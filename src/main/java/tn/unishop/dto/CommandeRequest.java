package tn.unishop.dto;

/** Corps JSON attendu par POST /api/commandes. */
public class CommandeRequest {
    private String nom;
    private String email;
    private int produitId;
    private int quantite;

    public CommandeRequest() { }
    public CommandeRequest(String nom, String email, int produitId, int quantite) {
        this.nom = nom; this.email = email; this.produitId = produitId; this.quantite = quantite;
    }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public int getProduitId() { return produitId; }
    public void setProduitId(int produitId) { this.produitId = produitId; }
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
}
