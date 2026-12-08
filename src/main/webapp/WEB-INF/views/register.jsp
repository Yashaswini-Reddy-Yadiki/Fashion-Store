<%@ page contentType="text/html;charset=UTF-8" language="java" %>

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

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Create Account | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <style>
        .register-section {
            min-height: 85vh;
            padding: 56px 20px;
            background: var(--bg);
        }

        .register-container {
            max-width: 640px;
            margin: auto;
            padding: 42px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-lg);
            box-shadow: var(--shadow-md);
        }

        .register-heading {
            text-align: center;
            margin-bottom: 28px;
        }

        .register-heading h1 {
            font-family: var(--font-serif);
            font-size: 34px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 8px;
        }

        .register-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .form-group {
            margin-bottom: 18px;
        }

        .form-group label {
            display: block;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.12em;
            text-transform: uppercase;
            margin-bottom: 7px;
            color: var(--ink);
        }

        .form-group input {
            width: 100%;
            height: 44px;
            padding: 0 14px;
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            background: var(--surface-muted);
            color: var(--ink);
            font-family: var(--font-sans);
            font-size: 14px;
        }

        .form-group input:focus {
            outline: none;
            border-color: var(--oxblood);
            background: var(--surface);
        }

        .register-btn {
            width: 100%;
            padding: 15px;
            border: none;
            border-radius: var(--radius-sm);
            background: var(--oxblood);
            color: var(--surface);
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.16em;
            cursor: pointer;
            margin-top: 10px;
            transition: background 0.25s ease;
        }

        .register-btn:hover {
            background: var(--oxblood-hover);
        }

        .message {
            padding: 12px 14px;
            margin-bottom: 20px;
            border-radius: var(--radius-sm);
            font-size: 13px;
        }

        .error-message {
            background: var(--danger-bg);
            color: var(--danger-ink);
        }

        .success-message {
            background: var(--success-bg);
            color: var(--success-ink);
        }

        .login-link {
            text-align: center;
            margin-top: 24px;
            color: var(--ink-muted);
            font-size: 14px;
        }

        .login-link a {
            color: var(--oxblood);
            font-weight: 700;
            text-decoration: none;
        }

        .login-link a:hover {
            text-decoration: underline;
        }

        @media(max-width: 600px) {
            .register-container {
                padding: 28px 20px;
            }
        }
    </style>
</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="register-section">

        <div class="register-container">

            <div class="register-heading">
                <h1>Create Your Account</h1>
                <p>Join Fashion Store and discover your style.</p>
            </div>

            <% if (request.getAttribute("errorMessage") != null) { %>

                <div class="message error-message">
                    <%= escapeHtml((String) request.getAttribute("errorMessage")) %>
                </div>

            <% } %>

            <% if (request.getAttribute("successMessage") != null) { %>

                <div class="message success-message">
                    <%= escapeHtml((String) request.getAttribute("successMessage")) %>
                </div>

            <% } %>

            <form action="${pageContext.request.contextPath}/register"
                  method="post">

                <div class="form-group">
                    <label for="fullName">Full Name *</label>
                    <input type="text"
                           id="fullName"
                           name="fullName"
                           maxlength="100"
                           placeholder="Enter your full name"
                           required>
                </div>

                <div class="form-group">
                    <label for="email">Email Address *</label>
                    <input type="email"
                           id="email"
                           name="email"
                           maxlength="254"
                           placeholder="Enter your email"
                           required>
                </div>

                <div class="form-group">
                    <label for="phone">Phone Number *</label>
                    <input type="tel"
                           id="phone"
                           name="phone"
                           minlength="10"
                           maxlength="20"
                           placeholder="Enter your phone number"
                           required>
                </div>

                <div class="form-group">
                    <label for="password">Password *</label>
                    <input type="password"
                           id="password"
                           name="password"
                           minlength="8"
                           placeholder="Create a password"
                           required>
                </div>

                <div class="form-group">
                    <label for="confirmPassword">Confirm Password *</label>
                    <input type="password"
                           id="confirmPassword"
                           name="confirmPassword"
                           minlength="8"
                           placeholder="Confirm your password"
                           required>
                </div>

                <div class="form-group">
                    <label for="addressLine">Address</label>
                    <input type="text"
                           id="addressLine"
                           name="addressLine"
                           maxlength="255"
                           placeholder="Enter your address">
                </div>

                <div class="form-group">
                    <label for="city">City *</label>
                    <input type="text"
                           id="city"
                           name="city"
                           maxlength="100"
                           placeholder="Enter your city"
                           required>
                </div>

                <div class="form-group">
                    <label for="state">State *</label>
                    <input type="text"
                           id="state"
                           name="state"
                           maxlength="100"
                           placeholder="Enter your state"
                           required>
                </div>

                <div class="form-group">
                    <label for="pincode">PIN Code *</label>
                    <input type="text"
                           id="pincode"
                           name="pincode"
                           pattern="[0-9]{6}"
                           maxlength="6"
                           placeholder="Enter 6-digit PIN code"
                           required>
                </div>

                <button type="submit" class="register-btn">
                    CREATE ACCOUNT
                </button>

            </form>

            <div class="login-link">
                Already have an account?
                <a href="${pageContext.request.contextPath}/login">
                    Login
                </a>
            </div>

        </div>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>