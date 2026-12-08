<%@ page contentType="text/html;charset=UTF-8" language="java" import="com.fashionstore.util.FormatUtil" %>

<header class="main-header">

    <div class="navbar-container">

        <!-- Website Logo -->
        <a href="${pageContext.request.contextPath}/products"
           class="logo">
            <span class="logo-icon">F</span>
            <span class="logo-text">FASHION<span>STORE</span></span>
        </a>


        <!-- Mobile Menu Toggle -->
        <input type="checkbox" id="menu-toggle">

        <label for="menu-toggle" class="menu-icon">
            <span></span>
            <span></span>
            <span></span>
        </label>


        <!-- Navigation Links -->
        <%
            String navCategoryGroup = request.getParameter("categoryGroup");
            if (navCategoryGroup == null) {
                Object attrGroup = request.getAttribute("selectedCategoryGroup");
                navCategoryGroup = attrGroup == null ? "" : attrGroup.toString();
            }
            navCategoryGroup = navCategoryGroup.trim().toLowerCase();
            String navSortBy = request.getParameter("sortBy");
            String navUri = request.getRequestURI();
            boolean isProductsPage = navUri != null && (navUri.endsWith("/products") || navUri.endsWith("/home"));
            boolean isMenActive = "men".equals(navCategoryGroup);
            boolean isWomenActive = "women".equals(navCategoryGroup);
            boolean isNewArrivalsActive = isProductsPage && !isMenActive && !isWomenActive && "newest".equalsIgnoreCase(navSortBy);
            boolean isHomeActive = isProductsPage && !isMenActive && !isWomenActive && !isNewArrivalsActive;
        %>
        <nav class="navigation">

            <a href="${pageContext.request.contextPath}/products"
               class="<%= isHomeActive ? "active" : "" %>">
                Home
            </a>

            <a href="${pageContext.request.contextPath}/products?categoryGroup=men"
               class="<%= isMenActive ? "active" : "" %>">
                Men
            </a>

            <a href="${pageContext.request.contextPath}/products?categoryGroup=women"
               class="<%= isWomenActive ? "active" : "" %>">
                Women
            </a>

            <a href="${pageContext.request.contextPath}/products?sortBy=newest#shop-products"
               class="<%= isNewArrivalsActive ? "active" : "" %>">
                New Arrivals
            </a>

        </nav>


        <!-- Header Actions -->
        <div class="header-actions">

            <%
                String headerSearchKeyword = "";
                Object attrKeyword = request.getAttribute("keyword");
                if (attrKeyword instanceof String && !((String) attrKeyword).isEmpty()) {
                    headerSearchKeyword = (String) attrKeyword;
                } else if (request.getParameter("keyword") != null) {
                    headerSearchKeyword = request.getParameter("keyword");
                }
            %>

            <!-- Search Bar -->
            <form action="${pageContext.request.contextPath}/search"
                  method="get"
                  class="search-form">

                <input type="text"
                       name="keyword"
                       value="<%= FormatUtil.escapeHtml(headerSearchKeyword) %>"
                       placeholder="Search pieces..."
                       aria-label="Search products">

                <button type="submit" aria-label="Search">
                    <svg xmlns="http://www.w3.org/2000/svg"
                         width="16"
                         height="16"
                         viewBox="0 0 24 24"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="2"
                         stroke-linecap="round"
                         stroke-linejoin="round">
                        <circle cx="11" cy="11" r="8"></circle>
                        <path d="m21 21-4.3-4.3"></path>
                    </svg>
                </button>

            </form>


            <!-- USER ACCOUNT DROPDOWN -->
            <%
                boolean headerLoggedIn =
                    session.getAttribute("userId") != null;
                boolean headerIsAdmin =
                    Boolean.TRUE.equals(request.getAttribute("isAdmin"));
                int headerCartCount = 0;
                Object cartCountAttr = request.getAttribute("headerCartCount");
                if (cartCountAttr instanceof Number) {
                    headerCartCount = ((Number) cartCountAttr).intValue();
                }
                int headerWishlistCount = 0;
                Object wishlistCountAttr = request.getAttribute("headerWishlistCount");
                if (wishlistCountAttr instanceof Number) {
                    headerWishlistCount = ((Number) wishlistCountAttr).intValue();
                }
            %>

            <details class="account-menu">

                <summary class="account-trigger" aria-label="Account menu">
                    <svg xmlns="http://www.w3.org/2000/svg"
                         width="19"
                         height="19"
                         viewBox="0 0 24 24"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="1.8"
                         stroke-linecap="round"
                         stroke-linejoin="round">
                        <circle cx="12" cy="8" r="4"></circle>
                        <path d="M5 21v-2a7 7 0 0 1 14 0v2"></path>
                    </svg>
                </summary>

                <div class="account-dropdown">
                    <% if (headerLoggedIn) { %>
                        <% if (headerIsAdmin) { %>
                            <a href="${pageContext.request.contextPath}/admin/products">
                                Manage Catalog
                            </a>
                        <% } %>
                        <a href="${pageContext.request.contextPath}/profile">
                            My Profile
                        </a>
                        <a href="${pageContext.request.contextPath}/wishlist">
                            My Wishlist<%= headerWishlistCount > 0 ? " (" + headerWishlistCount + ")" : "" %>
                        </a>
                        <a href="${pageContext.request.contextPath}/my-orders">
                            My Orders
                        </a>
                        <a href="${pageContext.request.contextPath}/logout"
                           class="logout-link">
                            Logout
                        </a>
                    <% } else { %>
                        <a href="${pageContext.request.contextPath}/login">
                            Login
                        </a>
                        <a href="${pageContext.request.contextPath}/register">
                            Register
                        </a>
                    <% } %>
                </div>

            </details>


            <!-- Wishlist -->
            <a href="${pageContext.request.contextPath}/wishlist"
               class="wishlist-link"
               aria-label="Wishlist<%= headerWishlistCount > 0 ? " (" + headerWishlistCount + " items)" : "" %>"
               title="My Wishlist">

                <span class="cart-icon" aria-hidden="true">
                    <svg xmlns="http://www.w3.org/2000/svg"
                         width="17"
                         height="17"
                         viewBox="0 0 24 24"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="1.9"
                         stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z"></path>
                    </svg>
                    <% if (headerWishlistCount > 0) { %>
                        <span class="cart-badge"><%= headerWishlistCount %></span>
                    <% } %>
                </span>

            </a>

            <!-- Shopping Bag -->
            <a href="${pageContext.request.contextPath}/cart"
               class="cart-link"
               aria-label="Shopping Bag<%= headerCartCount > 0 ? " (" + headerCartCount + " items)" : "" %>">

                <span class="cart-icon" aria-hidden="true">
                    <svg xmlns="http://www.w3.org/2000/svg"
                         width="16"
                         height="16"
                         viewBox="0 0 24 24"
                         fill="none"
                         stroke="currentColor"
                         stroke-width="1.9"
                         stroke-linecap="round"
                         stroke-linejoin="round">
                        <path d="M6 2 3 6v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2V6l-3-4Z"></path>
                        <path d="M3 6h18"></path>
                        <path d="M16 10a4 4 0 0 1-8 0"></path>
                    </svg>
                    <% if (headerCartCount > 0) { %>
                        <span class="cart-badge"><%= headerCartCount %></span>
                    <% } %>
                </span>
                <span class="cart-label">Bag</span>

            </a>

        </div>

    </div>

</header>
