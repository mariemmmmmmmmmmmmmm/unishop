package tn.unishop.dao;

import tn.unishop.model.Produit;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ProduitDAO {
    List<Produit> lister() throws SQLException;
    List<Produit> rechercher(String terme) throws SQLException;
    Optional<Produit> trouverParId(int id) throws SQLException;
}
