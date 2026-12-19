package tn.unishop.service;

import tn.unishop.dao.ProduitDAO;
import tn.unishop.dao.ProduitDAOJdbc;
import tn.unishop.exception.DataAccessException;
import tn.unishop.exception.NotFoundException;
import tn.unishop.model.Produit;
import java.sql.SQLException;
import java.util.List;

public class ProduitService {
    private final ProduitDAO produitDAO;

    public ProduitService() { this(new ProduitDAOJdbc()); }
    public ProduitService(ProduitDAO produitDAO) { this.produitDAO = produitDAO; }

    public List<Produit> lister() {
        try { return produitDAO.lister(); }
        catch (SQLException e) { throw new DataAccessException("Impossible de charger le catalogue.", e); }
    }

    public List<Produit> rechercher(String terme) {
        String q = terme == null ? "" : terme.trim();
        try { return produitDAO.rechercher(q); }
        catch (SQLException e) { throw new DataAccessException("La recherche a échoué.", e); }
    }

    public Produit trouver(int id) {
        try {
            return produitDAO.trouverParId(id)
                    .orElseThrow(() -> new NotFoundException("Produit " + id + " introuvable."));
        } catch (SQLException e) { throw new DataAccessException("Impossible de charger le produit.", e); }
    }
}
