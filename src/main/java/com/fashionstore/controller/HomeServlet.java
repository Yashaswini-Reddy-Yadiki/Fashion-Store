package com.fashionstore.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import com.fashionstore.dao.CategoryDAO;
import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.WishlistDAO;

import com.dao.impl.CategoryDAOImpl;
import com.dao.impl.ProductDAOImpl;
import com.dao.impl.WishlistDAOImpl;

import com.fashionstore.model.Category;
import com.fashionstore.model.Product;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;


@WebServlet(urlPatterns = {"/home", "/products"})
public class HomeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private static final int PAGE_SIZE = 9;

    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private WishlistDAO wishlistDAO;


    // Initialize DAO implementations
    @Override
    public void init() throws ServletException {

        this.productDAO = new ProductDAOImpl();

        this.categoryDAO = new CategoryDAOImpl();

        this.wishlistDAO = new WishlistDAOImpl();

    }


    // Handle GET requests
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        try {

            // 1. Get search keyword
            String keyword = clean(
                    request.getParameter("keyword"));


            // 2. Get category and category group filters
            Integer categoryId = parseInteger(
                    request.getParameter("categoryId"));

            String categoryGroup = parseCategoryGroup(
                    request.getParameter("categoryGroup"));


            // 3. Get brand, colour and size filters
            String brand = clean(
                    request.getParameter("brand"));

            String colour = clean(
                    request.getParameter("colour"));

            String size = clean(
                    request.getParameter("size"));


            // 5. Get price filters
            BigDecimal minPrice = parseDecimal(
                    request.getParameter("minPrice"));

            BigDecimal maxPrice = parseDecimal(
                    request.getParameter("maxPrice"));


            // 6. Get stock availability filter
            Boolean inStock = parseBoolean(
                    request.getParameter("inStock"));


            // 7. Validate price range
            if (minPrice != null && minPrice.signum() < 0
                    || maxPrice != null && maxPrice.signum() < 0
                    || minPrice != null && maxPrice != null
                    && minPrice.compareTo(maxPrice) > 0) {

                request.setAttribute(
                        "filterError",
                        "Please enter a valid price range.");

                minPrice = null;
                maxPrice = null;
            }


            // 8. Get sorting information
            String sortBy = request.getParameter("sortBy");

            if (sortBy == null || sortBy.isBlank()) {
                sortBy = "newest";
            }

            String sortDirection =
                    request.getParameter("sortDirection");

            if (!"ASC".equalsIgnoreCase(sortDirection)) {
                sortDirection = "DESC";
            } else {
                sortDirection = "ASC";
            }


            // 9. Get pagination information
            int currentPage = parseInteger(
                    request.getParameter("page")) != null
                    ? parseInteger(request.getParameter("page"))
                    : 1;

            if (currentPage < 1) {
                currentPage = 1;
            }

            int offset = (currentPage - 1) * PAGE_SIZE;


            // 10. Retrieve all categories and brands
            List<Category> categories =
                    categoryDAO.getAllCategories();

            List<String> brands =
                    productDAO.getAllBrands();


            // 11. Count matching products
            int totalProducts =
                    productDAO.countMatchingProducts(
                            keyword,
                            categoryId,
                            categoryGroup,
                            brand,
                            colour,
                            size,
                            minPrice,
                            maxPrice,
                            inStock
                    );


            // 12. Calculate total pages
            int totalPages = Math.max(
                    1,
                    (int) Math.ceil(
                            (double) totalProducts / PAGE_SIZE)
            );


            if (currentPage > totalPages) {

                currentPage = totalPages;

                offset = (currentPage - 1) * PAGE_SIZE;
            }


            // 13. Retrieve products with filters and sorting
            List<Product> products =
                    productDAO.findProducts(
                            keyword,
                            categoryId,
                            categoryGroup,
                            brand,
                            colour,
                            size,
                            minPrice,
                            maxPrice,
                            inStock,
                            sortBy,
                            sortDirection,
                            offset,
                            PAGE_SIZE
                    );


            // 14. Pass data to JSP
            request.setAttribute("categories", categories);

            request.setAttribute("brands", brands);

            request.setAttribute("products", products);

            request.setAttribute("totalProducts", totalProducts);

            request.setAttribute("currentPage", currentPage);

            request.setAttribute("totalPages", totalPages);

            request.setAttribute("pageSize", PAGE_SIZE);

            request.setAttribute("keyword", keyword);

            request.setAttribute("selectedCategoryId", categoryId);

            request.setAttribute("selectedCategoryGroup", categoryGroup);

            request.setAttribute("selectedBrand", brand);

            request.setAttribute("selectedColour", colour);

            request.setAttribute("selectedSize", size);

            request.setAttribute("minPrice", minPrice);

            request.setAttribute("maxPrice", maxPrice);

            request.setAttribute("inStock", inStock);

            request.setAttribute("sortBy", sortBy);

            request.setAttribute("sortDirection", sortDirection);

            Set<Integer> wishlistedProductIds = Collections.emptySet();
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("userId") != null) {
                int userId = ((Number) session.getAttribute("userId")).intValue();
                wishlistedProductIds = wishlistDAO.getWishlistedProductIds(userId);
            }
            request.setAttribute("wishlistedProductIds", wishlistedProductIds);


            // 15. Forward request to home.jsp
            request.getRequestDispatcher(
                    "/WEB-INF/views/home.jsp"
            ).forward(request, response);


        } catch (SQLException e) {

            throw new ServletException(
                    "Error loading Fashion Store products.", e);
        }
    }


    // Helper method to clean String parameters
    private String clean(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }


    // Helper method to parse Integer parameters
    private Integer parseInteger(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {

            return Integer.parseInt(value);

        } catch (NumberFormatException e) {

            return null;
        }
    }


    // Helper method to parse BigDecimal parameters
    private BigDecimal parseDecimal(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        try {

            return new BigDecimal(value);

        } catch (NumberFormatException e) {

            return null;
        }
    }


    // Helper method to parse category group ("men" / "women")
    private String parseCategoryGroup(String value) {

        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = value.trim().toLowerCase();

        if ("men".equals(normalized) || "women".equals(normalized)) {
            return normalized;
        }

        return null;
    }


    // Helper method to parse Boolean parameters
    private Boolean parseBoolean(String value) {

        if ("true".equalsIgnoreCase(value)) {
            return true;
        }

        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        return null;
    }

}