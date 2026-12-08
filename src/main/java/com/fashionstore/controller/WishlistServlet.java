package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.dao.impl.CategoryDAOImpl;
import com.dao.impl.WishlistDAOImpl;
import com.fashionstore.dao.CategoryDAO;
import com.fashionstore.dao.WishlistDAO;
import com.fashionstore.model.Category;
import com.fashionstore.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/wishlist")
public class WishlistServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private WishlistDAO wishlistDAO;
    private CategoryDAO categoryDAO;

    @Override
    public void init() {
        wishlistDAO = new WishlistDAOImpl();
        categoryDAO = new CategoryDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            int userId = ((Number) session.getAttribute("userId")).intValue();

            List<Product> wishlistProducts = wishlistDAO.getWishlistProductsByUserId(userId);
            List<Category> categories = categoryDAO.getAllCategories();

            Map<Integer, String> categoryNames = new HashMap<>();
            for (Category category : categories) {
                categoryNames.put(category.getCategoryId(), category.getCategoryName());
            }

            request.setAttribute("wishlistProducts", wishlistProducts);
            request.setAttribute("categoryNames", categoryNames);

            request.getRequestDispatcher("/WEB-INF/views/wishlist.jsp")
                   .forward(request, response);

        } catch (SQLException e) {
            throw new ServletException("Unable to load wishlist.", e);
        }
    }
}
