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

    <title>Login | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <style>
        .login-section {
            min-height: 75vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 60px 20px;
            background: var(--bg);
        }

        .login-container {
            width: 100%;
            max-width: 450px;
            background: var(--surface);
            border: 1px solid var(--border);
            padding: 44px;
            border-radius: var(--radius-lg);
            box-shadow: var(--shadow-md);
        }

        .login-heading {
            text-align: center;
            margin-bottom: 28px;
        }

        .login-heading h1 {
            font-family: var(--font-serif);
            font-size: 34px;
            font-weight: 600;
            margin: 0 0 8px;
            color: var(--ink);
        }

        .login-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .form-group {
            margin-bottom: 20px;
        }

        .form-group label {
            display: block;
            margin-bottom: 8px;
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

        .login-btn {
            width: 100%;
            padding: 15px;
            background: var(--oxblood);
            color: var(--surface);
            border: none;
            border-radius: var(--radius-sm);
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.16em;
            cursor: pointer;
            margin-top: 8px;
            transition: background 0.25s ease;
        }

        .login-btn:hover {
            background: var(--oxblood-hover);
        }

        .error-message {
            padding: 12px 14px;
            margin-bottom: 20px;
            border-radius: var(--radius-sm);
            background: var(--danger-bg);
            color: var(--danger-ink);
            font-size: 13px;
        }

        .register-link {
            text-align: center;
            margin-top: 24px;
            color: var(--ink-muted);
            font-size: 14px;
        }

        .register-link a {
            color: var(--oxblood);
            font-weight: 700;
            text-decoration: none;
        }

        .register-link a:hover {
            text-decoration: underline;
        }

        @media(max-width: 500px) {
            .login-container {
                padding: 30px 22px;
            }
        }
    </style>
</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="login-section">

        <div class="login-container">

            <div class="login-heading">
                <h1>Welcome Back</h1>
                <p>Login to continue shopping with Fashion Store.</p>
            </div>

            <% if (request.getAttribute("errorMessage") != null) { %>

                <div class="error-message">
                    <%= escapeHtml(
                        (String) request.getAttribute("errorMessage")
                    ) %>
                </div>

            <% } %>

            <form action="${pageContext.request.contextPath}/login"
                  method="post">

                <div class="form-group">

                    <label for="email">Email Address</label>

                    <input type="email"
                           id="email"
                           name="email"
                           placeholder="Enter your email"
                           maxlength="254"
                           autocomplete="email"
                           required>

                </div>

                <div class="form-group">

                    <label for="password">Password</label>

                    <input type="password"
                           id="password"
                           name="password"
                           placeholder="Enter your password"
                           autocomplete="current-password"
                           required>

                </div>

                <button type="submit" class="login-btn">
                    LOGIN
                </button>

            </form>

            <div class="register-link">
                Don't have an account?
                <a href="${pageContext.request.contextPath}/register">
                    Create Account
                </a>
            </div>

        </div>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>