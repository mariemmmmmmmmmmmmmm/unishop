package tn.unishop.commande.web;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.unishop.commande.model.Commande;
import tn.unishop.commande.model.CommandeRequest;
import tn.unishop.commande.service.CommandeService;

@RestController
@RequestMapping("/api/commandes")
public class CommandeController {

    private final CommandeService service;

    public CommandeController(CommandeService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<Commande> passer(@RequestBody CommandeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.passer(req));
    }

    @GetMapping("/{id}")
    public Commande consulter(@PathVariable long id) {
        return service.consulter(id);
    }

    @GetMapping
    public List<Commande> lister() {
        return service.lister();
    }
}