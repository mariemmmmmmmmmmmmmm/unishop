package tn.unishop.commande.repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import tn.unishop.commande.model.Commande;
import tn.unishop.commande.model.CommandeRequest;
import tn.unishop.commande.model.LigneCommande;
import tn.unishop.commande.model.ReservationResponse;

@Repository
public class CommandeRepository {

    private final JdbcTemplate jdbc;

    public CommandeRepository(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    /** Transaction locale : client + commande + ligne, tout ou rien. */
    @Transactional
    public long enregistrer(CommandeRequest req, ReservationResponse r) {
        BigDecimal montantTotal = r.prixUnitaire().multiply(BigDecimal.valueOf(req.quantite()));

        long clientId = insererAvecCle(
                "INSERT INTO Client (nom, email) VALUES (?, ?)",
                req.nomClient(), req.emailClient());

        long commandeId = insererAvecCle(
                "INSERT INTO Commande (client_id, date_commande, statut, montant_total) VALUES (?, ?, ?, ?)",
                clientId, LocalDateTime.now(), "CONFIRMEE", montantTotal);

        jdbc.update(
                "INSERT INTO LigneCommande (commande_id, produit_id, nom_produit, quantite, prix_unitaire) "
                        + "VALUES (?, ?, ?, ?, ?)",
                commandeId, req.produitId(), r.nom(), req.quantite(), r.prixUnitaire());

        return commandeId;
    }

    public Optional<Commande> trouver(long id) {
        List<Commande> res = jdbc.query(
                "SELECT c.id, cl.nom, cl.email, c.date_commande, c.montant_total "
                        + "FROM Commande c JOIN Client cl ON cl.id = c.client_id WHERE c.id = ?",
                (rs, n) -> new Commande(rs.getLong("id"), rs.getString("nom"), rs.getString("email"),
                        rs.getTimestamp("date_commande").toLocalDateTime(), rs.getBigDecimal("montant_total"),
                        lignes(rs.getLong("id"))),
                id);
        return res.stream().findFirst();
    }

    public List<Commande> lister() {
        return jdbc.query(
                "SELECT c.id, cl.nom, cl.email, c.date_commande, c.montant_total "
                        + "FROM Commande c JOIN Client cl ON cl.id = c.client_id ORDER BY c.id",
                (rs, n) -> new Commande(rs.getLong("id"), rs.getString("nom"), rs.getString("email"),
                        rs.getTimestamp("date_commande").toLocalDateTime(), rs.getBigDecimal("montant_total"),
                        lignes(rs.getLong("id"))));
    }

    private List<LigneCommande> lignes(long commandeId) {
        return jdbc.query(
                "SELECT produit_id, nom_produit, quantite, prix_unitaire FROM LigneCommande WHERE commande_id = ?",
                (rs, n) -> new LigneCommande(rs.getInt("produit_id"), rs.getString("nom_produit"),
                        rs.getInt("quantite"), rs.getBigDecimal("prix_unitaire")),
                commandeId);
    }

    private long insererAvecCle(String sql, Object... params) {
        KeyHolder kh = new GeneratedKeyHolder();
        jdbc.update(con -> {
            PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            return ps;
        }, kh);
        return kh.getKey().longValue();
    }
}