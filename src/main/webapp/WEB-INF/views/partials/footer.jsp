<%@ page contentType="text/html;charset=UTF-8" language="java" %>

<footer class="main-footer">

    <div class="footer-container">

        <!-- Brand Information -->
        <div class="footer-brand">

            <a href="${pageContext.request.contextPath}/products"
               class="footer-logo">

                <span class="footer-logo-icon">F</span>
                <span>FASHION<span class="logo-highlight">STORE</span></span>

            </a>

            <p>
                Discover your style with Fashion Store.
                Explore the latest trends in clothing,
                footwear and accessories.
            </p>

        </div>


        <!-- Shopping Links -->
        <div class="footer-section">

            <h3>SHOP</h3>

            <ul>
                <li>
                    <a href="${pageContext.request.contextPath}/products">
                        All Products
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?categoryGroup=men">
                        Men
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?categoryGroup=women">
                        Women
                    </a>
                </li>

                <li>
                    <a href="${pageContext.request.contextPath}/products?sortBy=newest#shop-products">
                        New Arrivals
                    </a>
                </li>
            </ul>

        </div>


        <!-- Customer Account -->
        <div class="footer-section">

            <h3>MY ACCOUNT</h3>

            <%
    boolean footerLoggedIn =
        session.getAttribute("userId") != null;
%>

<% if (footerLoggedIn) { %>

    <a href="${pageContext.request.contextPath}/profile"
       class="footer-account-link">
        My Profile
    </a>

    <a href="${pageContext.request.contextPath}/wishlist"
       class="footer-account-link">
        My Wishlist
    </a>

    <a href="${pageContext.request.contextPath}/my-orders"
       class="footer-account-link">
        My Orders
    </a>

    <a href="${pageContext.request.contextPath}/logout"
       class="footer-account-link">
        Logout
    </a>

<% } else { %>

    <a href="${pageContext.request.contextPath}/login"
       class="footer-account-link">
        Login
    </a>

    <a href="${pageContext.request.contextPath}/register"
       class="footer-account-link">
        Register
    </a>

<% } %>
        </div>


        <!-- Shopping Information -->
        <div class="footer-section">

            <h3>FASHION STORE</h3>

            <p>Style that speaks for you.</p>

            <p>Discover. Explore. Express.</p>

        </div>

    </div>


    <!-- Footer Bottom -->
    <div class="footer-bottom">

        <p>
            &copy; Fashion Store. All rights reserved.
        </p>

    </div>

</footer>