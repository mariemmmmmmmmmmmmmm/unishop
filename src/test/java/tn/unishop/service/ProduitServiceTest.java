package tn.unishop.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.unishop.dao.ProduitDAO;
import tn.unishop.exception.DataAccessException;
import tn.unishop.exception.NotFoundException;
import tn.unishop.model.Produit;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProduitServiceTest {
    @Mock ProduitDAO dao;

    private Produit souris() {
        return new Produit(2, "Souris sans fil", "Souris", new BigDecimal("49.900"), "Accessoires", 40);
    }

    @Test
    void listerRetourneLesProduitsDuDao() throws Exception {
        when(dao.lister()).thenReturn(List.of(souris()));
        assertEquals(1, new ProduitService(dao).lister().size());
    }

    @Test
    void trouverRetourneLeProduit() throws Exception {
        when(dao.trouverParId(2)).thenReturn(Optional.of(souris()));
        assertEquals("Souris sans fil", new ProduitService(dao).trouver(2).getNom());
    }

    @Test
    void trouverLeveNotFoundSiAbsent() throws Exception {
        when(dao.trouverParId(99)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> new ProduitService(dao).trouver(99));
    }

    @Test
    void rechercheNulleEstTraiteeCommeVide() throws Exception {
        when(dao.rechercher("")).thenReturn(List.of());
        assertTrue(new ProduitService(dao).rechercher(null).isEmpty());
    }

    @Test
    void erreurSqlDevientDataAccessException() throws Exception {
        when(dao.lister()).thenThrow(new SQLException("boom"));
        assertThrows(DataAccessException.class, () -> new ProduitService(dao).lister());
    }
}
