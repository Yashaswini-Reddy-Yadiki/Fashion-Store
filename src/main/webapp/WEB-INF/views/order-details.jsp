<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.fashionstore.model.Order" %>
<%@ page import="com.fashionstore.model.OrderItem" %>
<%@ page import="com.fashionstore.model.Product" %>
<%@ page import="com.fashionstore.model.ProductVariant" %>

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
    Order order = (Order) request.getAttribute("order");

    List<OrderItem> orderItems =
        (List<OrderItem>) request.getAttribute("orderItems");

    Map<Integer, ProductVariant> variants =
        (Map<Integer, ProductVariant>) request.getAttribute("variants");

    Map<Integer, Product> products =
        (Map<Integer, Product>) request.getAttribute("products");

    String status = order.getOrderStatus();

    String[] statuses = {
        "PLACED", "CONFIRMED", "SHIPPED", "DELIVERED"
    };

    int currentStep = -1;

    for (int i = 0; i < statuses.length; i++) {
        if (statuses[i].equalsIgnoreCase(status)) {
            currentStep = i;
            break;
        }
    }

    BigDecimal totalAmount = order.getTotalAmount();
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Order Details | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <style>
        .order-details-page {
            max-width: 1150px;
            margin: 48px auto 72px;
            padding: 0 25px;
            color: var(--ink);
        }

        .page-heading {
            margin-bottom: 28px;
            padding-bottom: 16px;
            border-bottom: 1px solid var(--border);
        }

        .page-heading h1 {
            font-family: var(--font-serif);
            font-size: 34px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 6px;
        }

        .page-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .back-link {
            display: inline-block;
            margin-bottom: 20px;
            color: var(--ink-secondary);
            font-size: 13px;
            font-weight: 600;
            text-decoration: none;
        }

        .back-link:hover {
            color: var(--oxblood);
        }

        .order-details-card {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            box-shadow: var(--shadow-sm);
            margin-bottom: 24px;
            overflow: hidden;
        }

        .card-heading {
            padding: 18px 24px;
            background: var(--surface-muted);
            border-bottom: 1px solid var(--border);
        }

        .card-heading h2 {
            font-family: var(--font-serif);
            font-size: 22px;
            font-weight: 600;
            color: var(--ink);
            margin: 0;
        }

        .card-content {
            padding: 24px;
        }

        .order-info-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 24px;
        }

        .info-item span {
            display: block;
            color: var(--ink-muted);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.12em;
            margin-bottom: 6px;
        }

        .info-item strong {
            font-size: 15px;
            color: var(--ink);
            word-break: break-word;
        }

        .status-badge {
            display: inline-block;
            padding: 6px 14px;
            border-radius: 999px;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.08em;
            background: var(--warn-bg);
            color: var(--warn-ink);
        }

        .status-delivered {
            background: var(--success-bg);
            color: var(--success-ink);
        }

        .status-cancelled {
            background: var(--danger-bg);
            color: var(--danger-ink);
        }

        .status-shipped {
            background: var(--info-bg);
            color: var(--info-ink);
        }

        .tracking-timeline {
            display: flex;
            justify-content: space-between;
            position: relative;
            margin: 28px 10px 12px;
        }

        .tracking-timeline::before {
            content: "";
            position: absolute;
            top: 16px;
            left: 0;
            right: 0;
            height: 2px;
            background: var(--border);
        }

        .tracking-step {
            position: relative;
            z-index: 1;
            flex: 1;
            text-align: center;
        }

        .tracking-circle {
            width: 34px;
            height: 34px;
            border-radius: 50%;
            background: var(--surface-muted);
            border: 1px solid var(--border);
            color: var(--ink-muted);
            margin: 0 auto 10px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 13px;
            font-weight: 700;
        }

        .tracking-step.completed .tracking-circle {
            background: var(--oxblood);
            border-color: var(--oxblood);
            color: var(--surface);
        }

        .tracking-step span {
            font-size: 11px;
            letter-spacing: 0.08em;
            color: var(--ink-muted);
        }

        .tracking-step.completed span {
            color: var(--ink);
            font-weight: 700;
        }

        .order-product {
            display: flex;
            gap: 20px;
            padding: 18px 0;
            border-bottom: 1px solid var(--border);
        }

        .order-product:last-child {
            border-bottom: none;
        }

        .order-product-image {
            width: 110px;
            height: 130px;
            object-fit: cover;
            border-radius: var(--radius-sm);
            background: var(--bg-alt);
            border: 1px solid var(--border);
        }

        .product-information {
            flex: 1;
        }

        .product-information h3 {
            font-family: var(--font-serif);
            font-size: 20px;
            margin: 2px 0 10px;
            color: var(--ink);
        }

        .product-information p {
            font-size: 13px;
            color: var(--ink-muted);
            margin: 5px 0;
        }

        .product-total {
            font-size: 16px;
            font-weight: 700;
            color: var(--ink);
            margin-top: 10px;
        }

        .delivery-address {
            color: var(--ink-secondary);
            font-size: 14px;
            line-height: 1.85;
        }

        .delivery-address strong {
            color: var(--ink);
        }

        .payment-summary {
            display: flex;
            justify-content: space-between;
            padding: 10px 0;
            font-size: 14px;
            color: var(--ink-secondary);
        }

        .payment-total {
            display: flex;
            justify-content: space-between;
            border-top: 1px solid var(--border);
            padding-top: 18px;
            margin-top: 14px;
            font-size: 20px;
            font-weight: 700;
            color: var(--ink);
        }

        .back-orders-btn {
            display: inline-block;
            padding: 14px 26px;
            background: var(--oxblood);
            color: var(--surface);
            text-decoration: none;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.14em;
            border-radius: var(--radius-sm);
            margin-top: 8px;
            transition: background 0.25s ease;
        }

        .back-orders-btn:hover {
            background: var(--oxblood-hover);
        }

        @media(max-width: 700px) {
            .order-info-grid {
                grid-template-columns: repeat(2, 1fr);
            }

            .tracking-step span {
                font-size: 10px;
            }

            .tracking-timeline {
                margin-left: 0;
                margin-right: 0;
            }
        }

        @media(max-width: 480px) {
            .order-details-page {
                padding: 0 15px;
            }

            .card-content {
                padding: 18px;
            }

            .order-product-image {
                width: 85px;
                height: 110px;
            }

            .order-info-grid {
                grid-template-columns: 1fr 1fr;
                gap: 18px;
            }
        }
    </style>

</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="order-details-page">

        <a href="${pageContext.request.contextPath}/my-orders"
           class="back-link">

            &larr; Back to My Orders

        </a>

        <div class="page-heading">

            <h1>Order Details</h1>

            <p>View your purchase information and delivery details.</p>

        </div>


        <!-- ORDER INFORMATION -->

        <section class="order-details-card">

            <div class="card-heading">
                <h2>Order Information</h2>
            </div>

            <div class="card-content">

                <div class="order-info-grid">

                    <div class="info-item">

                        <span>ORDER NUMBER</span>

                        <strong>
                            <%= escapeHtml(order.getOrderNumber()) %>
                        </strong>

                    </div>

                    <div class="info-item">

                        <span>ORDER DATE</span>

                        <strong>
                            <%= order.getOrderDate() != null
                                ? order.getOrderDate().toString()
                                : "Not available" %>
                        </strong>

                    </div>

                    <div class="info-item">

                        <span>ORDER STATUS</span>

                        <strong>
                            <span class="status-badge
                                <%= "DELIVERED".equalsIgnoreCase(status)
                                    ? "status-delivered" : "" %>
                                <%= "CANCELLED".equalsIgnoreCase(status)
                                    ? "status-cancelled" : "" %>
                                <%= "SHIPPED".equalsIgnoreCase(status)
                                    ? "status-shipped" : "" %>">

                                <%= escapeHtml(status) %>

                            </span>
                        </strong>

                    </div>

                </div>

            </div>

        </section>


        <!-- ORDER TRACKING -->

        <section class="order-details-card">

            <div class="card-heading">
                <h2>Order Tracking</h2>
            </div>

            <div class="card-content">

                <% if ("CANCELLED".equalsIgnoreCase(status)) { %>

                    <p style="color:#b42318;font-weight:bold;">
                        This order has been cancelled.
                    </p>

                <% } else { %>

                    <div class="tracking-timeline">

                        <% for (int i = 0; i < statuses.length; i++) { %>

                            <div class="tracking-step
                                <%= i <= currentStep ? "completed" : "" %>">

                                <div class="tracking-circle">

                                    <% if (i <= currentStep) { %>
                                        &#10003;
                                    <% } else { %>
                                        <%= i + 1 %>
                                    <% } %>

                                </div>

                                <span>
                                    <%= statuses[i] %>
                                </span>

                            </div>

                        <% } %>

                    </div>

                <% } %>

            </div>

        </section>


        <!-- ORDERED PRODUCTS -->

        <section class="order-details-card">

            <div class="card-heading">
                <h2>Ordered Products</h2>
            </div>

            <div class="card-content">

                <% if (orderItems != null && !orderItems.isEmpty()) { %>

                    <% for (OrderItem item : orderItems) {

                        int variantId = item.getVariantId();

                        ProductVariant variant = variants.get(variantId);

                        Product product = products.get(variantId);

                    %>

                        <div class="order-product">

                            <% if (product != null) { %>

                                <img
                                    src="${pageContext.request.contextPath}/<%= escapeHtml(product.getImageUrl()) %>"
                                    alt="<%= escapeHtml(product.getProductName()) %>"
                                    class="order-product-image">

                            <% } %>

                            <div class="product-information">

                                <h3>
                                    <%= product != null
                                        ? escapeHtml(product.getProductName())
                                        : "Product unavailable" %>
                                </h3>

                                <% if (product != null) { %>

                                    <p>
                                        Brand:
                                        <%= escapeHtml(product.getBrand()) %>
                                    </p>

                                    <p>
                                        Colour:
                                        <%= escapeHtml(product.getColour()) %>
                                    </p>

                                <% } %>

                                <% if (variant != null) { %>

                                    <p>
                                        Size:
                                        <strong>
                                            <%= escapeHtml(variant.getSize()) %>
                                        </strong>
                                    </p>

                                <% } %>

                                <p>
                                    Quantity:
                                    <%= item.getQuantity() %>
                                </p>

                                <p>
                                    Unit Price:
                                    &#8377;<%= item.getUnitPrice().toPlainString() %>
                                </p>

                                <div class="product-total">

                                    Item Total:
                                    &#8377;<%= item.getUnitPrice()
                                        .multiply(BigDecimal.valueOf(item.getQuantity()))
                                        .toPlainString() %>

                                </div>

                            </div>

                        </div>

                    <% } %>

                <% } else { %>

                    <p>No product details available.</p>

                <% } %>

            </div>

        </section>


        <!-- DELIVERY ADDRESS -->

        <section class="order-details-card">

            <div class="card-heading">
                <h2>Delivery Address</h2>
            </div>

            <div class="card-content">

                <div class="delivery-address">

                    <strong>
                        <%= escapeHtml(order.getShippingName()) %>
                    </strong>

                    <br>

                    <%= escapeHtml(order.getShippingPhone()) %>

                    <br>

                    <%= escapeHtml(order.getShippingAddressLine()) %>

                    <br>

                    <%= escapeHtml(order.getShippingCity()) %>,
                    <%= escapeHtml(order.getShippingState()) %>

                    <br>

                    PIN Code:
                    <%= escapeHtml(order.getShippingPincode()) %>

                </div>

            </div>

        </section>


        <!-- PAYMENT SUMMARY -->

        <section class="order-details-card">

            <div class="card-heading">
                <h2>Payment Summary</h2>
            </div>

            <div class="card-content">

                <div class="payment-summary">

                    <span>Payment Method</span>

                    <strong>
                        <%= escapeHtml(order.getPaymentMethod()) %>
                    </strong>

                </div>

                <div class="payment-summary">

                    <span>Shipping</span>

                    <strong>Free</strong>

                </div>

                <div class="payment-total">

                    <span>Total Amount</span>

                    <span>
                        &#8377;<%= totalAmount.toPlainString() %>
                    </span>

                </div>

            </div>

        </section>


        <a href="${pageContext.request.contextPath}/my-orders"
           class="back-orders-btn">

            BACK TO MY ORDERS

        </a>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>