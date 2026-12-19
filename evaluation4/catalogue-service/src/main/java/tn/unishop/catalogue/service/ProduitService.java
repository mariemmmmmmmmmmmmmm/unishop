package tn.unishop.catalogue.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tn.unishop.catalogue.exception.NotFoundException;
import tn.unishop.catalogue.exception.StockInsuffisantException;
import tn.unishop.catalogue.exception.ValidationException;
import tn.unishop.catalogue.model.Produit;
import tn.unishop.catalogue.model.ReservationResponse;
import tn.unishop.catalogue.repository.ProduitRepository;

import java.util.List;

/** Règles métier du catalogue : consultation, recherche et gestion du stock. */
@Service
public class ProduitService {
    private final ProduitRepository repository;

    public ProduitService(ProduitRepository repository) { this.repository = repository; }

    public List<Produit> lister() { return repository.lister(); }

    public List<Produit> rechercher(String terme) {
        String q = terme == null ? "" : terme.trim();
        return q.isEmpty() ? repository.lister() : repository.rechercher(q);
    }

    public Produit trouver(int id) {
        return repository.trouverParId(id)
                .orElseThrow(() -> new NotFoundException("Produit " + id + " introuvable."));
    }

    /** Réserve du stock pour une commande : retire les unités et renvoie le prix à appliquer. */
    @Transactional
    public ReservationResponse reserver(int id, int quantite) {
        verifierQuantite(quantite);
        Produit p = trouver(id);
        if (!repository.reserver(id, quantite)) {
            throw new StockInsuffisantException(
                    "Stock insuffisant : " + p.stock() + " disponible(s), " + quantite + " demandé(s).");
        }
        return new ReservationResponse(id, p.nom(), p.prix(), quantite, p.stock() - quantite);
    }

    /** Annule une réservation (compensation si la commande n'a pas pu être enregistrée). */
    @Transactional
    public void liberer(int id, int quantite) {
        verifierQuantite(quantite);
        trouver(id);
        repository.liberer(id, quantite);
    }

    private void verifierQuantite(int quantite) {
        if (quantite < 1) throw new ValidationException("La quantité doit être supérieure à zéro.");
    }
}
