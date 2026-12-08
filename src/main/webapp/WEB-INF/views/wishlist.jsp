<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.Collections" %>
<%@ page import="com.fashionstore.model.Product" %>
<%@ page import="com.fashionstore.util.FormatUtil" %>

<%
    List<Product> wishlistProducts =
        (List<Product>) request.getAttribute("wishlistProducts");
    if (wishlistProducts == null) {
        wishlistProducts = Collections.emptyList();
    }

    Map<Integer, String> categoryNames =
        (Map<Integer, String>) request.getAttribute("categoryNames");
    if (categoryNames == null) {
        categoryNames = Collections.emptyMap();
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>My Wishlist | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/home.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <style>
        .wishlist-page {
            max-width: 1250px;
            min-height: 70vh;
            margin: 48px auto 72px;
            padding: 0 25px;
            color: var(--ink);
        }

        .wishlist-heading {
            display: flex;
            justify-content: space-between;
            align-items: flex-end;
            gap: 20px;
            flex-wrap: wrap;
            margin-bottom: 32px;
            padding-bottom: 18px;
            border-bottom: 1px solid var(--border);
        }

        .wishlist-heading h1 {
            font-family: var(--font-serif);
            font-size: 36px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 6px;
        }

        .wishlist-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .wishlist-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 24px;
        }

        .wishlist-card {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            overflow: hidden;
            box-shadow: var(--shadow-sm);
            display: flex;
            flex-direction: column;
            transition: transform 0.25s ease, box-shadow 0.25s ease;
        }

        .wishlist-card:hover {
            transform: translateY(-4px);
            box-shadow: var(--shadow-md);
        }

        .wishlist-image-link {
            display: block;
            width: 100%;
            height: 300px;
            background: var(--bg-alt);
            overflow: hidden;
        }

        .wishlist-image-link img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
            transition: transform 0.45s ease;
        }

        .wishlist-card:hover .wishlist-image-link img {
            transform: scale(1.04);
        }

        .wishlist-info {
            padding: 20px;
            display: flex;
            flex-direction: column;
            flex: 1;
        }

        .wishlist-category {
            font-size: 10px;
            font-weight: 700;
            letter-spacing: 0.18em;
            text-transform: uppercase;
            color: var(--oxblood);
        }

        .wishlist-info h3 {
            font-family: var(--font-serif);
            font-size: 21px;
            font-weight: 600;
            margin: 8px 0 6px;
            line-height: 1.25;
        }

        .wishlist-info h3 a {
            color: var(--ink);
            text-decoration: none;
        }

        .wishlist-info h3 a:hover {
            color: var(--oxblood);
        }

        .wishlist-meta {
            color: var(--ink-muted);
            font-size: 13px;
            margin-bottom: 12px;
        }

        .wishlist-price {
            font-size: 18px;
            font-weight: 700;
            color: var(--ink);
            margin-bottom: 18px;
        }

        .wishlist-actions {
            margin-top: auto;
            display: grid;
            grid-template-columns: 1fr auto;
            gap: 10px;
        }

        .wishlist-view-btn {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            padding: 12px 14px;
            background: var(--oxblood);
            color: var(--surface);
            text-decoration: none;
            border-radius: var(--radius-sm);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.14em;
            text-transform: uppercase;
            transition: background 0.25s ease;
        }

        .wishlist-view-btn:hover {
            background: var(--oxblood-hover);
        }

        .wishlist-remove-btn {
            padding: 12px 16px;
            background: var(--surface-muted);
            color: var(--danger-ink);
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.1em;
            text-transform: uppercase;
            cursor: pointer;
            transition: all 0.2s ease;
        }

        .wishlist-remove-btn:hover {
            background: var(--danger-bg);
            border-color: var(--danger-ink);
        }

        .empty-wishlist {
            text-align: center;
            padding: 76px 24px;
            border: 1px solid var(--border);
            border-radius: var(--radius-lg);
            background: var(--surface);
            box-shadow: var(--shadow-sm);
        }

        .empty-wishlist h2 {
            font-family: var(--font-serif);
            font-size: 30px;
            margin: 0 0 10px;
            color: var(--ink);
        }

        .empty-wishlist p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0 0 26px;
        }

        @media (max-width: 950px) {
            .wishlist-grid {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
        }

        @media (max-width: 600px) {
            .wishlist-grid {
                grid-template-columns: 1fr;
            }
        }
    </style>

</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="wishlist-page">

        <div class="wishlist-heading">
            <div>
                <h1>My Wishlist</h1>
                <p>Save your favourite pieces and come back anytime.</p>
            </div>
            <p><strong><%= wishlistProducts.size() %></strong> saved item<%= wishlistProducts.size() == 1 ? "" : "s" %></p>
        </div>

        <% if (wishlistProducts.isEmpty()) { %>

            <div class="empty-wishlist">
                <h2>Your Wishlist is Empty</h2>
                <p>Tap the heart icon on any product to save it here for later.</p>
                <a href="${pageContext.request.contextPath}/products" class="primary-btn">
                    EXPLORE COLLECTION
                </a>
            </div>

        <% } else { %>

            <div class="wishlist-grid">

                <% for (Product product : wishlistProducts) { %>
                    <% String categoryName = categoryNames.get(product.getCategoryId()); %>
                    <% String productUrl = request.getContextPath() + "/product?id=" + product.getProductId(); %>
                    <% String imageUrl = FormatUtil.resolveImageUrl(product.getImageUrl(), request.getContextPath()); %>

                    <article class="wishlist-card">

                        <a href="<%= productUrl %>" class="wishlist-image-link">
                            <% if (!imageUrl.isEmpty()) { %>
                                <img src="<%= FormatUtil.escapeHtml(imageUrl) %>"
                                     alt="<%= FormatUtil.escapeHtml(product.getProductName()) %>">
                            <% } else { %>
                                <div class="image-placeholder">FASHION</div>
                            <% } %>
                        </a>

                        <div class="wishlist-info">
                            <span class="wishlist-category">
                                <%= FormatUtil.escapeHtml(categoryName == null ? "FASHION" : categoryName) %>
                            </span>

                            <h3>
                                <a href="<%= productUrl %>">
                                    <%= FormatUtil.escapeHtml(product.getProductName()) %>
                                </a>
                            </h3>

                            <p class="wishlist-meta">
                                <%= FormatUtil.escapeHtml(product.getBrand()) %> &bull; <%= FormatUtil.escapeHtml(product.getColour()) %>
                            </p>

                            <div class="wishlist-price">
                                &#8377;<%= FormatUtil.formatPrice(product.getPrice()) %>
                            </div>

                            <div class="wishlist-actions">
                                <a href="<%= productUrl %>" class="wishlist-view-btn">
                                    SELECT SIZE
                                </a>

                                <form action="${pageContext.request.contextPath}/wishlist/toggle"
                                      method="post">
                                    <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                    <input type="hidden" name="action" value="remove">
                                    <input type="hidden" name="redirectTo" value="${pageContext.request.contextPath}/wishlist">
                                    <button type="submit" class="wishlist-remove-btn">
                                        Remove
                                    </button>
                                </form>
                            </div>
                        </div>

                    </article>

                <% } %>

            </div>

        <% } %>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>

</html>
