<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Set" %>
<%@ page import="java.util.Collections" %>
<%@ page import="java.math.BigDecimal" %>
<%@ page import="java.net.URLEncoder" %>
<%@ page import="java.nio.charset.StandardCharsets" %>
<%@ page import="com.fashionstore.model.Product" %>
<%@ page import="com.fashionstore.model.Category" %>
<%@ page import="com.fashionstore.util.FormatUtil" %>

<%!
    private String escapeHtml(String value) {
        return FormatUtil.escapeHtml(value);
    }
%>

<%
    List<Product> products =
        (List<Product>) request.getAttribute("products");

    List<Category> categories =
        (List<Category>) request.getAttribute("categories");

    String keyword = (String) request.getAttribute("keyword");

    if (keyword == null) keyword = "";

    Integer selectedCategoryId =
        (Integer) request.getAttribute("selectedCategoryId");

    BigDecimal minPrice =
        (BigDecimal) request.getAttribute("minPrice");

    BigDecimal maxPrice =
        (BigDecimal) request.getAttribute("maxPrice");

    String sortBy = (String) request.getAttribute("sortBy");
    String sortDirection =
        (String) request.getAttribute("sortDirection");

    if (sortBy == null) sortBy = "newest";
    if (sortDirection == null) sortDirection = "DESC";

    Set<Integer> wishlistedProductIds =
        (Set<Integer>) request.getAttribute("wishlistedProductIds");
    if (wishlistedProductIds == null) {
        wishlistedProductIds = Collections.emptySet();
    }
    String currentSearchRedirect = request.getContextPath()
        + "/search?keyword=" + URLEncoder.encode(keyword, StandardCharsets.UTF_8)
        + "&sortBy=" + URLEncoder.encode(sortBy, StandardCharsets.UTF_8)
        + "&sortDirection=" + URLEncoder.encode(sortDirection, StandardCharsets.UTF_8);

    String sortOption = sortBy + "_" +
            sortDirection.toUpperCase();

    Integer totalProducts =
        (Integer) request.getAttribute("totalProducts");

    Integer currentPage =
        (Integer) request.getAttribute("currentPage");

    Integer totalPages =
        (Integer) request.getAttribute("totalPages");

    if (totalProducts == null) totalProducts = 0;
    if (currentPage == null) currentPage = 1;
    if (totalPages == null) totalPages = 0;
%>

<!DOCTYPE html>
<html lang="en">

<head>

    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Search Results | Fashion Store</title>

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/header.css?v=8">

    <link rel="stylesheet"
          href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

    <style>
        .search-page {
            max-width: 1460px;
            margin: 48px auto 72px;
            padding: 0 32px;
            color: var(--ink);
        }

        .search-heading {
            margin-bottom: 32px;
            padding-bottom: 20px;
            border-bottom: 1px solid var(--border);
        }

        .search-heading h1 {
            font-family: var(--font-serif);
            font-size: clamp(28px, 3vw, 38px);
            font-weight: 600;
            color: var(--ink);
            margin: 0 0 8px;
        }

        .search-heading p {
            color: var(--ink-muted);
            font-size: 14px;
            margin: 0;
        }

        .search-layout {
            display: grid;
            grid-template-columns: 270px 1fr;
            gap: 32px;
            align-items: start;
        }

        .filter-sidebar {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            padding: 24px;
            box-shadow: var(--shadow-sm);
        }

        .filter-sidebar h2 {
            font-family: var(--font-serif);
            font-size: 22px;
            font-weight: 600;
            margin: 0 0 22px;
            padding-bottom: 14px;
            border-bottom: 1px solid var(--border);
            color: var(--ink);
        }

        .filter-group {
            margin-bottom: 18px;
        }

        .filter-group label {
            display: block;
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.14em;
            text-transform: uppercase;
            margin-bottom: 8px;
            color: var(--ink);
        }

        .filter-group input,
        .filter-group select {
            width: 100%;
            height: 42px;
            padding: 0 12px;
            background: var(--surface-muted);
            border: 1px solid var(--border);
            border-radius: var(--radius-sm);
            color: var(--ink);
            font-family: var(--font-sans);
            font-size: 13px;
            outline: none;
        }

        .filter-group input:focus,
        .filter-group select:focus {
            border-color: var(--oxblood);
            background: var(--surface);
        }

        .price-inputs {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 10px;
        }

        .price-inputs label {
            margin-bottom: 8px;
        }

        .filter-buttons {
            display: grid;
            grid-template-columns: 1fr auto;
            gap: 10px;
            margin-top: 22px;
        }

        .apply-btn {
            height: 44px;
            padding: 0 16px;
            border: none;
            border-radius: var(--radius-sm);
            background: var(--oxblood);
            color: var(--surface);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.14em;
            cursor: pointer;
            transition: background 0.25s ease;
        }

        .apply-btn:hover {
            background: var(--oxblood-hover);
        }

        .clear-btn {
            height: 44px;
            padding: 0 16px;
            border-radius: var(--radius-sm);
            background: var(--surface-muted);
            border: 1px solid var(--border);
            color: var(--ink);
            text-decoration: none;
            font-size: 11px;
            font-weight: 600;
            letter-spacing: 0.1em;
            display: inline-flex;
            align-items: center;
        }

        .clear-btn:hover {
            border-color: var(--ink);
        }

        .results-toolbar {
            display: flex;
            align-items: center;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 15px;
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            padding: 14px 20px;
            margin-bottom: 24px;
        }

        .results-count {
            color: var(--ink-muted);
            font-size: 13px;
        }

        .results-count strong {
            color: var(--ink);
        }

        .search-product-grid {
            display: grid;
            grid-template-columns: repeat(3, minmax(0, 1fr));
            gap: 24px;
        }

        .search-product-card {
            background: var(--surface);
            border: 1px solid var(--border);
            border-radius: var(--radius-md);
            overflow: hidden;
            box-shadow: var(--shadow-sm);
            transition: transform 0.3s ease, box-shadow 0.3s ease, border-color 0.3s ease;
        }

        .search-product-card:hover {
            transform: translateY(-5px);
            border-color: var(--border-strong);
            box-shadow: var(--shadow-md);
        }

        .search-product-image {
            position: relative;
            display: block;
            width: 100%;
            height: 290px;
            background: var(--bg-alt);
            overflow: hidden;
        }

        .search-product-media {
            position: relative;
        }

        .search-wishlist-form {
            position: absolute;
            top: 12px;
            right: 12px;
            z-index: 3;
            margin: 0;
        }

        .search-wishlist-btn {
            width: 36px;
            height: 36px;
            border-radius: 50%;
            border: 1px solid var(--border);
            background: rgba(255, 253, 249, 0.94);
            color: var(--ink);
            display: inline-flex;
            align-items: center;
            justify-content: center;
            cursor: pointer;
            box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
            transition: all 0.2s ease;
        }

        .search-wishlist-btn:hover,
        .search-wishlist-btn.active {
            background: var(--oxblood);
            border-color: var(--oxblood);
            color: var(--surface);
        }

        .search-product-image img {
            width: 100%;
            height: 100%;
            object-fit: cover;
            transition: transform 0.5s ease;
        }

        .search-product-card:hover img {
            transform: scale(1.04);
        }

        .search-product-info {
            padding: 18px 20px 20px;
        }

        .search-product-info h3 {
            font-family: var(--font-serif);
            font-size: 20px;
            font-weight: 600;
            margin: 0 0 6px;
            color: var(--ink);
        }

        .search-product-info h3 a {
            color: var(--ink);
            text-decoration: none;
        }

        .search-product-info h3 a:hover {
            color: var(--oxblood);
        }

        .product-brand {
            color: var(--oxblood);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.14em;
            text-transform: uppercase;
            margin-bottom: 6px;
        }

        .product-colour {
            color: var(--ink-muted);
            font-size: 12px;
        }

        .product-price {
            color: var(--ink);
            font-size: 17px;
            font-weight: 700;
            margin-top: 12px;
        }

        .view-product {
            display: block;
            text-align: center;
            padding: 12px;
            margin-top: 14px;
            background: var(--oxblood);
            color: var(--surface);
            text-decoration: none;
            border-radius: var(--radius-sm);
            font-size: 11px;
            font-weight: 700;
            letter-spacing: 0.14em;
            transition: background 0.25s ease;
        }

        .view-product:hover {
            background: var(--oxblood-hover);
        }

        .no-results {
            text-align: center;
            padding: 72px 24px;
            background: var(--surface);
            border-radius: var(--radius-md);
            border: 1px solid var(--border);
        }

        .no-results h2 {
            font-family: var(--font-serif);
            font-size: 28px;
            margin-bottom: 10px;
        }

        .no-results p {
            color: var(--ink-muted);
            margin-bottom: 24px;
        }

        .pagination {
            display: flex;
            justify-content: center;
            align-items: center;
            gap: 14px;
            margin: 40px 0 10px;
        }

        .pagination button {
            padding: 10px 18px;
            border: none;
            background: var(--oxblood);
            color: var(--surface);
            border-radius: var(--radius-sm);
            font-size: 12px;
            font-weight: 600;
            cursor: pointer;
        }

        .pagination button:disabled {
            background: var(--border-strong);
            color: var(--surface);
            cursor: not-allowed;
        }

        .pagination span {
            color: var(--ink-secondary);
            font-size: 13px;
            font-weight: 600;
        }

        @media(max-width: 1000px) {
            .search-product-grid {
                grid-template-columns: repeat(2, minmax(0, 1fr));
            }
        }

        @media(max-width: 750px) {
            .search-page {
                padding: 0 18px;
            }

            .search-layout {
                grid-template-columns: 1fr;
            }

            .filter-sidebar {
                width: 100%;
            }
        }

        @media(max-width: 480px) {
            .search-product-grid {
                grid-template-columns: 1fr;
            }

            .search-product-image {
                height: 300px;
            }

            .search-heading h1 {
                font-size: 26px;
            }
        }
    </style>

</head>

<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="search-page">

        <div class="search-heading">

            <h1>
                <% if (!keyword.isEmpty()) { %>
                    Search Results for "<%= escapeHtml(keyword) %>"
                <% } else { %>
                    Explore Products
                <% } %>
            </h1>

            <p>Find products that match your style.</p>

        </div>


        <div class="search-layout">

            <!-- FILTER SIDEBAR -->

            <aside class="filter-sidebar">

                <h2>Filters</h2>

                <form action="${pageContext.request.contextPath}/search"
                      method="get"
                      id="search-filter-form">

                    <!-- SEARCH -->

                    <div class="filter-group">

                        <label for="keyword">Search</label>

                        <input type="text"
                               id="keyword"
                               name="keyword"
                               value="<%= escapeHtml(keyword) %>"
                               placeholder="Search products...">

                    </div>


                    <!-- CATEGORY -->

                    <div class="filter-group">

                        <label for="categoryId">Category</label>

                        <select name="categoryId" id="categoryId">

                            <option value="">All Categories</option>

                            <% if (categories != null) {

                                for (Category category : categories) {

                                    boolean selected =
                                        selectedCategoryId != null &&
                                        selectedCategoryId.intValue()
                                            == category.getCategoryId();

                            %>

                                <option
                                    value="<%= category.getCategoryId() %>"
                                    <%= selected ? "selected" : "" %>>

                                    <%= escapeHtml(category.getCategoryName()) %>

                                </option>

                            <%  }
                               }
                            %>

                        </select>

                    </div>


                    <!-- PRICE RANGE -->

                    <div class="price-inputs">

                        <div class="filter-group">

                            <label for="minPrice">Min Price</label>

                            <input type="number"
                                   id="minPrice"
                                   name="minPrice"
                                   min="0"
                                   value="<%= minPrice != null ? minPrice.toPlainString() : "" %>"
                                   placeholder="0">

                        </div>

                        <div class="filter-group">

                            <label for="maxPrice">Max Price</label>

                            <input type="number"
                                   id="maxPrice"
                                   name="maxPrice"
                                   min="0"
                                   value="<%= maxPrice != null ? maxPrice.toPlainString() : "" %>"
                                   placeholder="5000">

                        </div>

                    </div>


                    <!-- SORTING -->

                    <div class="filter-group">

                        <label for="sortOption">Sort By</label>

                        <select id="sortOption">

                            <option value="newest_DESC"
                                <%= "newest_DESC".equals(sortOption) ? "selected" : "" %>>
                                Newest Arrivals
                            </option>

                            <option value="price_ASC"
                                <%= "price_ASC".equals(sortOption) ? "selected" : "" %>>
                                Price: Low to High
                            </option>

                            <option value="price_DESC"
                                <%= "price_DESC".equals(sortOption) ? "selected" : "" %>>
                                Price: High to Low
                            </option>

                            <option value="name_ASC"
                                <%= "name_ASC".equals(sortOption) ? "selected" : "" %>>
                                Name: A to Z
                            </option>

                        </select>

                        <input type="hidden"
                               name="sortBy"
                               id="sortBy"
                               value="<%= escapeHtml(sortBy) %>">

                        <input type="hidden"
                               name="sortDirection"
                               id="sortDirection"
                               value="<%= escapeHtml(sortDirection) %>">

                    </div>


                    <!-- BUTTONS -->

                    <div class="filter-buttons">

                        <button type="submit" class="apply-btn">
                            APPLY FILTERS
                        </button>

                        <a href="${pageContext.request.contextPath}/search"
                           class="clear-btn">
                            CLEAR
                        </a>

                    </div>

                </form>

            </aside>


            <!-- SEARCH RESULTS -->

            <section class="results-section">

                <div class="results-toolbar">

                    <div class="results-count">

                        Showing <strong><%= totalProducts %></strong>
                        products

                    </div>

                </div>


                <% if (products != null && !products.isEmpty()) { %>

                    <div class="search-product-grid">

                        <% for (Product product : products) { %>
                            <% boolean isWishlisted = wishlistedProductIds.contains(product.getProductId()); %>

                            <article class="search-product-card">

                                <div class="search-product-media">
                                    <a href="${pageContext.request.contextPath}/product?id=<%= product.getProductId() %>"
                                       class="search-product-image">

                                        <img
                                            src="<%= escapeHtml(FormatUtil.resolveImageUrl(product.getImageUrl(), request.getContextPath())) %>"
                                            alt="<%= escapeHtml(product.getProductName()) %>">

                                    </a>

                                    <form action="${pageContext.request.contextPath}/wishlist/toggle"
                                          method="post"
                                          class="search-wishlist-form">
                                        <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                        <input type="hidden" name="redirectTo" value="<%= escapeHtml(currentSearchRedirect) %>">
                                        <button type="submit"
                                                class="search-wishlist-btn <%= isWishlisted ? "active" : "" %>"
                                                aria-label="<%= isWishlisted ? "Remove from wishlist" : "Add to wishlist" %>"
                                                title="<%= isWishlisted ? "Remove from wishlist" : "Add to wishlist" %>">
                                            <svg xmlns="http://www.w3.org/2000/svg"
                                                 width="17"
                                                 height="17"
                                                 viewBox="0 0 24 24"
                                                 fill="<%= isWishlisted ? "currentColor" : "none" %>"
                                                 stroke="currentColor"
                                                 stroke-width="2"
                                                 stroke-linecap="round"
                                                 stroke-linejoin="round">
                                                <path d="M19 14c1.49-1.46 3-3.21 3-5.5A5.5 5.5 0 0 0 16.5 3c-1.76 0-3 .5-4.5 2-1.5-1.5-2.74-2-4.5-2A5.5 5.5 0 0 0 2 8.5c0 2.3 1.5 4.05 3 5.5l7 7Z"></path>
                                            </svg>
                                        </button>
                                    </form>
                                </div>

                                <div class="search-product-info">

                                    <h3>

                                        <a href="${pageContext.request.contextPath}/product?id=<%= product.getProductId() %>">

                                            <%= escapeHtml(product.getProductName()) %>

                                        </a>

                                    </h3>

                                    <div class="product-brand">

                                        <%= escapeHtml(product.getBrand()) %>

                                    </div>

                                    <div class="product-colour">

                                        Colour: <%= escapeHtml(product.getColour()) %>

                                    </div>

                                    <div class="product-price">

                                        &#8377;<%= FormatUtil.formatPrice(product.getPrice()) %>

                                    </div>

                                    <a href="${pageContext.request.contextPath}/product?id=<%= product.getProductId() %>"
                                       class="view-product">

                                        VIEW PRODUCT

                                    </a>

                                </div>

                            </article>

                        <% } %>

                    </div>


                    <!-- PAGINATION -->

                    <% if (totalPages > 1) { %>

                        <div class="pagination">

                            <form action="${pageContext.request.contextPath}/search"
                                  method="get">

                                <input type="hidden" name="keyword"
                                       value="<%= escapeHtml(keyword) %>">

                                <input type="hidden" name="categoryId"
                                       value="<%= selectedCategoryId != null ? selectedCategoryId : "" %>">

                                <input type="hidden" name="minPrice"
                                       value="<%= minPrice != null ? minPrice.toPlainString() : "" %>">

                                <input type="hidden" name="maxPrice"
                                       value="<%= maxPrice != null ? maxPrice.toPlainString() : "" %>">

                                <input type="hidden" name="sortBy"
                                       value="<%= escapeHtml(sortBy) %>">

                                <input type="hidden" name="sortDirection"
                                       value="<%= escapeHtml(sortDirection) %>">

                                <button type="submit"
                                        name="page"
                                        value="<%= currentPage - 1 %>"
                                        <%= currentPage <= 1 ? "disabled" : "" %>>

                                    Previous

                                </button>

                            </form>

                            <span>
                                Page <%= currentPage %> of <%= totalPages %>
                            </span>

                            <form action="${pageContext.request.contextPath}/search"
                                  method="get">

                                <input type="hidden" name="keyword"
                                       value="<%= escapeHtml(keyword) %>">

                                <input type="hidden" name="categoryId"
                                       value="<%= selectedCategoryId != null ? selectedCategoryId : "" %>">

                                <input type="hidden" name="minPrice"
                                       value="<%= minPrice != null ? minPrice.toPlainString() : "" %>">

                                <input type="hidden" name="maxPrice"
                                       value="<%= maxPrice != null ? maxPrice.toPlainString() : "" %>">

                                <input type="hidden" name="sortBy"
                                       value="<%= escapeHtml(sortBy) %>">

                                <input type="hidden" name="sortDirection"
                                       value="<%= escapeHtml(sortDirection) %>">

                                <button type="submit"
                                        name="page"
                                        value="<%= currentPage + 1 %>"
                                        <%= currentPage >= totalPages ? "disabled" : "" %>>

                                    Next

                                </button>

                            </form>

                        </div>

                    <% } %>

                <% } else { %>

                    <div class="no-results">

                        <h2>No Products Found</h2>

                        <p>
                            Try changing your search or filters.
                        </p>

                        <a href="${pageContext.request.contextPath}/search"
                           class="view-product"
                           style="display:inline-block;padding:14px 25px;">

                            VIEW ALL PRODUCTS

                        </a>

                    </div>

                <% } %>

            </section>

        </div>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />


    <script>

        const searchForm =
            document.getElementById("search-filter-form");

        searchForm.addEventListener("submit", function () {

            const selected =
                document.getElementById("sortOption").value;

            const values = selected.split("_");

            document.getElementById("sortBy").value = values[0];

            document.getElementById("sortDirection").value = values[1];

        });

    </script>

</body>
</html>