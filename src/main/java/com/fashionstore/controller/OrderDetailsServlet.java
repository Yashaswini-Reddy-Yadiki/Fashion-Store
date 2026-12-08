package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fashionstore.dao.OrderDAO;
import com.fashionstore.dao.OrderItemDAO;
import com.fashionstore.dao.ProductDAO;
import com.fashionstore.dao.ProductVariantDAO;

import com.dao.impl.OrderDAOImpl;
import com.dao.impl.OrderItemDAOImpl;
import com.dao.impl.ProductDAOImpl;
import com.dao.impl.ProductVariantDAOImpl;

import com.fashionstore.model.Order;
import com.fashionstore.model.OrderItem;
import com.fashionstore.model.Product;
import com.fashionstore.model.ProductVariant;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/order-details")
public class OrderDetailsServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private OrderDAO orderDAO;
    private OrderItemDAO orderItemDAO;
    private ProductDAO productDAO;
    private ProductVariantDAO variantDAO;

    @Override
    public void init() {

        orderDAO = new OrderDAOImpl();
        orderItemDAO = new OrderItemDAOImpl();
        productDAO = new ProductDAOImpl();
        variantDAO = new ProductVariantDAOImpl();

    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        // Verify customer login
        if (session == null || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        String orderIdParam = request.getParameter("id");

        if (orderIdParam == null || orderIdParam.trim().isEmpty()) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Order ID is required."
            );

            return;
        }

        try {

            int userId = ((Number) session.getAttribute("userId"))
                    .intValue();

            int orderId = Integer.parseInt(orderIdParam);

            if (orderId <= 0) {

                response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Invalid order ID."
                );

                return;
            }

            // Retrieve order belonging to the logged-in customer
            Order order = orderDAO.getOrderByIdAndUserId(
                    orderId, userId
            );

            if (order == null) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Order not found."
                );

                return;
            }

            // Retrieve all items belonging to this order
            List<OrderItem> orderItems =
                    orderItemDAO.getOrderItemsByOrderId(orderId);

            // Prepare product and variant information
            Map<Integer, ProductVariant> variants = new LinkedHashMap<>();

            Map<Integer, Product> products = new LinkedHashMap<>();

            for (OrderItem item : orderItems) {

                int variantId = item.getVariantId();

                ProductVariant variant =
                        variantDAO.getVariantById(variantId);

                if (variant == null) {
                    continue;
                }

                Product product =
                        productDAO.getProductById(variant.getProductId());

                if (product != null) {

                    variants.put(variantId, variant);

                    products.put(variantId, product);

                }
            }

            // Pass information to JSP
            request.setAttribute("order", order);

            request.setAttribute("orderItems", orderItems);

            request.setAttribute("variants", variants);

            request.setAttribute("products", products);

            // Forward to order details page
            request.getRequestDispatcher(
                "/WEB-INF/views/order-details.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid order ID."
            );

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to retrieve order details.", e
            );

        }
    }
}