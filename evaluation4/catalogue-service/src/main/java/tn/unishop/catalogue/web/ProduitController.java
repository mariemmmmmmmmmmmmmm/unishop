package tn.unishop.catalogue.web;

import org.springframework.web.bind.annotation.*;
import tn.unishop.catalogue.model.Produit;
import tn.unishop.catalogue.model.QuantiteRequest;
import tn.unishop.catalogue.model.ReservationResponse;
import tn.unishop.catalogue.service.ProduitService;

import java.util.List;
import java.util.Map;

/**
 * Contrat du catalogue-service :
 *   GET  /api/produits            (?q=terme pour rechercher)
 *   GET  /api/produits/{id}
 *   POST /api/produits/{id}/reservations   {"quantite": n}   -> retire du stock
 *   POST /api/produits/{id}/liberations    {"quantite": n}   -> remet en stock
 */
@RestController
@RequestMapping("/api/produits")
public class ProduitController {
    private final ProduitService service;

    public ProduitController(ProduitService service) { this.service = service; }

    @GetMapping
    public List<Produit> lister(@RequestParam(name = "q", required = false) String q) {
        return service.rechercher(q);
    }

    @GetMapping("/{id}")
    public Produit detail(@PathVariable int id) { return service.trouver(id); }

    @PostMapping("/{id}/reservations")
    public ReservationResponse reserver(@PathVariable int id, @RequestBody QuantiteRequest corps) {
        return service.reserver(id, corps.quantite());
    }

    @PostMapping("/{id}/liberations")
    public Map<String, Object> liberer(@PathVariable int id, @RequestBody QuantiteRequest corps) {
        service.liberer(id, corps.quantite());
        return Map.of("produitId", id, "quantiteLiberee", corps.quantite());
    }
}
