package tn.unishop.service;

import tn.unishop.dao.CommandeDAO;
import tn.unishop.dao.CommandeDAOJdbc;
import tn.unishop.dto.CommandeRequest;
import tn.unishop.exception.DataAccessException;
import tn.unishop.exception.NotFoundException;
import tn.unishop.exception.ValidationException;
import tn.unishop.model.Commande;
import java.sql.SQLException;
import java.util.regex.Pattern;

public class CommandeService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final CommandeDAO commandeDAO;

    public CommandeService() { this(new CommandeDAOJdbc()); }
    public CommandeService(CommandeDAO commandeDAO) { this.commandeDAO = commandeDAO; }

    /** Valide la demande (règles métier), puis enregistre la commande. */
    public Commande passer(CommandeRequest r) {
        if (r == null) throw new ValidationException("Requête vide.");
        if (r.getNom() == null || r.getNom().isBlank())
            throw new ValidationException("Veuillez saisir un nom.");
        if (r.getEmail() == null || !EMAIL.matcher(r.getEmail().trim()).matches())
            throw new ValidationException("Veuillez saisir une adresse e-mail valide.");
        if (r.getProduitId() < 1)
            throw new ValidationException("Identifiant de produit invalide.");
        if (r.getQuantite() < 1)
            throw new ValidationException("La quantité doit être supérieure à zéro.");
        try {
            int id = commandeDAO.enregistrer(r.getNom(), r.getEmail(), r.getProduitId(), r.getQuantite());
            return commandeDAO.trouverParId(id)
                    .orElseThrow(() -> new NotFoundException("Commande " + id + " introuvable."));
        } catch (SQLException e) {
            throw new DataAccessException("Impossible d'enregistrer la commande.", e);
        }
    }

    public Commande trouver(int id) {
        try {
            return commandeDAO.trouverParId(id)
                    .orElseThrow(() -> new NotFoundException("Commande " + id + " introuvable."));
        } catch (SQLException e) {
            throw new DataAccessException("Impossible de charger la commande.", e);
        }
    }
}
