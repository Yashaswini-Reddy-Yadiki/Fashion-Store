package com.fashionstore.filter;

import java.io.IOException;
import java.sql.SQLException;

import com.dao.impl.CartDAOImpl;
import com.dao.impl.CartItemDAOImpl;
import com.dao.impl.WishlistDAOImpl;
import com.fashionstore.dao.CartDAO;
import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.WishlistDAO;
import com.fashionstore.model.Cart;
import com.fashionstore.util.SecurityUtil;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.FilterConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * Enforces authentication on protected routes and populates shared header attributes
 * (admin flag, live bag item count).
 */
@WebFilter("/*")
public class AppSecurityFilter implements Filter {

    private CartDAO cartDAO;
    private CartItemDAO cartItemDAO;
    private WishlistDAO wishlistDAO;

    @Override
    public void init(FilterConfig filterConfig) {
        cartDAO = new CartDAOImpl();
        cartItemDAO = new CartItemDAOImpl();
        wishlistDAO = new WishlistDAOImpl();
    }

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        request.setCharacterEncoding("UTF-8");

        String contextPath = request.getContextPath();
        String uri = request.getRequestURI();
        String path = uri.substring(contextPath.length());

        // Skip static assets
        if (path.startsWith("/assets/")) {
            chain.doFilter(request, response);
            return;
        }

        HttpSession session = request.getSession(false);

        boolean loggedIn = session != null && session.getAttribute("userId") != null;
        boolean isAdmin = SecurityUtil.isAdmin(session);
        request.setAttribute("isAdmin", isAdmin);

        // Enforce auth on protected endpoints
        if (requiresLogin(path) && !loggedIn) {
            response.sendRedirect(contextPath + "/login");
            return;
        }

        // Enforce admin role on /admin/*
        if (path.startsWith("/admin") && !isAdmin) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Admin access is required.");
            return;
        }

        // Populate live bag item count and wishlist count for logged-in users
        int headerCartCount = 0;
        int headerWishlistCount = 0;
        if (loggedIn) {
            try {
                int userId = ((Number) session.getAttribute("userId")).intValue();
                Cart cart = cartDAO.getCartByUserId(userId);
                if (cart != null) {
                    headerCartCount = cartItemDAO.getTotalCartQuantity(cart.getCartId());
                }
                headerWishlistCount = wishlistDAO.getWishlistCount(userId);
            } catch (SQLException ignored) {
                headerCartCount = 0;
                headerWishlistCount = 0;
            }
        }
        request.setAttribute("headerCartCount", headerCartCount);
        request.setAttribute("headerWishlistCount", headerWishlistCount);

        chain.doFilter(request, response);
    }

    private boolean requiresLogin(String path) {
        return path.equals("/cart")
                || path.startsWith("/cart/")
                || path.equals("/wishlist")
                || path.startsWith("/wishlist/")
                || path.equals("/checkout")
                || path.equals("/profile")
                || path.equals("/my-orders")
                || path.equals("/order-details")
                || path.equals("/order-confirmation")
                || path.startsWith("/admin");
    }
}
