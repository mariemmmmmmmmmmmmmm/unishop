package tn.unishop.commande.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record Commande(long id, String nomClient, String emailClient,
                       LocalDateTime dateCommande, BigDecimal total,
                       List<LigneCommande> lignes) { }