package com.fashionstore.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import com.fashionstore.dao.CartDAO;
import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.dao.OrderDAO;
import com.fashionstore.dao.UserDAO;

import com.dao.impl.CartDAOImpl;
import com.dao.impl.CartItemDAOImpl;
import com.dao.impl.OrderDAOImpl;
import com.dao.impl.UserDAOImpl;

import com.fashionstore.model.Cart;
import com.fashionstore.model.CartItem;
import com.fashionstore.model.Order;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserDAO userDAO;
    private CartDAO cartDAO;
    private CartItemDAO cartItemDAO;
    private OrderDAO orderDAO;

    @Override
    public void init() {

        userDAO = new UserDAOImpl();
        cartDAO = new CartDAOImpl();
        cartItemDAO = new CartItemDAOImpl();
        orderDAO = new OrderDAOImpl();

    }

    // Display Checkout Page
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        try {

            int userId = ((Number) session.getAttribute("userId"))
                    .intValue();

            User user = userDAO.getUserById(userId);

            Cart cart = cartDAO.getCartByUserId(userId);

            if (user == null || cart == null) {

                response.sendRedirect(
                    request.getContextPath() + "/cart"
                );

                return;
            }

            List<CartItem> cartItems =
                    cartItemDAO.getCartItemsByCartId(cart.getCartId());

            if (cartItems == null || cartItems.isEmpty()) {

                response.sendRedirect(
                    request.getContextPath() + "/cart"
                );

                return;
            }

            BigDecimal subtotal =
                    cartItemDAO.getCartSubtotal(cart.getCartId());

            request.setAttribute("user", user);
            request.setAttribute("cart", cart);
            request.setAttribute("subtotal", subtotal);
            request.setAttribute("itemCount", cartItems.size());

            request.getRequestDispatcher(
                "/WEB-INF/views/checkout.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to load checkout details.", e
            );

        }
    }

    // Process Order
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {

            response.sendRedirect(
                request.getContextPath() + "/login"
            );

            return;
        }

        try {

            int userId = ((Number) session.getAttribute("userId"))
                    .intValue();

            String shippingName =
                    request.getParameter("shippingName");

            String shippingPhone =
                    request.getParameter("shippingPhone");

            String shippingAddressLine =
                    request.getParameter("shippingAddressLine");

            String shippingCity =
                    request.getParameter("shippingCity");

            String shippingState =
                    request.getParameter("shippingState");

            String shippingPincode =
                    request.getParameter("shippingPincode");

            String paymentMethod =
                    request.getParameter("paymentMethod");

            if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
                paymentMethod = "COD";
            } else {
                paymentMethod = paymentMethod.trim().toUpperCase();
            }

            if (!isValidPaymentMethod(paymentMethod)) {

                request.setAttribute(
                    "errorMessage",
                    "Please select a valid payment method."
                );

                doGet(request, response);
                return;
            }

            // Validate shipping information
            if (isEmpty(shippingName)
                    || isEmpty(shippingPhone)
                    || isEmpty(shippingAddressLine)
                    || isEmpty(shippingCity)
                    || isEmpty(shippingState)
                    || isEmpty(shippingPincode)) {

                request.setAttribute(
                    "errorMessage",
                    "Please complete all delivery address fields."
                );

                doGet(request, response);
                return;
            }

            if (!shippingPincode.trim().matches("[0-9]{6}")) {

                request.setAttribute(
                    "errorMessage",
                    "Please enter a valid 6-digit PIN code."
                );

                doGet(request, response);
                return;
            }

            // Retrieve customer's cart
            Cart cart = cartDAO.getCartByUserId(userId);

            if (cart == null) {

                response.sendRedirect(
                    request.getContextPath() + "/cart"
                );

                return;
            }

            List<CartItem> cartItems =
                    cartItemDAO.getCartItemsByCartId(cart.getCartId());

            if (cartItems == null || cartItems.isEmpty()) {

                response.sendRedirect(
                    request.getContextPath() + "/cart"
                );

                return;
            }

            // Calculate subtotal on the server
            BigDecimal subtotal =
                    cartItemDAO.getCartSubtotal(cart.getCartId());

            // Create Order Object
            Order order = new Order();

            String orderNumber = "FS-" +
                    UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 20)
                    .toUpperCase();

            order.setOrderNumber(orderNumber);
            order.setUserId(userId);
            order.setOrderStatus("PLACED");
            order.setPaymentMethod(paymentMethod);
            order.setTotalAmount(subtotal);

            order.setShippingName(shippingName.trim());
            order.setShippingPhone(shippingPhone.trim());
            order.setShippingAddressLine(
                    shippingAddressLine.trim()
            );
            order.setShippingCity(shippingCity.trim());
            order.setShippingState(shippingState.trim());
            order.setShippingPincode(shippingPincode.trim());

            // Place order transactionally
            boolean placed = orderDAO.placeOrder(
                    order,
                    cart.getCartId()
            );

            if (placed) {

                response.sendRedirect(
                    request.getContextPath()
                    + "/order-confirmation?orderNumber="
                    + URLEncoder.encode(
                        orderNumber,
                        StandardCharsets.UTF_8
                    )
                );

            } else {

                request.setAttribute(
                    "errorMessage",
                    "Unable to place your order. Please check stock availability."
                );

                doGet(request, response);

            }

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to process your order.", e
            );

        } catch (NumberFormatException e) {

            response.sendError(
                HttpServletResponse.SC_BAD_REQUEST,
                "Invalid customer information."
            );

        }
    }

    private boolean isValidPaymentMethod(String paymentMethod) {

        return "COD".equals(paymentMethod)
                || "UPI".equals(paymentMethod)
                || "CARD".equals(paymentMethod)
                || "NET_BANKING".equals(paymentMethod);

    }

    private boolean isEmpty(String value) {

        return value == null || value.trim().isEmpty();

    }
}