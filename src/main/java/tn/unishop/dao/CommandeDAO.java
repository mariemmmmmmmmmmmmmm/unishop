package tn.unishop.dao;

import tn.unishop.model.Commande;
import java.sql.SQLException;
import java.util.Optional;

public interface CommandeDAO {
    /** Enregistre client, commande, ligne et décrémente le stock (une seule transaction). Retourne l'id de la commande. */
    int enregistrer(String nom, String email, int produitId, int quantite) throws SQLException;
    Optional<Commande> trouverParId(int id) throws SQLException;
}
