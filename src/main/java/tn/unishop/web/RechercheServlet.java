package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.unishop.service.ProduitService;
import java.io.IOException;

@WebServlet("/recherche")
public class RechercheServlet extends HttpServlet {
    private final ProduitService produitService = new ProduitService();

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String q = request.getParameter("q");
        if (q == null) q = "";
        request.setAttribute("terme", q);
        request.setAttribute("produits", produitService.rechercher(q));
        request.getRequestDispatcher("/WEB-INF/views/recherche.jsp").forward(request, response);
    }
}
