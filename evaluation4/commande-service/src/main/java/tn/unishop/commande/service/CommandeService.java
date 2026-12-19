package tn.unishop.commande.service;

import org.springframework.stereotype.Service;

import tn.unishop.commande.client.CatalogueClient;
import tn.unishop.commande.exception.NotFoundException;
import tn.unishop.commande.exception.ValidationException;
import tn.unishop.commande.model.Commande;
import tn.unishop.commande.model.CommandeRequest;
import tn.unishop.commande.model.ReservationResponse;
import tn.unishop.commande.repository.CommandeRepository;

import java.util.List;

@Service
public class CommandeService {

    private final CatalogueClient catalogue;
    private final CommandeRepository repository;

    public CommandeService(CatalogueClient catalogue, CommandeRepository repository) {
        this.catalogue = catalogue;
        this.repository = repository;
    }

    public Commande passer(CommandeRequest req) {
        valider(req);

        // 1. Réserver le stock dans le catalogue-service
        ReservationResponse reservation = catalogue.reserver(req.produitId(), req.quantite());

        try {
            // 2. Enregistrer la commande dans notre propre base
            long id = repository.enregistrer(req, reservation);
            return repository.trouver(id).orElseThrow();
        } catch (RuntimeException e) {
            // 3. Compensation : remettre le stock réservé
            catalogue.liberer(req.produitId(), req.quantite());
            throw e;
        }
    }

    public Commande consulter(long id) {
        return repository.trouver(id)
                .orElseThrow(() -> new NotFoundException("Commande " + id + " introuvable."));
    }

    public List<Commande> lister() {
        return repository.lister();
    }

    private void valider(CommandeRequest req) {
        if (req == null) {
            throw new ValidationException("Requête vide.");
        }
        if (req.nomClient() == null || req.nomClient().isBlank()) {
            throw new ValidationException("Le nom du client est obligatoire.");
        }
        if (req.emailClient() == null || !req.emailClient().contains("@")) {
            throw new ValidationException("L'e-mail du client est invalide.");
        }
        if (req.produitId() <= 0) {
            throw new ValidationException("Identifiant de produit invalide.");
        }
        if (req.quantite() <= 0) {
            throw new ValidationException("La quantité doit être supérieure à zéro.");
        }
    }
}