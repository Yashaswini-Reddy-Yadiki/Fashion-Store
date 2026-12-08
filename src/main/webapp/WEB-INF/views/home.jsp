<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" language="java"
    import="java.util.*,java.math.BigDecimal,java.net.URLEncoder,java.nio.charset.StandardCharsets,com.fashionstore.model.Product,com.fashionstore.model.Category,com.fashionstore.util.FormatUtil" %>

<%!
    private void appendQueryParam(StringBuilder sb, String name, String value) {
        if (value == null || value.isEmpty()) return;
        sb.append(sb.length() == 0 ? "?" : "&")
          .append(name)
          .append("=")
          .append(URLEncoder.encode(value, StandardCharsets.UTF_8));
    }

    private String buildPageUrl(String contextPath, int page, String categoryGroup,
                                String keyword, String categoryId, String brand, String colour,
                                String size, String minPrice, String maxPrice,
                                boolean inStockOnly, String sortBy, String sortDirection) {
        StringBuilder sb = new StringBuilder();
        appendQueryParam(sb, "page", String.valueOf(page));
        appendQueryParam(sb, "categoryGroup", categoryGroup);
        appendQueryParam(sb, "keyword", keyword);
        appendQueryParam(sb, "categoryId", categoryId);
        appendQueryParam(sb, "brand", brand);
        appendQueryParam(sb, "colour", colour);
        appendQueryParam(sb, "size", size);
        appendQueryParam(sb, "minPrice", minPrice);
        appendQueryParam(sb, "maxPrice", maxPrice);
        if (inStockOnly) {
            appendQueryParam(sb, "inStock", "true");
        }
        appendQueryParam(sb, "sortBy", sortBy);
        appendQueryParam(sb, "sortDirection", sortDirection);
        return contextPath + "/products" + sb;
    }
%>

<%
    List<Category> categories = (List<Category>) request.getAttribute("categories");
    List<String> brands = (List<String>) request.getAttribute("brands");
    List<Product> products = (List<Product>) request.getAttribute("products");

    if (categories == null) categories = Collections.emptyList();
    if (brands == null) brands = Collections.emptyList();
    if (products == null) products = Collections.emptyList();

    Map<Integer, String> categoryNames = new HashMap<>();
    for (Category category : categories) {
        categoryNames.put(category.getCategoryId(), category.getCategoryName());
    }

    String selectedCategoryGroup = request.getAttribute("selectedCategoryGroup") == null
            ? "" : String.valueOf(request.getAttribute("selectedCategoryGroup"));
    boolean isMenGroup = "men".equalsIgnoreCase(selectedCategoryGroup);
    boolean isWomenGroup = "women".equalsIgnoreCase(selectedCategoryGroup);
    boolean hasCategoryGroup = isMenGroup || isWomenGroup;

    List<Category> displayedCategories = new ArrayList<>();
    for (Category category : categories) {
        String nameLower = category.getCategoryName() == null ? "" : category.getCategoryName().toLowerCase();
        if (isMenGroup) {
            if (nameLower.startsWith("men")) displayedCategories.add(category);
        } else if (isWomenGroup) {
            if (nameLower.startsWith("women")) displayedCategories.add(category);
        } else {
            displayedCategories.add(category);
        }
    }

    String clearCollectionUrl = request.getContextPath() + "/products"
            + (hasCategoryGroup ? "?categoryGroup=" + URLEncoder.encode(selectedCategoryGroup, StandardCharsets.UTF_8) : "");

    String selectedCategoryId = request.getAttribute("selectedCategoryId") == null
            ? "" : String.valueOf(request.getAttribute("selectedCategoryId"));
    String selectedBrand = request.getAttribute("selectedBrand") == null
            ? "" : String.valueOf(request.getAttribute("selectedBrand"));
    String selectedColour = request.getAttribute("selectedColour") == null
            ? "" : String.valueOf(request.getAttribute("selectedColour"));
    String selectedSize = request.getAttribute("selectedSize") == null
            ? "" : String.valueOf(request.getAttribute("selectedSize"));
    BigDecimal minPriceAttr = (BigDecimal) request.getAttribute("minPrice");
    BigDecimal maxPriceAttr = (BigDecimal) request.getAttribute("maxPrice");
    String minPrice = minPriceAttr == null ? "" : minPriceAttr.toPlainString();
    String maxPrice = maxPriceAttr == null ? "" : maxPriceAttr.toPlainString();
    String keyword = request.getAttribute("keyword") == null
            ? "" : String.valueOf(request.getAttribute("keyword"));
    String sortBy = request.getAttribute("sortBy") == null
            ? "newest" : String.valueOf(request.getAttribute("sortBy"));
    String sortDirection = request.getAttribute("sortDirection") == null
            ? "DESC" : String.valueOf(request.getAttribute("sortDirection"));
    boolean inStockOnly = Boolean.TRUE.equals(request.getAttribute("inStock"));
    String filterError = (String) request.getAttribute("filterError");

    int totalProducts = products.size();
    Object totalProductsAttribute = request.getAttribute("totalProducts");
    if (totalProductsAttribute instanceof Number) {
        totalProducts = ((Number) totalProductsAttribute).intValue();
    }

    int currentPage = 1;
    Object currentPageAttr = request.getAttribute("currentPage");
    if (currentPageAttr instanceof Number) {
        currentPage = ((Number) currentPageAttr).intValue();
    }

    int totalPages = 1;
    Object totalPagesAttr = request.getAttribute("totalPages");
    if (totalPagesAttr instanceof Number) {
        totalPages = ((Number) totalPagesAttr).intValue();
    }

    Set<Integer> wishlistedProductIds =
        (Set<Integer>) request.getAttribute("wishlistedProductIds");
    if (wishlistedProductIds == null) {
        wishlistedProductIds = Collections.emptySet();
    }
    String currentListingUrl = buildPageUrl(
            request.getContextPath(), currentPage, selectedCategoryGroup,
            keyword, selectedCategoryId, selectedBrand, selectedColour,
            selectedSize, minPrice, maxPrice, inStockOnly, sortBy, sortDirection)
            + "#shop-products";
%>

<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Fashion Store | Discover Your Style</title>
<link rel="stylesheet"
      href="${pageContext.request.contextPath}/assets/css/home.css?v=8">

<link rel="stylesheet"
      href="${pageContext.request.contextPath}/assets/css/footer.css?v=6">

<link rel="stylesheet"
      href="${pageContext.request.contextPath}/assets/css/header.css?v=8">
</head>
<body>

    <jsp:include page="/WEB-INF/views/partials/header.jsp" />

    <main class="home-page">

        <% if (!hasCategoryGroup) { %>
        <!-- HERO SECTION -->
        <section class="hero-section">
            <div class="hero-content">
                <span class="hero-tag">NEW SEASON COLLECTION</span>
                <h1>WEAR YOUR <span>STYLE.</span><br>OWN YOUR LOOK.</h1>
                <p>
                    Discover the latest fashion trends.
                    Explore a collection designed for
                    comfort, confidence and individuality.
                </p>
                <div class="hero-buttons">
                    <a href="#shop-products" class="primary-btn">SHOP NOW <span>&rarr;</span></a>
                    <a href="#categories" class="secondary-btn">EXPLORE COLLECTION</a>
                </div>
                <div class="hero-stats">
                    <div><h3>NEW</h3><p>Arrivals</p></div>
                    <div><h3>YOUR</h3><p>Style</p></div>
                    <div><h3>ALL</h3><p>Seasons</p></div>
                </div>
            </div>

            <div class="hero-visual">
                <div class="hero-circle"></div>
                <div class="hero-decoration">FASHION</div>
                <div class="hero-product-text">
                    <span>FASHION STORE</span>
                    <h2>STYLE<br>THAT<br>SPEAKS.</h2>
                    <p>DISCOVER YOUR NEXT LOOK</p>
                </div>
                <div class="hero-badge">
                    <span>NEW</span>
                    <strong>2026</strong>
                    <span>COLLECTION</span>
                </div>
            </div>
        </section>
        <% } %>

        <!-- DYNAMIC CATEGORY SECTION -->
        <section class="category-section" id="categories">
            <div class="section-heading">
                <div>
                    <span class="section-tag"><%= isMenGroup ? "MEN" : (isWomenGroup ? "WOMEN" : "EXPLORE") %></span>
                    <h2><%= isMenGroup ? "MEN'S CATEGORIES" : (isWomenGroup ? "WOMEN'S CATEGORIES" : "SHOP BY CATEGORY") %></h2>
                </div>
                <p><%= isMenGroup ? "Explore shirts, t-shirts, trousers, jeans & outerwear for men." : (isWomenGroup ? "Explore tops, dresses, skirts, jeans & outerwear for women." : "Find your favourite styles across our collections.") %></p>
            </div>

            <div class="category-list">
                <% if (displayedCategories.isEmpty()) { %>
                    <p>No categories are available right now.</p>
                <% } else { %>
                    <% int categoryNumber = 1; %>
                    <% for (Category category : displayedCategories) { %>
                        <a href="${pageContext.request.contextPath}/products?categoryId=<%= category.getCategoryId() %><%= hasCategoryGroup ? "&categoryGroup=" + FormatUtil.escapeHtml(selectedCategoryGroup) : "" %>#shop-products"
                           class="category-card">
                            <span class="category-number"><%= String.format("%02d", categoryNumber++) %></span>
                            <h3><%= FormatUtil.escapeHtml(category.getCategoryName()) %></h3>
                            <span class="category-arrow">&rarr;</span>
                        </a>
                    <% } %>
                <% } %>
            </div>
        </section>

        <!-- PRODUCT SECTION -->
        <section class="shop-section" id="shop-products">
            <div class="section-heading">
                <div>
                    <span class="section-tag"><%= isMenGroup ? "MENSWEAR" : (isWomenGroup ? "WOMENSWEAR" : "OUR COLLECTION") %></span>
                    <h2><%= isMenGroup ? "MEN'S COLLECTION" : (isWomenGroup ? "WOMEN'S COLLECTION" : "DISCOVER PRODUCTS") %></h2>
                </div>
                <div>
                    <p><%= isMenGroup ? "Showing men's apparel only." : (isWomenGroup ? "Showing women's apparel only." : "Find something that matches your style.") %></p>
                    <% if (hasCategoryGroup) { %>
                        <a href="${pageContext.request.contextPath}/products" class="collection-reset-link">View All Products &rarr;</a>
                    <% } %>
                </div>
            </div>

            <div class="shop-layout">

                <!-- FILTER SIDEBAR -->
              <aside class="filter-sidebar">

    <div class="filter-heading">
        <h3>FILTERS</h3>

        <a href="<%= clearCollectionUrl %>"
           class="clear-filter">
            Clear All
        </a>
    </div>

    <form action="${pageContext.request.contextPath}/products"
          method="get"
          id="filter-form">

        <% if (hasCategoryGroup) { %>
        <input type="hidden"
               name="categoryGroup"
               value="<%= FormatUtil.escapeHtml(selectedCategoryGroup) %>">
        <% } %>

        <!-- Preserve sorting -->
        <input type="hidden"
               name="sortBy"
               id="homeSortBy"
               value="<%= FormatUtil.escapeHtml(sortBy) %>">

        <input type="hidden"
               name="sortDirection"
               id="homeSortDirection"
               value="<%= FormatUtil.escapeHtml(sortDirection) %>">

        <!-- SEARCH -->

        <div class="filter-group">

            <label for="homeKeyword">SEARCH</label>

            <input type="text"
                   id="homeKeyword"
                   name="keyword"
                   class="filter-select"
                   value="<%= FormatUtil.escapeHtml(keyword) %>"
                   placeholder="Search products...">

        </div>


        <!-- CATEGORY -->

        <div class="filter-group">

            <label for="homeCategory">CATEGORY</label>

            <select name="categoryId" id="homeCategory">

                <option value=""><%= isMenGroup ? "All Men's Categories" : (isWomenGroup ? "All Women's Categories" : "All Categories") %></option>

                <% for (Category category : displayedCategories) { %>

                    <option value="<%= category.getCategoryId() %>"
                        <%= String.valueOf(category.getCategoryId())
                            .equals(selectedCategoryId) ? "selected" : "" %>>

                        <%= FormatUtil.escapeHtml(category.getCategoryName()) %>

                    </option>

                <% } %>

            </select>

        </div>


        <!-- BRAND -->

        <div class="filter-group">

            <label for="homeBrand">BRAND</label>

            <select name="brand" id="homeBrand">

                <option value="">All Brands</option>

                <% for (String brand : brands) { %>

                    <option value="<%= FormatUtil.escapeHtml(brand) %>"
                        <%= brand.equalsIgnoreCase(selectedBrand) ? "selected" : "" %>>

                        <%= FormatUtil.escapeHtml(brand) %>

                    </option>

                <% } %>

            </select>

        </div>


        <!-- COLOUR -->

        <div class="filter-group">

            <label for="homeColour">COLOUR</label>

            <select name="colour" id="homeColour">

                <option value="">All Colours</option>

                <%
                    String[] colours = {
                        "Black", "White", "Navy Blue",
                        "Light Blue", "Blue", "Dark Blue",
                        "Red", "Burgundy", "Green", "Grey",
                        "Charcoal", "Beige", "Pink", "Yellow", "Brown"
                    };

                    for (String colour : colours) {
                %>

                    <option value="<%= colour %>"
                        <%= colour.equalsIgnoreCase(selectedColour)
                            ? "selected" : "" %>>

                        <%= colour %>

                    </option>

                <% } %>

            </select>

        </div>


        <!-- SIZE -->

        <div class="filter-group">

            <label for="homeSize">SIZE</label>

            <select name="size" id="homeSize">

                <option value="">All Sizes</option>

                <%
                    String[] sizes = {
                        "S", "M", "L", "XL", "XXL",
                        "6", "7", "8", "9", "10"
                    };

                    for (String size : sizes) {
                %>

                    <option value="<%= size %>"
                        <%= size.equalsIgnoreCase(selectedSize)
                            ? "selected" : "" %>>

                        <%= size %>

                    </option>

                <% } %>

            </select>

        </div>


        <!-- PRICE RANGE -->

        <div class="filter-group">

            <label>PRICE RANGE</label>

            <div class="price-inputs">

                <input type="number"
                       name="minPrice"
                       placeholder="Min Price"
                       min="0"
                       value="<%= FormatUtil.escapeHtml(minPrice) %>">

                <input type="number"
                       name="maxPrice"
                       placeholder="Max Price"
                       min="0"
                       value="<%= FormatUtil.escapeHtml(maxPrice) %>">

            </div>

        </div>


        <!-- STOCK AVAILABILITY -->

        <div class="filter-group">

            <label class="stock-filter">

                <input type="checkbox"
                       name="inStock"
                       value="true"
                       <%= inStockOnly ? "checked" : "" %>>

                In-stock products only

            </label>

        </div>


        <!-- SORT BY -->

        <div class="filter-group">

            <label for="homeSortOption">SORT BY</label>

            <select id="homeSortOption">

                <option value="newest_DESC"
                    <%= "newest".equals(sortBy)
                        && "DESC".equalsIgnoreCase(sortDirection)
                        ? "selected" : "" %>>
                    Newest Arrivals
                </option>

                <option value="price_ASC"
                    <%= "price".equals(sortBy)
                        && "ASC".equalsIgnoreCase(sortDirection)
                        ? "selected" : "" %>>
                    Price: Low to High
                </option>

                <option value="price_DESC"
                    <%= "price".equals(sortBy)
                        && "DESC".equalsIgnoreCase(sortDirection)
                        ? "selected" : "" %>>
                    Price: High to Low
                </option>

                <option value="name_ASC"
                    <%= "name".equals(sortBy)
                        && "ASC".equalsIgnoreCase(sortDirection)
                        ? "selected" : "" %>>
                    Name: A to Z
                </option>

            </select>

        </div>


        <!-- ACTION BUTTONS -->

        <div class="filter-actions">

            <button type="submit" class="apply-filter-btn">
                APPLY FILTERS
            </button>

            <a href="<%= clearCollectionUrl %>"
               class="clear-filter-btn">
                CLEAR
            </a>

        </div>

    </form>

</aside>

                <!-- DYNAMIC PRODUCT LISTING -->
                <div class="product-section">
                    <% if (filterError != null && !filterError.isEmpty()) { %>
                        <div class="filter-error-banner" role="alert">
                            <%= FormatUtil.escapeHtml(filterError) %>
                        </div>
                    <% } %>

                    <div class="product-toolbar">
                        <p>
                            Showing <strong><%= products.size() %></strong>
                            of <strong><%= totalProducts %></strong> products
                        </p>

                        <form action="${pageContext.request.contextPath}/products" method="get">
                            <% if (hasCategoryGroup) { %>
                                <input type="hidden" name="categoryGroup" value="<%= FormatUtil.escapeHtml(selectedCategoryGroup) %>">
                            <% } %>
                            <% if (!keyword.isEmpty()) { %>
                                <input type="hidden" name="keyword" value="<%= FormatUtil.escapeHtml(keyword) %>">
                            <% } %>
                            <% if (!selectedCategoryId.isEmpty()) { %>
                                <input type="hidden" name="categoryId" value="<%= FormatUtil.escapeHtml(selectedCategoryId) %>">
                            <% } %>
                            <% if (!selectedBrand.isEmpty()) { %>
                                <input type="hidden" name="brand" value="<%= FormatUtil.escapeHtml(selectedBrand) %>">
                            <% } %>
                            <% if (!selectedColour.isEmpty()) { %>
                                <input type="hidden" name="colour" value="<%= FormatUtil.escapeHtml(selectedColour) %>">
                            <% } %>
                            <% if (!selectedSize.isEmpty()) { %>
                                <input type="hidden" name="size" value="<%= FormatUtil.escapeHtml(selectedSize) %>">
                            <% } %>
                            <% if (!minPrice.isEmpty()) { %>
                                <input type="hidden" name="minPrice" value="<%= FormatUtil.escapeHtml(minPrice) %>">
                            <% } %>
                            <% if (!maxPrice.isEmpty()) { %>
                                <input type="hidden" name="maxPrice" value="<%= FormatUtil.escapeHtml(maxPrice) %>">
                            <% } %>
                            <% if (inStockOnly) { %>
                                <input type="hidden" name="inStock" value="true">
                            <% } %>

                            <label for="sortBy">Sort By:</label>
                            <select name="sortBy" id="sortBy" onchange="this.form.submit()">
                                <option value="newest" <%= "newest".equalsIgnoreCase(sortBy) ? "selected" : "" %>>Newest Arrivals</option>
                                <option value="price" <%= "price".equalsIgnoreCase(sortBy) ? "selected" : "" %>>Price</option>
                                <option value="name" <%= "name".equalsIgnoreCase(sortBy) ? "selected" : "" %>>Product Name</option>
                            </select>
                            <select name="sortDirection" aria-label="Sort direction" onchange="this.form.submit()">
                                <option value="DESC" <%= "DESC".equalsIgnoreCase(sortDirection) ? "selected" : "" %>>Descending</option>
                                <option value="ASC" <%= "ASC".equalsIgnoreCase(sortDirection) ? "selected" : "" %>>Ascending</option>
                            </select>
                        </form>
                    </div>

                    <div class="product-grid">
                        <% if (products.isEmpty()) { %>
                            <div class="no-products-message">
                                <h3>No products found</h3>
                                <p>Try changing or clearing your filters to see more products.</p>
                                <a href="${pageContext.request.contextPath}/products" class="primary-btn">VIEW ALL PRODUCTS</a>
                            </div>
                        <% } else { %>
                            <% String[] imageClasses = {"product-image-one", "product-image-two", "product-image-three", "product-image-four", "product-image-five", "product-image-six"}; %>
                            <% int productCardIndex = 0; %>
                            <% for (Product product : products) { %>
                                <% String categoryName = categoryNames.get(product.getCategoryId()); %>
                                <% String imageUrl = FormatUtil.resolveImageUrl(product.getImageUrl(), request.getContextPath()); %>
                                <% String imageClass = imageClasses[productCardIndex++ % imageClasses.length]; %>
                                <% String productUrl = request.getContextPath() + "/product?id=" + product.getProductId(); %>
                                <% boolean isWishlisted = wishlistedProductIds.contains(product.getProductId()); %>
                                <article class="product-card">
                                    <div class="product-image <%= imageClass %>" style="position: relative; overflow: hidden;">
                                        <a href="<%= productUrl %>" class="product-image-link">
                                            <% if (!imageUrl.isEmpty()) { %>
                                                <img src="<%= FormatUtil.escapeHtml(imageUrl) %>"
                                                     alt="<%= FormatUtil.escapeHtml(product.getProductName()) %>"
                                                     style="display:block; width:100%; height:100%; object-fit:cover;"
                                                     onerror="this.style.display='none';">
                                            <% } else { %>
                                                <div class="image-placeholder">FASHION</div>
                                            <% } %>
                                        </a>
                                        <form action="${pageContext.request.contextPath}/wishlist/toggle"
                                              method="post"
                                              class="wishlist-card-form">
                                            <input type="hidden" name="productId" value="<%= product.getProductId() %>">
                                            <input type="hidden" name="redirectTo" value="<%= FormatUtil.escapeHtml(currentListingUrl) %>">
                                            <button type="submit"
                                                    class="wishlist-heart-btn <%= isWishlisted ? "active" : "" %>"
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
                                        <a href="<%= productUrl %>"
                                           class="quick-view">VIEW PRODUCT &rarr;</a>
                                    </div>

                                    <div class="product-info">
                                        <span class="product-category"><%= FormatUtil.escapeHtml(categoryName == null ? "FASHION" : categoryName) %></span>
                                        <h3><a href="<%= productUrl %>"><%= FormatUtil.escapeHtml(product.getProductName()) %></a></h3>
                                        <p class="product-colour"><%= FormatUtil.escapeHtml(product.getColour()) %></p>
                                        <div class="product-price">&#8377;<%= FormatUtil.formatPrice(product.getPrice()) %></div>
                                    </div>
                                </article>
                            <% } %>
                        <% } %>
                    </div>

                    <% if (totalPages > 1) { %>
                        <nav class="pagination" aria-label="Product pages">
                            <% if (currentPage > 1) { %>
                                <a class="page-link" href="<%= buildPageUrl(request.getContextPath(), currentPage - 1, selectedCategoryGroup, keyword, selectedCategoryId, selectedBrand, selectedColour, selectedSize, minPrice, maxPrice, inStockOnly, sortBy, sortDirection) %>#shop-products">&larr; Prev</a>
                            <% } %>
                            <% for (int p = 1; p <= totalPages; p++) { %>
                                <a class="page-link <%= p == currentPage ? "active" : "" %>"
                                   href="<%= buildPageUrl(request.getContextPath(), p, selectedCategoryGroup, keyword, selectedCategoryId, selectedBrand, selectedColour, selectedSize, minPrice, maxPrice, inStockOnly, sortBy, sortDirection) %>#shop-products"><%= p %></a>
                            <% } %>
                            <% if (currentPage < totalPages) { %>
                                <a class="page-link" href="<%= buildPageUrl(request.getContextPath(), currentPage + 1, selectedCategoryGroup, keyword, selectedCategoryId, selectedBrand, selectedColour, selectedSize, minPrice, maxPrice, inStockOnly, sortBy, sortDirection) %>#shop-products">Next &rarr;</a>
                            <% } %>
                        </nav>
                    <% } %>
                </div>
            </div>
        </section>

        <% if (!hasCategoryGroup) { %>
        <!-- PROMOTIONAL SECTION -->
        <section class="promo-section">
            <div class="promo-content">
                <span>YOUR STYLE. YOUR RULES.</span>
                <h2>MAKE EVERY<br>LOOK COUNT.</h2>
                <p>Explore the collection and find styles that express who you are.</p>
                <a href="#shop-products" class="primary-btn">EXPLORE NOW &rarr;</a>
            </div>
        </section>
        <% } %>

    </main>

    <jsp:include page="/WEB-INF/views/partials/footer.jsp" />
    
    <script>
    document.getElementById("filter-form")
        .addEventListener("submit", function () {

            const selected =
                document.getElementById("homeSortOption").value;

            const values = selected.split("_");

            document.getElementById("homeSortBy").value = values[0];

            document.getElementById("homeSortDirection").value =
                values[1];

        });
</script>

</body>
</html>
