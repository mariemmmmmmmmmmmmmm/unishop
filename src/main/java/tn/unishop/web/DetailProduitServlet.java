package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.unishop.exception.NotFoundException;
import tn.unishop.service.ProduitService;
import java.io.IOException;

@WebServlet("/produit")
public class DetailProduitServlet extends HttpServlet {
    private final ProduitService produitService = new ProduitService();

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            request.setAttribute("produit", produitService.trouver(id));
            request.getRequestDispatcher("/WEB-INF/views/detailProduit.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
        } catch (NotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
