package tn.unishop.api;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import tn.unishop.exception.ValidationException;
import tn.unishop.service.ProduitService;
import tn.unishop.util.JsonUtil;
import java.io.IOException;

/** GET /api/produits, GET /api/produits?q=..., GET /api/produits/{id} */
@WebServlet("/api/produits/*")
public class ProduitApiServlet extends HttpServlet {
    private final ProduitService service = new ProduitService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        try {
            String path = req.getPathInfo();
            if (path == null || path.equals("/")) {
                String q = req.getParameter("q");
                JsonUtil.ecrire(resp, 200, (q == null || q.isBlank()) ? service.lister() : service.rechercher(q));
            } else {
                JsonUtil.ecrire(resp, 200, service.trouver(lireId(path)));
            }
        } catch (Exception e) {
            JsonUtil.erreur(resp, e);
        }
    }

    static int lireId(String pathInfo) {
        try { return Integer.parseInt(pathInfo.substring(1)); }
        catch (NumberFormatException e) { throw new ValidationException("Identifiant invalide."); }
    }
}
