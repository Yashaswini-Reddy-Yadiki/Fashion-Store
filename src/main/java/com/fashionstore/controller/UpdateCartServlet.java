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

@WebServlet("/cart/update")
public class UpdateCartServlet extends HttpServlet {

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

            int cartItemId = Integer.parseInt(
                request.getParameter("cartItemId")
            );

            int quantity = Integer.parseInt(
                request.getParameter("quantity")
            );

            if (cartItemId <= 0 || quantity <= 0) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid cart item or quantity."
                );

                return;
            }

            // Get customer's cart
            Cart cart = cartDAO.getCartByUserId(userId);

            if (cart == null) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Shopping cart not found."
                );

                return;
            }

            // Retrieve cart item
            CartItem cartItem =
                    cartItemDAO.getCartItemById(cartItemId);

            if (cartItem == null ||
                    cartItem.getCartId() != cart.getCartId()) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Cart item not found."
                );

                return;
            }

            // Retrieve selected product variant
            ProductVariant variant =
                    variantDAO.getVariantById(cartItem.getVariantId());

            if (variant == null) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Product variant not found."
                );

                return;
            }

            // Check available stock
            if (quantity > variant.getStockQuantity()) {

                response.sendError(
                    HttpServletResponse.SC_CONFLICT,
                    "Only " + variant.getStockQuantity()
                    + " items are available."
                );

                return;
            }

            // Update quantity in database
            boolean updated =
                    cartItemDAO.updateQuantity(cartItemId, quantity);

            if (updated) {

                response.sendRedirect(
                    request.getContextPath() + "/cart?updated=1"
                );

            } else {

                response.sendError(
                    HttpServletResponse.SC_CONFLICT,
                    "Unable to update cart quantity."
                );

            }

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid quantity or cart item ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to update cart item.", e
            );

        }
    }
}