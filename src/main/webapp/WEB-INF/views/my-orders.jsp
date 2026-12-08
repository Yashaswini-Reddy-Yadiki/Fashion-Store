<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="com.fashionstore.model.Order" %>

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
    List<Order> orders =
        (List<Order>) request.getAttribute("orders");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>My Orders | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <style>
        .orders-page {
            min-height: 75vh;
            max-width: 1150px;
            margin: 48px auto 72px;
            padding: 0 25px;
            color: var(--ink);
        }

        .orders-heading {
            margin-bottom: 32px;
            padding-bottom: 18px;
            border-bottom: 1px solid var(--border);
        }

        .orders-heading h1 {
            font-family: var(--font-serif);
            font-size: 36px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 6px;
        }

        .orders-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .order-list {
            display: flex;
            flex-direction: column;
            gap: 20px;
        }

        .order-card {
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            background: var(--surface);
            box-shadow: var(--shadow-sm);
            overflow: hidden;
        }

        .order-card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 20px;
            flex-wrap: wrap;
            padding: 18px 24px;
            background: var(--surface-muted);
            border-bottom: 1px solid var(--border);
        }

        .order-number {
            font-size: 15px;
            font-weight: 700;
            color: var(--ink);
        }

        .order-date {
            color: var(--ink-muted);
            font-size: 12px;
            margin-top: 4px;
        }

        .order-status {
            display: inline-block;
            padding: 6px 14px;
            border-radius: 999px;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.08em;
            background: var(--info-bg);
            color: var(--info-ink);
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
            background: var(--warn-bg);
            color: var(--warn-ink);
        }

        .order-card-body {
            display: flex;
            justify-content: space-between;
            align-items: center;
            gap: 24px;
            padding: 22px 24px;
            flex-wrap: wrap;
        }

        .order-info {
            display: flex;
            gap: 44px;
            flex-wrap: wrap;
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
            font-size: 16px;
            color: var(--ink);
        }

        .order-actions {
            display: flex;
            gap: 12px;
        }

        .view-order-btn {
            display: inline-block;
            padding: 12px 22px;
            background: var(--oxblood);
            color: var(--surface);
            text-decoration: none;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.14em;
            border-radius: var(--radius-sm);
            transition: background 0.25s ease;
        }

        .view-order-btn:hover {
            background: var(--oxblood-hover);
        }

        .empty-orders {
            text-align: center;
            padding: 76px 24px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            box-shadow: var(--shadow-sm);
        }

        .empty-orders h2 {
            font-family: var(--font-serif);
            font-size: 28px;
            margin-bottom: 10px;
        }

        .empty-orders p {
            color: var(--ink-muted);
            margin-bottom: 24px;
        }

        .shop-btn {
            display: inline-block;
            padding: 14px 28px;
            background: var(--oxblood);
            color: var(--surface);
            border-radius: var(--radius-sm);
            text-decoration: none;
            font-weight: 700;
            font-size: 12px;
            letter-spacing: 0.14em;
        }

        .shop-btn:hover {
            background: var(--oxblood-hover);
        }

        @media(max-width: 600px) {
            .orders-page {
                padding: 0 15px;
            }

            .orders-heading h1 {
                font-size: 28px;
            }

            .order-card-body {
                flex-direction: column;
                align-items: flex-start;
                padding: 18px;
            }

            .order-info {
                gap: 24px;
            }

            .order-card-header {
                padding: 16px 18px;
            }
        }
    </style>

</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="orders-page">

        <div class="orders-heading">

            <h1>My Orders</h1>

            <p>
                Track your purchases and view your order history.
            </p>

        </div>

        <% if (orders != null && !orders.isEmpty()) { %>

            <div class="order-list">

                <% for (Order order : orders) {

                    String status = order.getOrderStatus();

                    String statusClass = "";

                    if ("DELIVERED".equalsIgnoreCase(status)) {
                        statusClass = "status-delivered";
                    } else if ("CANCELLED".equalsIgnoreCase(status)) {
                        statusClass = "status-cancelled";
                    } else if ("SHIPPED".equalsIgnoreCase(status)) {
                        statusClass = "status-shipped";
                    }

                %>

                    <article class="order-card">

                        <!-- ORDER HEADER -->

                        <div class="order-card-header">

                            <div>

                                <div class="order-number">

                                    Order #<%= escapeHtml(order.getOrderNumber()) %>

                                </div>

                                <div class="order-date">

                                    Placed on:

                                    <%= order.getOrderDate() != null
                                        ? order.getOrderDate().toString()
                                        : "Not available" %>

                                </div>

                            </div>

                            <span class="order-status <%= statusClass %>">

                                <%= escapeHtml(status) %>

                            </span>

                        </div>


                        <!-- ORDER INFORMATION -->

                        <div class="order-card-body">

                            <div class="order-info">

                                <div class="info-item">

                                    <span>ORDER AMOUNT</span>

                                    <strong>
                                        &#8377;<%= order.getTotalAmount().toPlainString() %>
                                    </strong>

                                </div>

                                <div class="info-item">

                                    <span>PAYMENT METHOD</span>

                                    <strong>
                                        <%= escapeHtml(order.getPaymentMethod()) %>
                                    </strong>

                                </div>

                                <div class="info-item">

                                    <span>ORDER STATUS</span>

                                    <strong>
                                        <%= escapeHtml(status) %>
                                    </strong>

                                </div>

                            </div>


                            <!-- VIEW ORDER BUTTON -->

                            <div class="order-actions">

                                <a href="${pageContext.request.contextPath}/order-details?id=<%= order.getOrderId() %>"
                                   class="view-order-btn">

                                    VIEW DETAILS

                                </a>

                            </div>

                        </div>

                    </article>

                <% } %>

            </div>

        <% } else { %>

            <!-- EMPTY ORDER HISTORY -->

            <div class="empty-orders">

                <h2>No Orders Yet</h2>

                <p>
                    You haven't placed any orders with Fashion Store.
                </p>

                <a href="${pageContext.request.contextPath}/products"
                   class="shop-btn">

                    START SHOPPING

                </a>

            </div>

        <% } %>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>