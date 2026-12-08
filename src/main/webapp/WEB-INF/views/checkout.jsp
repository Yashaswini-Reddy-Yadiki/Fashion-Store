<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="com.fashionstore.model.User" %>
<%@ page import="com.fashionstore.util.FormatUtil" %>

<%!
    private String escapeHtml(String value) {
        return FormatUtil.escapeHtml(value);
    }
%>

<%
    User user = (User) request.getAttribute("user");

    BigDecimal subtotal =
        (BigDecimal) request.getAttribute("subtotal");

    if (subtotal == null) {
        subtotal = BigDecimal.ZERO;
    }

    String errorMessage =
        (String) request.getAttribute("errorMessage");

    String selectedPaymentMethod = request.getParameter("paymentMethod");
    if (selectedPaymentMethod == null || selectedPaymentMethod.trim().isEmpty()) {
        selectedPaymentMethod = "COD";
    } else {
        selectedPaymentMethod = selectedPaymentMethod.trim().toUpperCase();
    }
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Checkout | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/home.css?v=6">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <style>
        .checkout-page {
            max-width: 1200px;
            margin: 48px auto 72px;
            padding: 0 25px;
            color: var(--ink);
        }

        .checkout-heading {
            margin-bottom: 32px;
            padding-bottom: 18px;
            border-bottom: 1px solid var(--border);
        }

        .checkout-heading h1 {
            font-family: var(--font-serif);
            font-size: 36px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 6px;
        }

        .checkout-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .checkout-layout {
            display: grid;
            grid-template-columns: 1fr 380px;
            gap: 36px;
            align-items: start;
        }

        .checkout-form-container {
            background: var(--surface);
            color: var(--ink);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            padding: 32px;
            box-shadow: var(--shadow-sm);
        }

        .checkout-section-title {
            font-family: var(--font-serif);
            font-size: 24px;
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 22px;
        }

        .checkout-form {
            display: flex;
            flex-direction: column;
            gap: 18px;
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

        .address-grid {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 18px;
        }

        .payment-section {
            margin-top: 24px;
            padding-top: 24px;
            border-top: 1px solid var(--border);
        }

        .payment-option {
            display: flex;
            align-items: center;
            gap: 12px;
            padding: 16px 18px;
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            background: var(--surface-muted);
            color: var(--ink);
        }

        .payment-select {
            width: 100%;
            height: 46px;
            padding: 0 14px;
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            background: var(--surface-muted);
            color: var(--ink);
            font-family: var(--font-sans);
            font-size: 14px;
            font-weight: 500;
            cursor: pointer;
        }

        .payment-select:focus {
            outline: none;
            border-color: var(--oxblood);
            background: var(--surface);
        }

        .payment-description {
            color: var(--ink-muted);
            font-size: 13px;
            margin-top: 10px;
        }

        .checkout-summary {
            background: var(--surface);
            color: var(--ink);
            border: 1px solid var(--border);
            padding: 28px;
            border-radius: var(--radius-md);
            box-shadow: var(--shadow-sm);
            position: sticky;
            top: 90px;
        }

        .checkout-summary h2 {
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

        .place-order-btn {
            width: 100%;
            padding: 16px;
            margin-top: 22px;
            background: var(--oxblood);
            color: var(--surface);
            border: none;
            border-radius: var(--radius-sm);
            font-size: 12px;
            font-weight: 700;
            letter-spacing: 0.16em;
            cursor: pointer;
            transition: background 0.25s ease;
        }

        .place-order-btn:hover {
            background: var(--oxblood-hover);
        }

        .back-to-cart {
            display: block;
            text-align: center;
            margin-top: 16px;
            text-decoration: none;
            color: var(--ink-secondary);
            font-size: 13px;
            font-weight: 600;
        }

        .back-to-cart:hover {
            color: var(--oxblood);
        }

        .error-message {
            background: var(--danger-bg);
            color: var(--danger-ink);
            border: 1px solid rgba(158, 28, 40, 0.25);
            padding: 14px;
            border-radius: var(--radius-sm);
            margin-bottom: 22px;
            font-size: 14px;
        }

        .secure-message {
            margin-top: 18px;
            color: var(--ink-muted);
            font-size: 12px;
            text-align: center;
        }

        @media(max-width: 850px) {
            .checkout-layout {
                grid-template-columns: 1fr;
            }

            .checkout-summary {
                position: static;
            }
        }

        @media(max-width: 550px) {
            .address-grid {
                grid-template-columns: 1fr;
            }

            .checkout-form-container {
                padding: 20px;
            }
        }
    </style>

</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="checkout-page">

        <div class="checkout-heading">

            <h1>Checkout</h1>

            <p>Complete your delivery details to place your order.</p>

        </div>

        <% if (errorMessage != null) { %>

            <div class="error-message">
                <%= escapeHtml(errorMessage) %>
            </div>

        <% } %>

        <div class="checkout-layout">

            <!-- DELIVERY INFORMATION -->

            <section class="checkout-form-container">

                <h2 class="checkout-section-title">
                    Delivery Information
                </h2>

                <form action="${pageContext.request.contextPath}/checkout"
                      method="post"
                      class="checkout-form">

                    <div class="form-group">

                        <label for="shippingName">
                            Full Name *
                        </label>

                        <input type="text"
                               id="shippingName"
                               name="shippingName"
                               value="<%= escapeHtml(user.getFullName()) %>"
                               maxlength="100"
                               required>

                    </div>

                    <div class="form-group">

                        <label for="shippingPhone">
                            Phone Number *
                        </label>

                        <input type="tel"
                               id="shippingPhone"
                               name="shippingPhone"
                               value="<%= escapeHtml(user.getPhone()) %>"
                               maxlength="20"
                               required>

                    </div>

                    <div class="form-group">

                        <label for="shippingAddressLine">
                            Address *
                        </label>

                        <input type="text"
                               id="shippingAddressLine"
                               name="shippingAddressLine"
                               value="<%= escapeHtml(user.getAddressLine()) %>"
                               maxlength="255"
                               placeholder="House number, street, locality"
                               required>

                    </div>

                    <div class="address-grid">

                        <div class="form-group">

                            <label for="shippingCity">
                                City *
                            </label>

                            <input type="text"
                                   id="shippingCity"
                                   name="shippingCity"
                                   value="<%= escapeHtml(user.getCity()) %>"
                                   maxlength="100"
                                   required>

                        </div>

                        <div class="form-group">

                            <label for="shippingState">
                                State *
                            </label>

                            <input type="text"
                                   id="shippingState"
                                   name="shippingState"
                                   value="<%= escapeHtml(user.getState()) %>"
                                   maxlength="100"
                                   required>

                        </div>

                    </div>

                    <div class="form-group">

                        <label for="shippingPincode">
                            PIN Code *
                        </label>

                        <input type="text"
                               id="shippingPincode"
                               name="shippingPincode"
                               value="<%= escapeHtml(user.getPincode()) %>"
                               pattern="[0-9]{6}"
                               maxlength="6"
                               required>

                    </div>

                    <!-- PAYMENT METHOD -->

                    <div class="payment-section">

                        <h2 class="checkout-section-title">
                            Payment Method
                        </h2>

                        <div class="form-group">

                            <label for="paymentMethod">
                                Select Payment Mode *
                            </label>

                            <select id="paymentMethod"
                                    name="paymentMethod"
                                    class="payment-select"
                                    required>

                                <option value="COD" <%= "COD".equals(selectedPaymentMethod) ? "selected" : "" %>>
                                    Cash on Delivery (COD)
                                </option>

                                <option value="UPI" <%= "UPI".equals(selectedPaymentMethod) ? "selected" : "" %>>
                                    UPI (Google Pay / PhonePe / Paytm)
                                </option>

                                <option value="CARD" <%= "CARD".equals(selectedPaymentMethod) ? "selected" : "" %>>
                                    Credit / Debit Card
                                </option>

                                <option value="NET_BANKING" <%= "NET_BANKING".equals(selectedPaymentMethod) ? "selected" : "" %>>
                                    Net Banking
                                </option>

                            </select>

                        </div>

                        <p class="payment-description" id="paymentDescription">
                            Pay in cash when your order is delivered.
                        </p>

                    </div>

                    <!-- PLACE ORDER -->

                    <button type="submit" class="place-order-btn">
                        PLACE ORDER
                    </button>

                </form>

            </section>


            <!-- ORDER SUMMARY -->

            <aside class="checkout-summary">

                <h2>Order Summary</h2>

                <div class="summary-row">

                    <span>Products</span>

                    <strong>
                        <%= request.getAttribute("itemCount") %>
                    </strong>

                </div>

                <div class="summary-row">

                    <span>Shipping</span>

                    <strong>Free</strong>

                </div>

                <div class="summary-row">

                    <span>Payment</span>

                    <strong id="summaryPaymentMethod"><%= escapeHtml(selectedPaymentMethod) %></strong>

                </div>

                <div class="summary-total">

                    <span>Total Amount</span>

                    <span>
                        &#8377;<%= FormatUtil.formatPrice(subtotal) %>
                    </span>

                </div>

                <p class="secure-message" id="summaryPaymentNote">
                    Your order will be placed using Cash on Delivery.
                </p>

                <a href="${pageContext.request.contextPath}/cart"
                   class="back-to-cart">

                    &#8592; Back to Cart

                </a>

            </aside>

        </div>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />

    <script>
        (function () {
            const select = document.getElementById("paymentMethod");
            const desc = document.getElementById("paymentDescription");
            const summaryLabel = document.getElementById("summaryPaymentMethod");
            const summaryNote = document.getElementById("summaryPaymentNote");
            if (!select) return;

            const details = {
                COD: {
                    label: "COD",
                    desc: "Pay in cash when your order is delivered.",
                    note: "Your order will be placed using Cash on Delivery."
                },
                UPI: {
                    label: "UPI",
                    desc: "Pay seamlessly via Google Pay, PhonePe, Paytm, or any UPI app.",
                    note: "Your order will be placed with UPI payment mode."
                },
                CARD: {
                    label: "Card",
                    desc: "Pay using Visa, Mastercard, or RuPay credit and debit cards.",
                    note: "Your order will be placed with Credit / Debit Card payment mode."
                },
                NET_BANKING: {
                    label: "Net Banking",
                    desc: "Pay directly through your bank's online banking portal.",
                    note: "Your order will be placed with Net Banking payment mode."
                }
            };

            function updatePaymentInfo() {
                const info = details[select.value] || details.COD;
                if (desc) desc.textContent = info.desc;
                if (summaryLabel) summaryLabel.textContent = info.label;
                if (summaryNote) summaryNote.textContent = info.note;
            }

            select.addEventListener("change", updatePaymentInfo);
            updatePaymentInfo();
        })();
    </script>

</body>
</html>