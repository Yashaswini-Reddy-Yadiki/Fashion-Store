<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.fashionstore.model.Product" %>
<%@ page import="com.fashionstore.model.Category" %>
<%@ page import="com.fashionstore.model.ProductVariant" %>
<%@ page import="com.fashionstore.util.FormatUtil" %>

<%!
    private String escapeHtml(String value) {
        return FormatUtil.escapeHtml(value);
    }
%>

<%
    Product product = (Product) request.getAttribute("product");
    Category category = (Category) request.getAttribute("category");

    List<ProductVariant> variants =
            (List<ProductVariant>) request.getAttribute("variants");

    boolean inWishlist = Boolean.TRUE.equals(request.getAttribute("inWishlist"));
%>

<!DOCTYPE html>
<html lang="en">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>
        <%= product != null ? escapeHtml(product.getProductName()) : "Product Details" %>
        | Fashion Store
    </title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <style>
        .product-detail-page {
            max-width: 1200px;
            margin: 48px auto 72px;
            padding: 0 25px;
        }

        .product-detail-container {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 56px;
            align-items: start;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-lg);
            padding: 36px;
            box-shadow: var(--shadow-sm);
        }

        .detail-image {
            width: 100%;
            height: 540px;
            object-fit: cover;
            border-radius: var(--radius-md);
            background: var(--bg-alt);
            border: 1px solid var(--border);
        }

        .detail-info {
            padding: 12px 0;
        }

        .detail-category {
            color: var(--oxblood);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.2em;
            text-transform: uppercase;
        }

        .detail-info h1 {
            font-family: var(--font-serif);
            font-size: clamp(30px, 3.2vw, 42px);
            font-weight: 600;
            color: var(--ink);
            margin: 12px 0 14px;
            line-height: 1.12;
        }

        .detail-brand {
            color: var(--ink-muted);
            font-size: 14px;
            margin-bottom: 10px;
        }

        .detail-price {
            font-size: 26px;
            font-weight: 700;
            color: var(--ink);
            margin: 22px 0;
            padding: 14px 0;
            border-top: 1px solid var(--border);
            border-bottom: 1px solid var(--border);
        }

        .detail-description {
            color: var(--ink-secondary);
            font-size: 15px;
            line-height: 1.8;
            margin-bottom: 26px;
        }

        .detail-label {
            display: block;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.14em;
            text-transform: uppercase;
            color: var(--ink);
            margin: 18px 0 10px;
        }

        .size-select {
            padding: 12px 14px;
            width: 100%;
            max-width: 260px;
            background: var(--surface-muted);
            color: var(--ink);
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            font-family: var(--font-sans);
            font-size: 14px;
            outline: none;
        }

        .size-select:focus,
        .quantity-input:focus {
            border-color: var(--oxblood);
            background: var(--surface);
        }

        .quantity-input {
            padding: 12px;
            width: 96px;
            background: var(--surface-muted);
            color: var(--ink);
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            font-family: var(--font-sans);
            font-size: 14px;
            outline: none;
        }

        .add-cart-btn {
            display: block;
            width: 100%;
            max-width: 340px;
            padding: 16px;
            margin-top: 28px;
            background: var(--oxblood);
            color: var(--surface);
            border: none;
            border-radius: var(--radius-sm);
            cursor: pointer;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.16em;
            text-transform: uppercase;
            transition: background 0.25s ease, transform 0.2s ease;
            box-shadow: 0 6px 18px rgba(110, 29, 42, 0.18);
        }

        .add-cart-btn:hover {
            background: var(--oxblood-hover);
            transform: translateY(-2px);
        }

        .wishlist-toggle-btn {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            width: 100%;
            max-width: 340px;
            padding: 14px 16px;
            margin-top: 12px;
            background: var(--surface);
            color: var(--ink);
            border: 1px solid var(--border-strong);
            border-radius: var(--radius-sm);
            cursor: pointer;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.14em;
            text-transform: uppercase;
            transition: all 0.25s ease;
        }

        .wishlist-toggle-btn:hover,
        .wishlist-toggle-btn.active {
            border-color: var(--oxblood);
            color: var(--oxblood);
            background: var(--oxblood-soft);
        }

        .out-of-stock {
            color: var(--danger-ink);
            background: var(--danger-bg);
            padding: 12px 16px;
            border-radius: var(--radius-sm);
            margin-top: 20px;
            font-size: 14px;
            font-weight: 600;
            display: inline-block;
        }

        .back-link {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            margin-bottom: 24px;
            color: var(--ink-secondary);
            font-size: 13px;
            font-weight: 600;
            text-decoration: none;
            transition: color 0.2s ease;
        }

        .back-link:hover {
            color: var(--oxblood);
        }

        @media(max-width: 768px) {
            .product-detail-container {
                grid-template-columns: 1fr;
                gap: 28px;
                padding: 22px;
            }

            .detail-image {
                height: 380px;
            }

            .detail-info h1 {
                font-size: 28px;
            }
        }
    </style>
</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="product-detail-page">

        <a href="${pageContext.request.contextPath}/products"
           class="back-link">
            &larr; Back to Shopping
        </a>

        <% if (product != null) { %>

        <div class="product-detail-container">

            <!-- PRODUCT IMAGE -->

            <div>
                <img
                    src="<%= escapeHtml(FormatUtil.resolveImageUrl(product.getImageUrl(), request.getContextPath())) %>"
                    alt="<%= escapeHtml(product.getProductName()) %>"
                    class="detail-image">
            </div>

            <!-- PRODUCT INFORMATION -->

            <div class="detail-info">

                <% if (category != null) { %>
                    <span class="detail-category">
                        <%= escapeHtml(category.getCategoryName()) %>
                    </span>
                <% } %>

                <h1>
                    <%= escapeHtml(product.getProductName()) %>
                </h1>

                <p class="detail-brand">
                    Brand: <%= escapeHtml(product.getBrand()) %>
                </p>

                <p>
                    Colour: <strong>
                        <%= escapeHtml(product.getColour()) %>
                    </strong>
                </p>

                <div class="detail-price">
                    &#8377;<%= FormatUtil.formatPrice(product.getPrice()) %>
                </div>

                <p class="detail-description">
                    <%= escapeHtml(product.getDescription()) %>
                </p>

                <% if (variants != null && !variants.isEmpty()) { %>

                    <form action="${pageContext.request.contextPath}/cart/add"
                          method="post">

                        <input type="hidden"
                               name="productId"
                               value="<%= product.getProductId() %>">

                        <label class="detail-label" for="variantId">
                            SELECT SIZE
                        </label>

                        <select name="variantId"
                                id="variantId"
                                class="size-select"
                                required>

                            <option value="">Choose your size</option>

                            <% for (ProductVariant variant : variants) { %>

                                <option value="<%= variant.getVariantId() %>"
                                        data-stock="<%= variant.getStockQuantity() %>">
                                    <%= escapeHtml(variant.getSize()) %>
                                    (Stock: <%= variant.getStockQuantity() %>)
                                </option>

                            <% } %>

                        </select>

                        <label class="detail-label" for="quantity">
                            QUANTITY
                        </label>

                        <input type="number"
                               id="quantity"
                               name="quantity"
                               class="quantity-input"
                               value="1"
                               min="1"
                               required>

                        <button type="submit" class="add-cart-btn">
                            ADD TO CART
                        </button>

                    </form>

                <% } else { %>

                    <p class="out-of-stock">
                        Currently unavailable in all sizes.
                    </p>

                <% } %>

                <form action="${pageContext.request.contextPath}/wishlist/toggle"
                      method="post">
                    <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                    <input type="hidden" name="redirectTo" value="${pageContext.request.contextPath}/product?id=<%= product.getProductId() %>">
                    <button type="submit"
                            class="wishlist-toggle-btn <%= inWishlist ? "active" : "" %>">
                        <svg xmlns="http://www.w3.org/2000/svg"
                             width="16"
                             height="16"
                             viewBox="0 0 24 24"
                             fill="<%= inWishlist ? "currentColor" : "none" %>"
                             stroke="currentColor"
                             stroke-width="2"
                             stroke-linecap="round"
                             stroke-linejoin="round">
                            <path d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z"></path>
                        </svg>
                        <span><%= inWishlist ? "SAVED IN WISHLIST" : "ADD TO WISHLIST" %></span>
                    </button>
                </form>

            </div>

        </div>

        <% } else { %>

            <h2>Product not found.</h2>

            <a href="${pageContext.request.contextPath}/products">
                Continue Shopping
            </a>

        <% } %>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

    <script>
        (function () {
            const sizeSelect = document.getElementById("variantId");
            const quantityInput = document.getElementById("quantity");
            if (!sizeSelect || !quantityInput) return;

            function syncMaxStock() {
                const selectedOption = sizeSelect.options[sizeSelect.selectedIndex];
                const stock = selectedOption ? parseInt(selectedOption.getAttribute("data-stock"), 10) : NaN;
                if (!isNaN(stock) && stock > 0) {
                    quantityInput.max = String(stock);
                    const currentVal = parseInt(quantityInput.value, 10);
                    if (!isNaN(currentVal) && currentVal > stock) {
                        quantityInput.value = String(stock);
                    }
                } else {
                    quantityInput.removeAttribute("max");
                }
            }

            sizeSelect.addEventListener("change", syncMaxStock);
            syncMaxStock();
        })();
    </script>

</body>
</html>