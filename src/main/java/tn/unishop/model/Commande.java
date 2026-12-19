package tn.unishop.model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class Commande {
    private int id;
    private String nomClient;
    private String emailClient;
    private String dateCommande;
    private String statut;
    private BigDecimal montantTotal;
    private List<LigneCommande> lignes = new ArrayList<>();

    public Commande() { }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNomClient() { return nomClient; }
    public void setNomClient(String nomClient) { this.nomClient = nomClient; }
    public String getEmailClient() { return emailClient; }
    public void setEmailClient(String emailClient) { this.emailClient = emailClient; }
    public String getDateCommande() { return dateCommande; }
    public void setDateCommande(String dateCommande) { this.dateCommande = dateCommande; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    public BigDecimal getMontantTotal() { return montantTotal; }
    public void setMontantTotal(BigDecimal montantTotal) { this.montantTotal = montantTotal; }
    public List<LigneCommande> getLignes() { return lignes; }
    public void setLignes(List<LigneCommande> lignes) { this.lignes = lignes; }
}
