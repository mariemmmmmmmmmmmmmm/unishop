package tn.unishop.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import tn.unishop.dto.CommandeRequest;
import tn.unishop.exception.NotFoundException;
import tn.unishop.exception.StockInsuffisantException;
import tn.unishop.exception.ValidationException;
import tn.unishop.model.Commande;
import tn.unishop.service.CommandeService;
import tn.unishop.service.ProduitService;
import java.io.IOException;

@WebServlet("/commande")
public class CommandeServlet extends HttpServlet {
    private final ProduitService produitService = new ProduitService();
    private final CommandeService commandeService = new CommandeService();

    @Override protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        try {
            int id = Integer.parseInt(request.getParameter("id"));
            request.setAttribute("produit", produitService.trouver(id));
            request.getRequestDispatcher("/WEB-INF/views/commande.jsp").forward(request, response);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant invalide.");
        } catch (NotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }

    @Override protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        int produitId;
        CommandeRequest demande;
        try {
            produitId = Integer.parseInt(request.getParameter("produitId"));
            int quantite = Integer.parseInt(request.getParameter("quantite"));
            demande = new CommandeRequest(request.getParameter("nom"), request.getParameter("email"), produitId, quantite);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Identifiant ou quantité invalide.");
            return;
        }
        try {
            Commande commande = commandeService.passer(demande);
            request.setAttribute("commandeId", commande.getId());
            request.setAttribute("nomClient", commande.getNomClient());
            request.getRequestDispatcher("/WEB-INF/views/confirmation.jsp").forward(request, response);
        } catch (ValidationException | StockInsuffisantException e) {
            request.setAttribute("erreur", e.getMessage());
            request.setAttribute("produit", produitService.trouver(produitId));
            request.getRequestDispatcher("/WEB-INF/views/commande.jsp").forward(request, response);
        } catch (NotFoundException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND, e.getMessage());
        }
    }
}
