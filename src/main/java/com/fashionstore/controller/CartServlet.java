package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.CartDAO;
import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.ProductVariantDAO;

import com.dao.impl.CartDAOImpl;
import com.dao.impl.CartItemDAOImpl;
import com.dao.impl.ProductDAOImpl;
import com.dao.impl.ProductVariantDAOImpl;

import com.fashionstore.model.Cart;
import com.fashionstore.model.CartItem;
import com.fashionstore.model.CartDisplayItem;
import com.fashionstore.model.Product;
import com.fashionstore.model.ProductVariant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private CartDAO cartDAO;
    private CartItemDAO cartItemDAO;
    private ProductDAO productDAO;
    private ProductVariantDAO variantDAO;

    @Override
    public void init() {

        cartDAO = new CartDAOImpl();
        cartItemDAO = new CartItemDAOImpl();
        productDAO = new ProductDAOImpl();
        variantDAO = new ProductVariantDAOImpl();

    }

    @Override
    protected void doGet(HttpServletRequest request,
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

            // Retrieve or create customer's cart
            Cart cart = cartDAO.getOrCreateCart(userId);

            // Retrieve cart items
            List<CartItem> cartItems =
                    cartItemDAO.getCartItemsByCartId(cart.getCartId());

            // Prepare combined product information
            List<CartDisplayItem> displayItems = new ArrayList<>();

            for (CartItem cartItem : cartItems) {

                ProductVariant variant =
                        variantDAO.getVariantById(cartItem.getVariantId());

                if (variant == null) {
                    continue;
                }

                Product product =
                        productDAO.getProductById(variant.getProductId());

                if (product == null) {
                    continue;
                }

                CartDisplayItem displayItem =
                        new CartDisplayItem(cartItem, product, variant);

                displayItems.add(displayItem);
            }

            // Calculate cart subtotal
            BigDecimal subtotal =
                    cartItemDAO.getCartSubtotal(cart.getCartId());

            // Send data to JSP
            request.setAttribute("cart", cart);
            request.setAttribute("cartDisplayItems", displayItems);
            request.setAttribute("subtotal", subtotal);
            request.setAttribute("itemCount", displayItems.size());

            // Forward to cart page
            request.getRequestDispatcher(
                "/WEB-INF/views/cart.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to retrieve shopping cart.", e
            );

        }
    }
}