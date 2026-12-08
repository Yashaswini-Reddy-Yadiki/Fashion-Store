package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.fashionstore.dao.OrderDAO;
import com.dao.impl.OrderDAOImpl;
import com.fashionstore.model.Order;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/order-confirmation")
public class OrderConfirmationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private OrderDAO orderDAO;

    @Override
    public void init() {
        orderDAO = new OrderDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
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

        String orderNumber = request.getParameter("orderNumber");

        if (orderNumber == null || orderNumber.trim().isEmpty()) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Order number is required."
            );
            return;
        }

        try {

            int userId = ((Number) session.getAttribute("userId"))
                    .intValue();

            // Retrieve order
            Order order = orderDAO.getOrderByOrderNumber(
                    orderNumber.trim()
            );

            // Verify that the order belongs to the logged-in customer
            if (order == null || order.getUserId() != userId) {

                response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Order not found."
                );
                return;
            }

            request.setAttribute("order", order);

            // Forward to confirmation page
            request.getRequestDispatcher(
                "/WEB-INF/views/order-confirmation.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to retrieve order confirmation.", e
            );

        }
    }
}