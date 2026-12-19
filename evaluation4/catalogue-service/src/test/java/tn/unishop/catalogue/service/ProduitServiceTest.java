package tn.unishop.catalogue.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.unishop.catalogue.exception.NotFoundException;
import tn.unishop.catalogue.exception.StockInsuffisantException;
import tn.unishop.catalogue.exception.ValidationException;
import tn.unishop.catalogue.model.Produit;
import tn.unishop.catalogue.model.ReservationResponse;
import tn.unishop.catalogue.repository.ProduitRepository;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProduitServiceTest {
    @Mock ProduitRepository repository;
    @InjectMocks ProduitService service;

    private Produit souris() {
        return new Produit(2, "Souris sans fil", "Souris", new BigDecimal("49.90"), "Accessoires", 40);
    }

    @Test
    void reservationReussie() {
        when(repository.trouverParId(2)).thenReturn(Optional.of(souris()));
        when(repository.reserver(2, 1)).thenReturn(true);
        ReservationResponse r = service.reserver(2, 1);
        assertEquals(39, r.stockRestant());
        assertEquals(new BigDecimal("49.90"), r.prixUnitaire());
    }

    @Test
    void stockInsuffisant() {
        when(repository.trouverParId(2)).thenReturn(Optional.of(souris()));
        when(repository.reserver(2, 999)).thenReturn(false);
        assertThrows(StockInsuffisantException.class, () -> service.reserver(2, 999));
    }

    @Test
    void produitInconnu() {
        when(repository.trouverParId(999)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> service.reserver(999, 1));
    }

    @Test
    void quantiteInvalide() {
        assertThrows(ValidationException.class, () -> service.reserver(2, 0));
    }
}
