package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.dao.impl.ProductDAOImpl;
import com.dao.impl.WishlistDAOImpl;
import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.WishlistDAO;
import com.fashionstore.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/wishlist/toggle")
public class ToggleWishlistServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private WishlistDAO wishlistDAO;
    private ProductDAO productDAO;

    @Override
    public void init() {
        wishlistDAO = new WishlistDAOImpl();
        productDAO = new ProductDAOImpl();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String productIdParam = request.getParameter("productId");
        if (productIdParam == null || productIdParam.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Product ID is required.");
            return;
        }

        try {
            int userId = ((Number) session.getAttribute("userId")).intValue();
            int productId = Integer.parseInt(productIdParam.trim());

            Product product = productDAO.getProductById(productId);
            if (product == null || !product.isActive()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Product not found.");
                return;
            }

            String action = request.getParameter("action");
            if ("add".equalsIgnoreCase(action)) {
                wishlistDAO.addToWishlist(userId, productId);
            } else if ("remove".equalsIgnoreCase(action)) {
                wishlistDAO.removeFromWishlist(userId, productId);
            } else {
                wishlistDAO.toggleWishlist(userId, productId);
            }

            String redirectTo = sanitizeRedirect(request.getParameter("redirectTo"), request.getContextPath());
            response.sendRedirect(redirectTo);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid product ID.");
        } catch (SQLException e) {
            throw new ServletException("Unable to update wishlist.", e);
        }
    }

    private String sanitizeRedirect(String redirectTo, String contextPath) {
        if (redirectTo == null || redirectTo.isBlank()) {
            return contextPath + "/wishlist";
        }
        String trimmed = redirectTo.trim();
        // Only allow safe local relative paths within the application context
        if (trimmed.startsWith("/") && !trimmed.startsWith("//") && !trimmed.contains("://")) {
            if (trimmed.startsWith(contextPath + "/")) {
                return trimmed;
            }
            return contextPath + trimmed;
        }
        return contextPath + "/wishlist";
    }
}
