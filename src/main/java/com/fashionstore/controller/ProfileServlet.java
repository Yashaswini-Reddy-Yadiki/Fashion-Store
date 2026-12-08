package com.fashionstore.controller;

import java.io.IOException;
import java.sql.SQLException;

import com.fashionstore.dao.UserDAO;
import com.dao.impl.UserDAOImpl;
import com.fashionstore.model.User;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@WebServlet("/profile")
public class ProfileServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    private UserDAO userDAO;

    @Override
    public void init() {
        userDAO = new UserDAOImpl();
    }

    // Display Profile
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

        try {

            int userId = ((Number) session.getAttribute("userId"))
                    .intValue();

            User user = userDAO.getUserById(userId);

            if (user == null) {

                response.sendRedirect(
                    request.getContextPath() + "/login"
                );

                return;
            }

            request.setAttribute("user", user);

            if ("1".equals(request.getParameter("updated"))) {

                request.setAttribute(
                    "successMessage",
                    "Your profile has been updated successfully."
                );

            }

            request.getRequestDispatcher(
                "/WEB-INF/views/profile.jsp"
            ).forward(request, response);

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to retrieve customer profile.", e
            );

        }
    }

    // Update Profile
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

            String fullName = request.getParameter("fullName");
            String phone = request.getParameter("phone");
            String addressLine = request.getParameter("addressLine");
            String city = request.getParameter("city");
            String state = request.getParameter("state");
            String pincode = request.getParameter("pincode");

            // Validate required fields
            if (isEmpty(fullName)
                    || isEmpty(phone)
                    || isEmpty(city)
                    || isEmpty(state)
                    || isEmpty(pincode)) {

                showProfileWithError(
                    request, response, userId,
                    "Please fill in all required fields."
                );

                return;
            }

            if (fullName.trim().length() > 100
                    || phone.trim().length() > 20
                    || city.trim().length() > 100
                    || state.trim().length() > 100
                    || pincode.trim().length() > 10
                    || (addressLine != null
                        && addressLine.trim().length() > 255)) {

                showProfileWithError(
                    request, response, userId,
                    "One or more fields exceed the allowed length."
                );

                return;
            }

            if (!pincode.trim().matches("[0-9]{6}")) {

                showProfileWithError(
                    request, response, userId,
                    "Please enter a valid 6-digit PIN code."
                );

                return;
            }

            // Retrieve existing user
            User user = userDAO.getUserById(userId);

            if (user == null) {

                response.sendRedirect(
                    request.getContextPath() + "/login"
                );

                return;
            }

            // Update editable details
            user.setFullName(fullName.trim());
            user.setPhone(phone.trim());
            user.setAddressLine(
                addressLine == null || addressLine.trim().isEmpty()
                    ? null : addressLine.trim()
            );
            user.setCity(city.trim());
            user.setState(state.trim());
            user.setPincode(pincode.trim());

            // Save changes
            boolean updated = userDAO.updateUser(user);

            if (updated) {

                session.setAttribute("userName", user.getFullName());

                response.sendRedirect(
                    request.getContextPath() + "/profile?updated=1"
                );

            } else {

                request.setAttribute("user", user);

                request.setAttribute(
                    "errorMessage",
                    "Unable to update your profile. Please try again."
                );

                request.getRequestDispatcher(
                    "/WEB-INF/views/profile.jsp"
                ).forward(request, response);

            }

        } catch (SQLException e) {

            throw new ServletException(
                "Unable to update customer profile.", e
            );

        }
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private void showProfileWithError(
            HttpServletRequest request,
            HttpServletResponse response,
            int userId,
            String message)
            throws ServletException, IOException, SQLException {

        User user = userDAO.getUserById(userId);

        request.setAttribute("user", user);
        request.setAttribute("errorMessage", message);

        request.getRequestDispatcher(
            "/WEB-INF/views/profile.jsp"
        ).forward(request, response);
    }
}