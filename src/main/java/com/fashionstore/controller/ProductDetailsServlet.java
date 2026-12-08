package com.fashionstore.controller;



import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import com.fashionstore.dao.CategoryDAO;
import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.ProductVariantDAO;
import com.fashionstore.dao.WishlistDAO;

import com.dao.impl.CategoryDAOImpl;
import com.dao.impl.ProductDAOImpl;
import com.dao.impl.ProductVariantDAOImpl;
import com.dao.impl.WishlistDAOImpl;

import com.fashionstore.model.Category;
import com.fashionstore.model.Product;
import com.fashionstore.model.ProductVariant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/product")
public class ProductDetailsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private ProductDAO productDAO;
    private CategoryDAO categoryDAO;
    private ProductVariantDAO variantDAO;
    private WishlistDAO wishlistDAO;

    @Override
    public void init() {

        productDAO = new ProductDAOImpl();
        categoryDAO = new CategoryDAOImpl();
        variantDAO = new ProductVariantDAOImpl();
        wishlistDAO = new WishlistDAOImpl();

    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String productIdParam = request.getParameter("id");

        if (productIdParam == null || productIdParam.trim().isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Product ID is required.");
            return;
        }

        try {

            int productId = Integer.parseInt(productIdParam);

            Product product = productDAO.getProductById(productId);

            if (product == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "Product not found.");
                return;
            }

            Category category =
                    categoryDAO.getCategoryById(product.getCategoryId());

            List<ProductVariant> variants =
                    variantDAO.getAvailableVariantsByProductId(productId);

            boolean inWishlist = false;
            HttpSession session = request.getSession(false);
            if (session != null && session.getAttribute("userId") != null) {
                int userId = ((Number) session.getAttribute("userId")).intValue();
                inWishlist = wishlistDAO.isInWishlist(userId, productId);
            }

            request.setAttribute("product", product);
            request.setAttribute("category", category);
            request.setAttribute("variants", variants);
            request.setAttribute("inWishlist", inWishlist);

            request.getRequestDispatcher(
                    "/WEB-INF/views/product-details.jsp")
                    .forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid product ID.");

        } catch (SQLException e) {

            throw new ServletException(
                    "Unable to load product details.", e);

        }
    }
}