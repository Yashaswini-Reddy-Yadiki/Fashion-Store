package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

import com.fashionstore.dao.UserDAO;
import com.dao.impl.UserDAOImpl;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("/register")
public class RegistrationServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAOImpl();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        if ("1".equals(request.getParameter("success"))) {
            request.setAttribute(
                "successMessage",
                "Registration successful! You can now log in."
            );
        }

        request.getRequestDispatcher(
            "/WEB-INF/views/register.jsp"
        ).forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String fullName = request.getParameter("fullName");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        String addressLine = request.getParameter("addressLine");
        String city = request.getParameter("city");
        String state = request.getParameter("state");
        String pincode = request.getParameter("pincode");

        try {

            if (isEmpty(fullName) || isEmpty(email)
                    || isEmpty(phone) || isEmpty(password)
                    || isEmpty(confirmPassword) || isEmpty(city)
                    || isEmpty(state) || isEmpty(pincode)) {

                showError(request, response,
                        "Please fill in all required fields.");
                return;
            }

            email = email.trim().toLowerCase();

            if (password.length() < 8) {
                showError(request, response,
                        "Password must contain at least 8 characters.");
                return;
            }

            if (!password.equals(confirmPassword)) {
                showError(request, response,
                        "Passwords do not match.");
                return;
            }

            if (userDAO.emailExists(email)) {
                showError(request, response,
                        "An account with this email already exists.");
                return;
            }

            if (userDAO.phoneExists(phone.trim())) {
                showError(request, response,
                        "An account with this phone number already exists.");
                return;
            }

            User user = new User();

            user.setFullName(fullName.trim());
            user.setEmail(email);
            user.setPhone(phone.trim());

            // Store a hashed password, never the plain password.
            user.setPasswordHash(
                BCrypt.hashpw(password, BCrypt.gensalt(12))
            );

            user.setAddressLine(addressLine);
            user.setCity(city.trim());
            user.setState(state.trim());
            user.setPincode(pincode.trim());

            boolean registered = userDAO.registerUser(user);

            if (registered) {
                response.sendRedirect(
                    request.getContextPath() + "/register?success=1"
                );
            } else {
                showError(request, response,
                        "Registration failed. Please try again.");
            }

        } catch (SQLException e) {
            throw new ServletException(
                "Unable to register user.", e
            );
        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void showError(HttpServletRequest request,
                           HttpServletResponse response,
                           String message)
            throws ServletException, IOException {

        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher(
            "/WEB-INF/views/register.jsp"
        ).forward(request, response);
    }
}