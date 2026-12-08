package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.fashionstore.dao.CartDAO;
import com.fashionstore.dao.CartItemDAO;

import com.dao.impl.CartDAOImpl;
import com.dao.impl.CartItemDAOImpl;

import com.fashionstore.model.Cart;
import com.fashionstore.model.CartItem;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cart/remove")
public class RemoveCartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartDAO cartDAO;
    private CartItemDAO cartItemDAO;

    @Override
    public void init() {

        cartDAO = new CartDAOImpl();
        cartItemDAO = new CartItemDAOImpl();

    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Check whether customer is logged in
        if (session == null || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        try {

            int userId = ((Number) session.getAttribute("userId"))
                    .intValue();

            String cartItemIdParam =
                    request.getParameter("cartItemId");

            if (cartItemIdParam == null ||
                    cartItemIdParam.trim().isEmpty()) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Cart item ID is required."
                );

                return;
            }

            int cartItemId = Integer.parseInt(cartItemIdParam);

            if (cartItemId <= 0) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid cart item ID."
                );

                return;
            }

            // Retrieve customer's cart
            Cart cart = cartDAO.getCartByUserId(userId);

            if (cart == null) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Shopping cart not found."
                );

                return;
            }

            // Retrieve selected cart item
            CartItem cartItem =
                    cartItemDAO.getCartItemById(cartItemId);

            // Verify that the item belongs to this customer
            if (cartItem == null ||
                    cartItem.getCartId() != cart.getCartId()) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Cart item not found."
                );

                return;
            }

            // Remove item from database
            boolean removed =
                    cartItemDAO.removeCartItem(cartItemId);

            if (removed) {

                response.sendRedirect(
                    request.getContextPath() + "/cart?removed=1"
                );

            } else {

                response.sendError(
                    HttpServletResponse.SC_CONFLICT,
                    "Unable to remove product from cart."
                );

            }

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid cart item ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to remove product from cart.", e
            );

        }
    }
}