package tn.unishop.catalogue.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import tn.unishop.catalogue.model.Produit;

import java.util.List;
import java.util.Optional;

/** Accès SQL à la base du catalogue (seule table : Produit). */
@Repository
public class ProduitRepository {
    private static final String COLONNES = "SELECT id, nom, description, prix, categorie, stock FROM Produit";
    private static final RowMapper<Produit> MAPPER = (rs, i) -> new Produit(
            rs.getInt("id"), rs.getString("nom"), rs.getString("description"),
            rs.getBigDecimal("prix"), rs.getString("categorie"), rs.getInt("stock"));

    private final JdbcTemplate jdbc;

    public ProduitRepository(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    public List<Produit> lister() {
        return jdbc.query(COLONNES + " ORDER BY id", MAPPER);
    }

    public List<Produit> rechercher(String terme) {
        String like = "%" + terme + "%";
        return jdbc.query(COLONNES + " WHERE nom LIKE ? OR categorie LIKE ? ORDER BY id", MAPPER, like, like);
    }

    public Optional<Produit> trouverParId(int id) {
        return jdbc.query(COLONNES + " WHERE id = ?", MAPPER, id).stream().findFirst();
    }

    /** Décrémente le stock de façon atomique. Retourne false si le stock est insuffisant. */
    public boolean reserver(int id, int quantite) {
        return jdbc.update("UPDATE Produit SET stock = stock - ? WHERE id = ? AND stock >= ?", quantite, id, quantite) == 1;
    }

    /** Remet des unités en stock (compensation d'une réservation). */
    public boolean liberer(int id, int quantite) {
        return jdbc.update("UPDATE Produit SET stock = stock + ? WHERE id = ?", quantite, id) == 1;
    }
}
