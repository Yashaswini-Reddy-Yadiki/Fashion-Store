<%@ page contentType="text/html;charset=UTF-8" language="java" %>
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
    Order order = (Order) request.getAttribute("order");
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Order Confirmed | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <style>
        .confirmation-page {
            min-height: 75vh;
            padding: 56px 20px;
            background: var(--bg);
            color: var(--ink);
        }

        .confirmation-container {
            max-width: 720px;
            margin: auto;
            padding: 44px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-lg);
            box-shadow: var(--shadow-md);
        }

        .success-icon {
            width: 72px;
            height: 72px;
            margin: 0 auto 22px;
            border-radius: 50%;
            background: var(--success-bg);
            color: var(--success-ink);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 36px;
            font-weight: bold;
        }

        .confirmation-heading {
            text-align: center;
            margin-bottom: 30px;
        }

        .confirmation-heading h1 {
            font-family: var(--font-serif);
            font-size: 34px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 10px;
        }

        .confirmation-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            line-height: 1.7;
            margin: 0;
        }

        .order-number-box {
            padding: 20px;
            background: var(--oxblood-soft);
            border: 1px dashed var(--oxblood);
            border-radius: var(--radius-md);
            text-align: center;
            margin-bottom: 28px;
        }

        .order-number-box span {
            display: block;
            color: var(--ink-secondary);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.16em;
            margin-bottom: 6px;
        }

        .order-number-box strong {
            color: var(--oxblood);
            font-size: 20px;
            letter-spacing: 1px;
        }

        .confirmation-section {
            margin-top: 26px;
            padding-top: 22px;
            border-top: 1px solid var(--border);
        }

        .confirmation-section h2 {
            font-family: var(--font-serif);
            font-size: 22px;
            margin: 0 0 16px;
            color: var(--ink);
        }

        .detail-row {
            display: flex;
            justify-content: space-between;
            gap: 20px;
            margin-bottom: 14px;
            font-size: 14px;
        }

        .detail-row span:first-child {
            color: var(--ink-muted);
        }

        .detail-row strong {
            text-align: right;
            color: var(--ink);
        }

        .delivery-address {
            color: var(--ink-secondary);
            line-height: 1.8;
            font-size: 14px;
        }

        .payment-badge {
            display: inline-block;
            padding: 5px 12px;
            background: var(--surface-muted);
            border: 1px solid var(--border);
            color: var(--ink);
            border-radius: 999px;
            font-size: 12px;
            font-weight: 700;
        }

        .confirmation-actions {
            display: flex;
            justify-content: center;
            gap: 15px;
            flex-wrap: wrap;
            margin-top: 32px;
        }

        .continue-btn {
            padding: 15px 30px;
            background: var(--oxblood);
            color: var(--surface);
            text-decoration: none;
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.14em;
            border-radius: var(--radius-sm);
            transition: background 0.25s ease;
        }

        .continue-btn:hover {
            background: var(--oxblood-hover);
        }

        @media(max-width: 550px) {
            .confirmation-container {
                padding: 28px 20px;
            }

            .confirmation-heading h1 {
                font-size: 28px;
            }

            .detail-row {
                flex-direction: column;
                gap: 4px;
            }

            .detail-row strong {
                text-align: left;
            }
        }
    </style>

</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="confirmation-page">

        <% if (order != null) { %>

            <div class="confirmation-container">

                <!-- SUCCESS MESSAGE -->

                <div class="confirmation-heading">

                    <div class="success-icon">
                        &#10003;
                    </div>

                    <h1>Order Placed Successfully!</h1>

                    <p>
                        Thank you for shopping with Fashion Store.
                        Your order has been received successfully.
                    </p>

                </div>


                <!-- ORDER NUMBER -->

                <div class="order-number-box">

                    <span>YOUR ORDER NUMBER</span>

                    <strong>
                        <%= escapeHtml(order.getOrderNumber()) %>
                    </strong>

                </div>


                <!-- ORDER DETAILS -->

                <div class="confirmation-section">

                    <h2>Order Details</h2>

                    <div class="detail-row">

                        <span>Order Status</span>

                        <strong>
                            <%= escapeHtml(order.getOrderStatus()) %>
                        </strong>

                    </div>

                    <div class="detail-row">

                        <span>Order Date</span>

                        <strong>
                            <%= order.getOrderDate() != null
                                ? order.getOrderDate().toString()
                                : "Not available" %>
                        </strong>

                    </div>

                    <div class="detail-row">

                        <span>Payment Method</span>

                        <strong>
                            <span class="payment-badge">
                                <%= escapeHtml(order.getPaymentMethod()) %>
                            </span>
                        </strong>

                    </div>

                    <div class="detail-row">

                        <span>Total Amount</span>

                        <strong>
                            &#8377;<%= order.getTotalAmount().toPlainString() %>
                        </strong>

                    </div>

                </div>


                <!-- DELIVERY ADDRESS -->

                <div class="confirmation-section">

                    <h2>Delivery Information</h2>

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


                <!-- NEXT ACTION -->

                <div class="confirmation-actions">

                    <a href="${pageContext.request.contextPath}/products"
                       class="continue-btn">

                        CONTINUE SHOPPING

                    </a>

                </div>

            </div>

        <% } else { %>

            <div class="confirmation-container">

                <h2>Order information is unavailable.</h2>

                <a href="${pageContext.request.contextPath}/products">
                    Continue Shopping
                </a>

            </div>

        <% } %>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

</body>
</html>