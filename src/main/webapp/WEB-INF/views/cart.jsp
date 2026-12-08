<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.fashionstore.model.CartDisplayItem" %>
<%@ page import="com.fashionstore.util.FormatUtil" %>

<%!
    private String escapeHtml(String value) {
        return FormatUtil.escapeHtml(value);
    }
%>

<%
    List<CartDisplayItem> cartDisplayItems =
        (List<CartDisplayItem>) request.getAttribute("cartDisplayItems");

    BigDecimal subtotal =
        (BigDecimal) request.getAttribute("subtotal");

    if (subtotal == null) {
        subtotal = BigDecimal.ZERO;
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Shopping Cart | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/home.css?v=6">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <style>
        .cart-page {
            max-width: 1250px;
            min-height: 70vh;
            margin: 48px auto 72px;
            padding: 0 25px;
            color: var(--ink);
        }

        .cart-heading {
            margin-bottom: 32px;
            padding-bottom: 18px;
            border-bottom: 1px solid var(--border);
        }

        .cart-heading h1 {
            font-family: var(--font-serif);
            font-size: 36px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 6px;
        }

        .cart-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .cart-layout {
            display: grid;
            grid-template-columns: 1fr 360px;
            gap: 32px;
            align-items: start;
        }

        .cart-items {
            display: flex;
            flex-direction: column;
            gap: 18px;
        }

        .cart-item-card {
            display: flex;
            gap: 22px;
            padding: 22px;
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            background: var(--surface);
            box-shadow: var(--shadow-sm);
        }

        .cart-product-image {
            width: 145px;
            height: 175px;
            object-fit: cover;
            border-radius: var(--radius-sm);
            background: var(--bg-alt);
            border: 1px solid var(--border);
        }

        .cart-product-info {
            flex: 1;
        }

        .cart-product-info h3 {
            font-family: var(--font-serif);
            font-size: 22px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 8px;
        }

        .cart-product-info h3 a {
            color: inherit;
            text-decoration: none;
            transition: color 0.2s ease;
        }

        .cart-product-info h3 a:hover {
            color: var(--oxblood);
        }

        .cart-product-info p {
            color: var(--ink-muted);
            font-size: 13px;
            margin: 5px 0;
        }

        .cart-product-price {
            font-size: 17px;
            font-weight: 700;
            color: var(--ink);
            margin-top: 12px;
        }

        .cart-actions {
            display: flex;
            align-items: center;
            gap: 10px;
            flex-wrap: wrap;
            margin-top: 16px;
        }

        .cart-actions form {
            display: inline-flex;
            align-items: center;
            gap: 8px;
        }

        .cart-quantity {
            width: 72px;
            height: 38px;
            padding: 0 10px;
            background: var(--surface-muted);
            color: var(--ink);
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            font-family: var(--font-sans);
            font-size: 13px;
        }

        .update-btn {
            height: 38px;
            padding: 0 16px;
            background: var(--ink);
            color: var(--surface);
            border: none;
            border-radius: var(--radius-sm);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.1em;
            cursor: pointer;
            transition: background 0.2s ease;
        }

        .update-btn:hover {
            background: var(--oxblood);
        }

        .remove-btn {
            height: 38px;
            padding: 0 14px;
            color: var(--oxblood);
            background: var(--surface);
            border: 1px solid var(--border-strong);
            border-radius: var(--radius-sm);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.1em;
            cursor: pointer;
            transition: all 0.2s ease;
        }

        .remove-btn:hover {
            background: var(--oxblood-soft);
            border-color: var(--oxblood);
        }

        .cart-summary {
            padding: 28px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            box-shadow: var(--shadow-sm);
            position: sticky;
            top: 90px;
        }

        .cart-summary h2 {
            font-family: var(--font-serif);
            font-size: 24px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 20px;
            padding-bottom: 14px;
            border-bottom: 1px solid var(--border);
        }

        .summary-row {
            display: flex;
            justify-content: space-between;
            margin: 14px 0;
            font-size: 14px;
            color: var(--ink-secondary);
        }

        .summary-total {
            display: flex;
            justify-content: space-between;
            border-top: 1px solid var(--border);
            padding-top: 18px;
            margin-top: 18px;
            font-size: 19px;
            font-weight: 700;
            color: var(--ink);
        }

        .checkout-btn {
            display: block;
            width: 100%;
            padding: 15px;
            margin-top: 22px;
            text-align: center;
            text-decoration: none;
            color: var(--surface);
            background: var(--oxblood);
            border-radius: var(--radius-sm);
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.14em;
            border: none;
            transition: background 0.25s ease;
        }

        .checkout-btn:hover {
            background: var(--oxblood-hover);
        }

        .continue-shopping {
            display: block;
            margin-top: 16px;
            text-align: center;
            color: var(--ink-secondary);
            font-size: 13px;
            font-weight: 600;
            text-decoration: none;
        }

        .continue-shopping:hover {
            color: var(--oxblood);
        }

        .empty-cart {
            text-align: center;
            padding: 76px 24px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            box-shadow: var(--shadow-sm);
        }

        .empty-cart h2 {
            font-family: var(--font-serif);
            font-size: 30px;
            margin-bottom: 10px;
        }

        .empty-cart p {
            color: var(--ink-muted);
            margin-bottom: 24px;
        }

        .empty-cart a {
            display: inline-block;
            padding: 14px 28px;
            background: var(--oxblood);
            color: var(--surface);
            border-radius: var(--radius-sm);
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.14em;
            text-decoration: none;
        }

        .empty-cart a:hover {
            background: var(--oxblood-hover);
        }

        .stock-warning {
            color: var(--danger-ink) !important;
            font-size: 13px;
            font-weight: 600;
        }

        @media(max-width: 850px) {
            .cart-layout {
                grid-template-columns: 1fr;
            }

            .cart-summary {
                position: static;
            }
        }

        @media(max-width: 550px) {
            .cart-item-card {
                flex-direction: column;
            }

            .cart-product-image {
                width: 100%;
                height: 240px;
            }
        }
    </style>

</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="cart-page">

        <div class="cart-heading">

            <h1>Shopping Cart</h1>

            <p>Review your selected products before checkout.</p>

        </div>

        <% if (cartDisplayItems != null && !cartDisplayItems.isEmpty()) { %>

            <div class="cart-layout">

                <!-- CART ITEMS -->

                <section class="cart-items">

                    <% for (CartDisplayItem item : cartDisplayItems) { %>
                        <% String cartProductUrl = request.getContextPath() + "/product?id=" + item.getProduct().getProductId(); %>
                        <% String cartImageUrl = FormatUtil.resolveImageUrl(item.getProduct().getImageUrl(), request.getContextPath()); %>

                        <article class="cart-item-card">

                            <!-- Product Image -->

                            <a href="<%= cartProductUrl %>">
                                <img
                                    src="<%= escapeHtml(cartImageUrl) %>"
                                    alt="<%= escapeHtml(item.getProduct().getProductName()) %>"
                                    class="cart-product-image">
                            </a>

                            <!-- Product Information -->

                            <div class="cart-product-info">

                                <h3>
                                    <a href="<%= cartProductUrl %>">
                                        <%= escapeHtml(item.getProduct().getProductName()) %>
                                    </a>
                                </h3>

                                <p>
                                    Brand:
                                    <%= escapeHtml(item.getProduct().getBrand()) %>
                                </p>

                                <p>
                                    Colour:
                                    <%= escapeHtml(item.getProduct().getColour()) %>
                                </p>

                                <p>
                                    Size:
                                    <strong>
                                        <%= escapeHtml(item.getVariant().getSize()) %>
                                    </strong>
                                </p>

                                <p>
                                    Available Stock:
                                    <%= item.getVariant().getStockQuantity() %>
                                </p>

                                <div class="cart-product-price">
                                    &#8377;<%= FormatUtil.formatPrice(item.getProduct().getPrice()) %>
                                </div>

                                <div class="cart-actions">

                                    <!-- Update Quantity -->

                                    <form action="${pageContext.request.contextPath}/cart/update"
                                          method="post">

                                        <input type="hidden"
                                               name="cartItemId"
                                               value="<%= item.getCartItem().getCartItemId() %>">

                                        <input type="number"
                                               name="quantity"
                                               class="cart-quantity"
                                               value="<%= item.getCartItem().getQuantity() %>"
                                               min="1"
                                               max="<%= item.getVariant().getStockQuantity() %>"
                                               required>

                                        <button type="submit" class="update-btn">
                                            UPDATE
                                        </button>

                                    </form>

                                    <!-- Remove Product -->

                                    <form action="${pageContext.request.contextPath}/cart/remove"
                                          method="post">

                                        <input type="hidden"
                                               name="cartItemId"
                                               value="<%= item.getCartItem().getCartItemId() %>">

                                        <button type="submit" class="remove-btn">
                                            REMOVE
                                        </button>

                                    </form>

                                </div>

                                <p class="cart-product-price">
                                    Item Total:
                                    &#8377;<%= FormatUtil.formatPrice(item.getLineTotal()) %>
                                </p>

                                <% if (item.getCartItem().getQuantity()
                                        > item.getVariant().getStockQuantity()) { %>

                                    <p class="stock-warning">
                                        Requested quantity exceeds current stock.
                                    </p>

                                <% } %>

                            </div>

                        </article>

                    <% } %>

                </section>


                <!-- CART SUMMARY -->

                <aside class="cart-summary">

                    <h2>Order Summary</h2>

                    <div class="summary-row">

                        <span>Number of Products</span>

                        <strong><%= cartDisplayItems.size() %></strong>

                    </div>

                    <div class="summary-row">

                        <span>Shipping</span>

                        <strong>Free</strong>

                    </div>

                    <div class="summary-total">

                        <span>Subtotal</span>

                        <span>
                            &#8377;<%= FormatUtil.formatPrice(subtotal) %>
                        </span>

                    </div>

                    <a href="${pageContext.request.contextPath}/checkout"
                       class="checkout-btn">

                        PROCEED TO CHECKOUT

                    </a>

                    <a href="${pageContext.request.contextPath}/products"
                       class="continue-shopping">

                        &#8592; Continue Shopping

                    </a>

                </aside>

            </div>

        <% } else { %>

            <!-- EMPTY CART -->

            <div class="empty-cart">

                <h2>Your Cart is Empty</h2>

                <p>
                    Looks like you haven't added anything to your cart yet.
                </p>

                <a href="${pageContext.request.contextPath}/products">
                    START SHOPPING
                </a>

            </div>

        <% } %>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>