package tn.unishop.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.unishop.dao.CommandeDAO;
import tn.unishop.dto.CommandeRequest;
import tn.unishop.exception.StockInsuffisantException;
import tn.unishop.exception.ValidationException;
import tn.unishop.model.Commande;
import java.math.BigDecimal;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CommandeServiceTest {
    @Mock CommandeDAO dao;

    @Test
    void commandeValideEstEnregistree() throws Exception {
        Commande attendue = new Commande();
        attendue.setId(5);
        attendue.setMontantTotal(new BigDecimal("99.80"));
        when(dao.enregistrer("Ali", "ali@mail.com", 2, 2)).thenReturn(5);
        when(dao.trouverParId(5)).thenReturn(Optional.of(attendue));

        Commande c = new CommandeService(dao).passer(new CommandeRequest("Ali", "ali@mail.com", 2, 2));
        assertEquals(5, c.getId());
    }

    @Test
    void emailInvalideEstRefuseSansToucherLaBase() throws Exception {
        CommandeService s = new CommandeService(dao);
        assertThrows(ValidationException.class, () -> s.passer(new CommandeRequest("Ali", "pas-un-email", 2, 1)));
        verifyNoInteractions(dao);
    }

    @Test
    void nomVideEstRefuse() {
        CommandeService s = new CommandeService(dao);
        assertThrows(ValidationException.class, () -> s.passer(new CommandeRequest("  ", "a@b.tn", 2, 1)));
    }

    @Test
    void quantiteNulleEstRefusee() {
        CommandeService s = new CommandeService(dao);
        assertThrows(ValidationException.class, () -> s.passer(new CommandeRequest("Ali", "a@b.tn", 2, 0)));
    }

    @Test
    void stockInsuffisantEstPropage() throws Exception {
        when(dao.enregistrer("Ali", "a@b.tn", 2, 999)).thenThrow(new StockInsuffisantException("Stock insuffisant"));
        CommandeService s = new CommandeService(dao);
        assertThrows(StockInsuffisantException.class, () -> s.passer(new CommandeRequest("Ali", "a@b.tn", 2, 999)));
    }
}
