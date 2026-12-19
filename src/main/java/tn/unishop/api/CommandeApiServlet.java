package tn.unishop.api;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.unishop.dto.CommandeRequest;
import tn.unishop.exception.ValidationException;
import tn.unishop.model.Commande;
import tn.unishop.service.CommandeService;
import tn.unishop.util.JsonUtil;
import java.io.IOException;

/** POST /api/commandes (JSON) et GET /api/commandes/{id} */
@WebServlet("/api/commandes/*")
public class CommandeApiServlet extends HttpServlet {
    private final CommandeService service = new CommandeService();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            CommandeRequest demande = JsonUtil.MAPPER.readValue(req.getInputStream(), CommandeRequest.class);
            Commande commande = service.passer(demande);
            resp.setHeader("Location", req.getContextPath() + "/api/commandes/" + commande.getId());
            JsonUtil.ecrire(resp, 201, commande);
        } catch (Exception e) {
            JsonUtil.erreur(resp, e);
        }
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if (path == null || path.equals("/")) throw new ValidationException("Identifiant de commande requis.");
            JsonUtil.ecrire(resp, 200, service.trouver(ProduitApiServlet.lireId(path)));
        } catch (Exception e) {
            JsonUtil.erreur(resp, e);
        }
    }
}
