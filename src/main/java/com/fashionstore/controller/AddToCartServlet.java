package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.fashionstore.dao.CartDAO;
import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.ProductVariantDAO;

import com.dao.impl.CartDAOImpl;
import com.dao.impl.CartItemDAOImpl;
import com.dao.impl.ProductVariantDAOImpl;

import com.fashionstore.model.Cart;
import com.fashionstore.model.CartItem;
import com.fashionstore.model.ProductVariant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cart/add")
public class AddToCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartDAO cartDAO;
    private CartItemDAO cartItemDAO;
    private ProductVariantDAO variantDAO;

    @Override
    public void init() {

        cartDAO = new CartDAOImpl();
        cartItemDAO = new CartItemDAOImpl();
        variantDAO = new ProductVariantDAOImpl();

    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check login
        if (session == null || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        try {

            int userId = ((Number) session.getAttribute("userId"))
                    .intValue();

            int variantId = Integer.parseInt(
                request.getParameter("variantId")
            );

            int quantity = Integer.parseInt(
                request.getParameter("quantity")
            );

            // Validate quantity
            if (quantity <= 0) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Quantity must be greater than zero."
                );

                return;
            }

            // Retrieve selected product variant
            ProductVariant variant =
                    variantDAO.getVariantById(variantId);

            if (variant == null) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Selected product size was not found."
                );

                return;
            }

            // Check available stock
            if (quantity > variant.getStockQuantity()) {

                response.sendError(
                    HttpServletResponse.SC_CONFLICT,
                    "Requested quantity exceeds available stock."
                );

                return;
            }

            // Get customer's cart
            Cart cart = cartDAO.getOrCreateCart(userId);

            // Prepare cart item
            CartItem cartItem = new CartItem();

            cartItem.setCartId(cart.getCartId());
            cartItem.setVariantId(variantId);
            cartItem.setQuantity(quantity);

            // Add item or update existing quantity
            boolean added =
                    cartItemDAO.addOrUpdateCartItem(cartItem);

            if (added) {

                response.sendRedirect(
                    request.getContextPath() + "/cart?added=1"
                );

            } else {

                response.sendError(
                    HttpServletResponse.SC_CONFLICT,
                    "Unable to add product. Check stock availability."
                );

            }

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid product variant or quantity."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to add product to cart.", e
            );

        }
    }
}