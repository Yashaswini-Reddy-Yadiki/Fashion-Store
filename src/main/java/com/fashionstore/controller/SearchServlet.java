package com.fashionstore.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.CategoryDAO;
import com.fashionstore.dao.WishlistDAO;

import com.dao.impl.ProductDAOImpl;
import com.dao.impl.CategoryDAOImpl;
import com.dao.impl.WishlistDAOImpl;

import com.fashionstore.model.Product;
import com.fashionstore.model.Category;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/search")
public class SearchServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private WishlistDAO wishlistDAO;

    private static final int PAGE_SIZE = 12;

    @Override
    public void init() {
        productDAO = new ProductDAOImpl();
        categoryDAO = new CategoryDAOImpl();
        wishlistDAO = new WishlistDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException, NumberFormatException {

        String keyword = request.getParameter("keyword");

        if (keyword == null) {
            keyword = "";
        }

        keyword = keyword.trim();

        Integer categoryId = null;
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;

        try {

            String categoryParam = request.getParameter("categoryId");

            if (categoryParam != null && !categoryParam.isBlank()) {
                categoryId = Integer.parseInt(categoryParam);

                if (categoryId <= 0) {
                    throw new IllegalArgumentException();
                }
            }

            String minParam = request.getParameter("minPrice");
            String maxParam = request.getParameter("maxPrice");

            if (minParam != null && !minParam.isBlank()) {
                minPrice = new BigDecimal(minParam);
            }

            if (maxParam != null && !maxParam.isBlank()) {
                maxPrice = new BigDecimal(maxParam);
            }

            if ((minPrice != null && minPrice.signum() < 0)
                    || (maxPrice != null && maxPrice.signum() < 0)
                    || (minPrice != null && maxPrice != null
                        && minPrice.compareTo(maxPrice) > 0)) {

                throw new IllegalArgumentException();
            }

        } catch (IllegalArgumentException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid category or price filter."
            );

            return;
        }

        String sortBy = request.getParameter("sortBy");
        String sortDirection = request.getParameter("sortDirection");

        if (!"price".equals(sortBy)
                && !"name".equals(sortBy)
                && !"newest".equals(sortBy)) {
            sortBy = "newest";
        }

        if (!"ASC".equalsIgnoreCase(sortDirection)
                && !"DESC".equalsIgnoreCase(sortDirection)) {
            sortDirection = "DESC";
        }

        int currentPage = 1;

        try {
            currentPage = Math.max(
                1,
                Integer.parseInt(request.getParameter("page"))
            );
        } catch (NumberFormatException | NullPointerException e) {
            currentPage = 1;
        }

        int offset = (currentPage - 1) * PAGE_SIZE;

        try {

            List<Category> categories =
                    categoryDAO.getAllCategories();

            int totalProducts =
                    productDAO.countMatchingProducts(
                        keyword,
                        categoryId,
                        null,
                        null,
                        minPrice,
                        maxPrice,
                        null
                    );

            List<Product> products =
                    productDAO.findProducts(
                        keyword,
                        categoryId,
                        null,
                        null,
                        minPrice,
                        maxPrice,
                        null,
                        sortBy,
                        sortDirection,
                        offset,
                        PAGE_SIZE
                    );

            int totalPages = (int) Math.ceil(
                (double) totalProducts / PAGE_SIZE
            );

            request.setAttribute("products", products);
            request.setAttribute("categories", categories);

            request.setAttribute("keyword", keyword);
            request.setAttribute("selectedCategoryId", categoryId);

            request.setAttribute("minPrice", minPrice);
            request.setAttribute("maxPrice", maxPrice);

            request.setAttribute("sortBy", sortBy);
            request.setAttribute("sortDirection", sortDirection);

            request.setAttribute("totalProducts", totalProducts);
            request.setAttribute("currentPage", currentPage);
            request.setAttribute("totalPages", totalPages);

            Set<Integer> wishlistedProductIds = Collections.emptySet();
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("userId") != null) {
                int userId = ((Number) session.getAttribute("userId")).intValue();
                wishlistedProductIds = wishlistDAO.getWishlistedProductIds(userId);
            }
            request.setAttribute("wishlistedProductIds", wishlistedProductIds);

            request.getRequestDispatcher(
                "/WEB-INF/views/search-results.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to retrieve search results.", e
            );

        }
    }
}