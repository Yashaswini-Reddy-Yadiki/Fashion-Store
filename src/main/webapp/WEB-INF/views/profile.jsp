<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.fashionstore.model.User" %>

<%!
    private String escapeHtml(String value) {
        if (value == null) return "";

        return value.replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;")
                    .replace("\"", "&quot;")
                    .replace("'", "&#39;");
    }
%>

<%
    User user = (User) request.getAttribute("user");

    String errorMessage =
        (String) request.getAttribute("errorMessage");

    String successMessage =
        (String) request.getAttribute("successMessage");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>My Profile | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <style>
        .profile-page {
            min-height: 75vh;
            padding: 52px 20px 72px;
            background: var(--bg);
            color: var(--ink);
        }

        .profile-container {
            max-width: 1080px;
            margin: auto;
        }

        .profile-heading {
            margin-bottom: 32px;
            padding-bottom: 18px;
            border-bottom: 1px solid var(--border);
        }

        .profile-heading h1 {
            font-family: var(--font-serif);
            font-size: 36px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 6px;
        }

        .profile-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .profile-layout {
            display: grid;
            grid-template-columns: 280px 1fr;
            gap: 30px;
            align-items: start;
        }

        .profile-sidebar {
            background: var(--surface);
            border-radius: var(--radius-md);
            padding: 30px 22px;
            border: 1px solid var(--border);
            box-shadow: var(--shadow-sm);
            text-align: center;
        }

        .profile-avatar {
            width: 82px;
            height: 82px;
            border-radius: 50%;
            background: var(--oxblood);
            color: var(--surface);
            font-family: var(--font-serif);
            font-size: 34px;
            font-weight: 600;
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 16px;
        }

        .profile-sidebar h2 {
            font-family: var(--font-serif);
            font-size: 22px;
            margin: 0 0 6px;
        }

        .profile-sidebar p {
            color: var(--ink-muted);
            font-size: 13px;
            word-break: break-word;
            margin: 0;
        }

        .profile-navigation {
            margin-top: 26px;
            border-top: 1px solid var(--border);
            padding-top: 18px;
            text-align: left;
        }

        .profile-navigation a {
            display: block;
            padding: 11px 14px;
            color: var(--ink-secondary);
            text-decoration: none;
            font-size: 13px;
            font-weight: 500;
            border-radius: var(--radius-sm);
            margin-bottom: 4px;
            transition: background 0.2s ease, color 0.2s ease;
        }

        .profile-navigation a:hover,
        .profile-navigation a.active {
            background: var(--oxblood-soft);
            color: var(--oxblood);
            font-weight: 600;
        }

        .profile-form-container {
            background: var(--surface);
            padding: 34px;
            border-radius: var(--radius-md);
            border: 1px solid var(--border);
            box-shadow: var(--shadow-sm);
        }

        .form-heading {
            margin-bottom: 24px;
            padding-bottom: 18px;
            border-bottom: 1px solid var(--border);
        }

        .form-heading h2 {
            font-family: var(--font-serif);
            font-size: 25px;
            margin: 0 0 6px;
        }

        .form-heading p {
            color: var(--ink-muted);
            font-size: 13px;
            margin: 0;
        }

        .profile-form {
            display: flex;
            flex-direction: column;
            gap: 20px;
        }

        .form-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 20px;
        }

        .form-group {
            display: flex;
            flex-direction: column;
            gap: 7px;
        }

        .form-group label {
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.12em;
            text-transform: uppercase;
            color: var(--ink);
        }

        .form-group input {
            width: 100%;
            height: 44px;
            padding: 0 14px;
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            font-family: var(--font-sans);
            font-size: 14px;
            background: var(--surface-muted);
            color: var(--ink);
        }

        .form-group input:focus {
            outline: none;
            border-color: var(--oxblood);
            background: var(--surface);
        }

        .form-group input[readonly] {
            background: var(--bg-alt);
            color: var(--ink-muted);
            cursor: not-allowed;
        }

        .field-note {
            font-size: 12px;
            color: var(--ink-muted);
        }

        .profile-section-title {
            font-family: var(--font-serif);
            font-size: 21px;
            margin: 10px 0 0;
            padding-bottom: 10px;
            border-bottom: 1px solid var(--border);
        }

        .message {
            padding: 14px;
            margin-bottom: 22px;
            border-radius: var(--radius-sm);
            font-size: 14px;
        }

        .error-message {
            background: var(--danger-bg);
            color: var(--danger-ink);
        }

        .success-message {
            background: var(--success-bg);
            color: var(--success-ink);
        }

        .form-actions {
            display: flex;
            justify-content: flex-end;
            gap: 14px;
            margin-top: 12px;
            padding-top: 22px;
            border-top: 1px solid var(--border);
        }

        .save-btn {
            padding: 14px 28px;
            background: var(--oxblood);
            color: var(--surface);
            border: none;
            border-radius: var(--radius-sm);
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.14em;
            cursor: pointer;
            transition: background 0.25s ease;
        }

        .save-btn:hover {
            background: var(--oxblood-hover);
        }

        .cancel-btn {
            padding: 14px 24px;
            background: var(--surface-muted);
            color: var(--ink);
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            text-decoration: none;
            font-size: 12px;
            font-weight: 600;
            letter-spacing: 0.1em;
        }

        .cancel-btn:hover {
            border-color: var(--ink);
        }

        @media(max-width: 750px) {
            .profile-layout {
                grid-template-columns: 1fr;
            }

            .profile-sidebar {
                padding: 24px;
            }

            .profile-navigation {
                display: flex;
                justify-content: center;
                flex-wrap: wrap;
                gap: 8px;
            }

            .profile-navigation a {
                padding: 9px 14px;
            }
        }

        @media(max-width: 500px) {
            .profile-form-container {
                padding: 22px 18px;
            }

            .form-grid {
                grid-template-columns: 1fr;
            }

            .form-actions {
                flex-direction: column;
            }

            .save-btn,
            .cancel-btn {
                width: 100%;
                text-align: center;
            }
        }
    </style>

</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="profile-page">

        <div class="profile-container">

            <div class="profile-heading">

                <h1>My Profile</h1>

                <p>
                    Manage your personal information and delivery address.
                </p>

            </div>

            <% if (errorMessage != null) { %>

                <div class="message error-message">
                    <%= escapeHtml(errorMessage) %>
                </div>

            <% } %>

            <% if (successMessage != null) { %>

                <div class="message success-message">
                    <%= escapeHtml(successMessage) %>
                </div>

            <% } %>


            <div class="profile-layout">

                <!-- PROFILE SIDEBAR -->

                <aside class="profile-sidebar">

                    <div class="profile-avatar">

                        <%= escapeHtml(
                            user.getFullName().substring(0, 1).toUpperCase()
                        ) %>

                    </div>

                    <h2>
                        <%= escapeHtml(user.getFullName()) %>
                    </h2>

                    <p>
                        <%= escapeHtml(user.getEmail()) %>
                    </p>

                    <div class="profile-navigation">

                        <a href="${pageContext.request.contextPath}/profile"
                           class="active">

                            My Profile

                        </a>

                        <a href="${pageContext.request.contextPath}/my-orders">

                            My Orders

                        </a>

                        <a href="${pageContext.request.contextPath}/cart">

                            Shopping Cart

                        </a>

                    </div>

                </aside>


                <!-- PROFILE FORM -->

                <section class="profile-form-container">

                    <div class="form-heading">

                        <h2>Personal Information</h2>

                        <p>
                            Update your account details below.
                        </p>

                    </div>

                    <form action="${pageContext.request.contextPath}/profile"
                          method="post"
                          class="profile-form">

                        <!-- PERSONAL INFORMATION -->

                        <div class="form-group">

                            <label for="fullName">
                                Full Name *
                            </label>

                            <input type="text"
                                   id="fullName"
                                   name="fullName"
                                   value="<%= escapeHtml(user.getFullName()) %>"
                                   maxlength="100"
                                   required>

                        </div>


                        <div class="form-group">

                            <label for="email">
                                Email Address
                            </label>

                            <input type="email"
                                   id="email"
                                   value="<%= escapeHtml(user.getEmail()) %>"
                                   readonly>

                            <span class="field-note">
                                Your registered email address cannot be changed here.
                            </span>

                        </div>


                        <div class="form-group">

                            <label for="phone">
                                Phone Number *
                            </label>

                            <input type="tel"
                                   id="phone"
                                   name="phone"
                                   value="<%= escapeHtml(user.getPhone()) %>"
                                   maxlength="20"
                                   required>

                        </div>


                        <!-- DELIVERY ADDRESS -->

                        <h3 class="profile-section-title">
                            Delivery Address
                        </h3>


                        <div class="form-group">

                            <label for="addressLine">
                                Address
                            </label>

                            <input type="text"
                                   id="addressLine"
                                   name="addressLine"
                                   value="<%= escapeHtml(user.getAddressLine()) %>"
                                   maxlength="255"
                                   placeholder="House number, street, locality">

                        </div>


                        <div class="form-grid">

                            <div class="form-group">

                                <label for="city">
                                    City *
                                </label>

                                <input type="text"
                                       id="city"
                                       name="city"
                                       value="<%= escapeHtml(user.getCity()) %>"
                                       maxlength="100"
                                       required>

                            </div>

                            <div class="form-group">

                                <label for="state">
                                    State *
                                </label>

                                <input type="text"
                                       id="state"
                                       name="state"
                                       value="<%= escapeHtml(user.getState()) %>"
                                       maxlength="100"
                                       required>

                            </div>

                        </div>


                        <div class="form-group">

                            <label for="pincode">
                                PIN Code *
                            </label>

                            <input type="text"
                                   id="pincode"
                                   name="pincode"
                                   value="<%= escapeHtml(user.getPincode()) %>"
                                   pattern="[0-9]{6}"
                                   maxlength="6"
                                   required>

                        </div>


                        <!-- FORM ACTIONS -->

                        <div class="form-actions">

                            <a href="${pageContext.request.contextPath}/products"
                               class="cancel-btn">

                                CANCEL

                            </a>

                            <button type="submit" class="save-btn">

                                SAVE CHANGES

                            </button>

                        </div>

                    </form>

                </section>

            </div>

        </div>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>