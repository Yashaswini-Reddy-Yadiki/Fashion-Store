# 1. FashionStore — Architecture Documentation

## 1.1 Technology Stack & Deployment Context

| Component | Technology / Version | Source |
| :--- | :--- | :--- |
| Language | Java `17` | `pom.xml` (`maven.compiler.release`) |
| Packaging | `war` (`maven-war-plugin 3.5.1`) | `pom.xml` |
| Web Spec | Jakarta Servlet `6.0.0`, Jakarta JSP `3.1.1` (`provided`) | `pom.xml`, `WEB-INF/web.xml` |
| Server | Apache Tomcat `10.1.62` | Jakarta EE 10 runtime |
| Database Driver | `com.mysql:mysql-connector-j:9.7.0` | `pom.xml` |
| Password Hashing | `org.mindrot:jbcrypt:0.4` | `pom.xml` |

---

## 1.2 Complete MVC Design Pattern

FashionStore implements a **Front-Filter + MVC + DAO** architecture:

```mermaid
flowchart LR
    subgraph Client["Presentation Tier (Browser)"]
        UI["HTML5 / CSS3 / Vanilla JS"]
    end

    subgraph WebTier["Web Tier (Tomcat 10.1 / Jakarta EE)"]
        Filter["Front Filter: AppSecurityFilter (/*)"]
        Controller["Controllers: 17 HttpServlets (com.fashionstore.controller)"]
        View["Views: 12 JSPs + 2 Partials (/WEB-INF/views/)"]
        UtilWeb["FormatUtil (XSS escape, INR format, URL resolve)"]
    end

    subgraph ServiceDataTier["Data Access & Domain Tier"]
        Model["Models: 10 POJOs (com.fashionstore.model)"]
        DAOInt["DAO Interfaces: 9 Contracts (com.fashionstore.dao)"]
        DAOImpl["DAO Implementations: 9 JDBC Classes (com.dao.impl)"]
        DBUtil["DBConnection (DriverManager + db.properties / Env Vars)"]
    end

    subgraph DBTier["Persistence Tier"]
        MySQL[("MySQL: fashion_store (9 InnoDB Tables)")]
    end

    UI -->|"HTTP GET / POST"| Filter
    Filter -->|"Auth + Admin Guard + Header Counts"| Controller
    Controller -->|"Calls interface methods"| DAOInt
    DAOInt -.->|"Implemented by"| DAOImpl
    DAOImpl -->|"Gets Connection"| DBUtil
    DBUtil -->|"JDBC TCP"| MySQL
    MySQL -->|"ResultSet"| DAOImpl
    DAOImpl -->|"Populates POJOs"| Model
    Model -->|"Passed via request attributes"| Controller
    Controller -->|"RequestDispatcher.forward"| View
    View -->|"Uses"| UtilWeb
    View -->|"Rendered HTML"| UI
```

### Layer Responsibilities

| Layer | Package / Directory | Responsibility |
| :--- | :--- | :--- |
| **View** | `src/main/webapp/WEB-INF/views/` | Renders HTML; hidden inside `WEB-INF` so direct browser access is blocked |
| **Filter** | `com.fashionstore.filter` | Enforces UTF-8, route login checks, `/admin` guard, and header cart/wishlist badges |
| **Controller** | `com.fashionstore.controller` | Validates HTTP params, manages `HttpSession`, invokes DAOs, forwards to JSP or sends 302 PRG redirects |
| **Model** | `com.fashionstore.model` | Encapsulates table rows and view DTOs (`CartDisplayItem`) |
| **DAO Interface** | `com.fashionstore.dao` | Decouples servlets from SQL/JDBC specifics |
| **DAO Impl** | `com.dao.impl` | Executes `PreparedStatement` queries, row locks (`FOR UPDATE`), and JDBC transactions |
| **Utilities** | `com.fashionstore.util` | `DBConnection`, `FormatUtil`, `SecurityUtil` |

---

## 1.3 Class Diagrams

### 1.3.1 Domain Model Class Diagram (`com.fashionstore.model`)

```mermaid
classDiagram
    class User {
        -int userId
        -String fullName
        -String email
        -String phone
        -String passwordHash
        -String addressLine
        -String city
        -String state
        -String pincode
        -Timestamp createdAt
    }

    class Category {
        -int categoryId
        -String categoryName
        -String description
    }

    class Product {
        -int productId
        -int categoryId
        -String productName
        -String description
        -String brand
        -String colour
        -BigDecimal price
        -String imageUrl
        -boolean isActive
        -Timestamp createdAt
    }

    class ProductVariant {
        -int variantId
        -int productId
        -String size
        -int stockQuantity
    }

    class Cart {
        -int cartId
        -int userId
        -Timestamp createdAt
    }

    class CartItem {
        -int cartItemId
        -int cartId
        -int variantId
        -int quantity
    }

    class CartDisplayItem {
        -CartItem cartItem
        -Product product
        -ProductVariant variant
        -BigDecimal lineTotal
        +CartDisplayItem(cartItem, product, variant)
    }

    class Order {
        -int orderId
        -String orderNumber
        -int userId
        -Timestamp orderDate
        -String orderStatus
        -String paymentMethod
        -BigDecimal totalAmount
        -String shippingName
        -String shippingPhone
        -String shippingAddressLine
        -String shippingCity
        -String shippingState
        -String shippingPincode
    }

    class OrderItem {
        -int orderItemId
        -int orderId
        -int variantId
        -int quantity
        -BigDecimal unitPrice
    }

    class WishlistItem {
        -int wishlistItemId
        -int userId
        -int productId
        -Timestamp createdAt
    }

    Category "1" --> "0..*" Product : categorizes
    Product "1" --> "0..*" ProductVariant : has variants
    User "1" --> "0..1" Cart : owns
    Cart "1" --> "0..*" CartItem : contains
    ProductVariant "1" --> "0..*" CartItem : referenced by
    User "1" --> "0..*" Order : places
    Order "1" --> "1..*" OrderItem : contains
    ProductVariant "1" --> "0..*" OrderItem : ordered as
    User "1" --> "0..*" WishlistItem : saves
    Product "1" --> "0..*" WishlistItem : saved in
    CartDisplayItem o-- CartItem
    CartDisplayItem o-- Product
    CartDisplayItem o-- ProductVariant
```

### 1.3.2 Controller, Filter & DAO Architecture Class Diagram

```mermaid
classDiagram
    class HttpServlet {
        <<jakarta.servlet.http>>
    }
    class Filter {
        <<jakarta.servlet>>
    }

    class AppSecurityFilter {
        -CartDAO cartDAO
        -CartItemDAO cartItemDAO
        -WishlistDAO wishlistDAO
        +doFilter(req, res, chain)
        -requiresLogin(path) boolean
    }

    class HomeServlet {
        -ProductDAO productDAO
        -CategoryDAO categoryDAO
        -WishlistDAO wishlistDAO
        +doGet(req, res)
    }
    class SearchServlet {
        -ProductDAO productDAO
        -CategoryDAO categoryDAO
        -WishlistDAO wishlistDAO
        +doGet(req, res)
    }
    class ProductDetailsServlet {
        -ProductDAO productDAO
        -CategoryDAO categoryDAO
        -ProductVariantDAO variantDAO
        -WishlistDAO wishlistDAO
        +doGet(req, res)
    }
    class RegistrationServlet {
        -UserDAO userDAO
        +doGet(req, res)
        +doPost(req, res)
    }
    class LoginServlet {
        -UserDAO userDAO
        +doGet(req, res)
        +doPost(req, res)
    }
    class LogoutServlet {
        +doGet(req, res)
        +doPost(req, res)
    }
    class ProfileServlet {
        -UserDAO userDAO
        +doGet(req, res)
        +doPost(req, res)
    }
    class CartServlet {
        -CartDAO cartDAO
        -CartItemDAO cartItemDAO
        -ProductDAO productDAO
        -ProductVariantDAO variantDAO
        +doGet(req, res)
    }
    class AddToCartServlet {
        -CartDAO cartDAO
        -CartItemDAO cartItemDAO
        -ProductVariantDAO variantDAO
        +doPost(req, res)
    }
    class UpdateCartServlet {
        -CartDAO cartDAO
        -CartItemDAO cartItemDAO
        -ProductVariantDAO variantDAO
        +doPost(req, res)
    }
    class RemoveCartServlet {
        -CartDAO cartDAO
        -CartItemDAO cartItemDAO
        +doPost(req, res)
    }
    class CheckoutServlet {
        -UserDAO userDAO
        -CartDAO cartDAO
        -CartItemDAO cartItemDAO
        -OrderDAO orderDAO
        +doGet(req, res)
        +doPost(req, res)
    }
    class OrderConfirmationServlet {
        -OrderDAO orderDAO
        +doGet(req, res)
    }
    class MyOrdersServlet {
        -OrderDAO orderDAO
        +doGet(req, res)
    }
    class OrderDetailsServlet {
        -OrderDAO orderDAO
        -OrderItemDAO orderItemDAO
        -ProductDAO productDAO
        -ProductVariantDAO variantDAO
        +doGet(req, res)
    }
    class WishlistServlet {
        -WishlistDAO wishlistDAO
        -CategoryDAO categoryDAO
        +doGet(req, res)
    }
    class ToggleWishlistServlet {
        -WishlistDAO wishlistDAO
        -ProductDAO productDAO
        +doPost(req, res)
    }

    Filter <|.. AppSecurityFilter
    HttpServlet <|-- HomeServlet
    HttpServlet <|-- SearchServlet
    HttpServlet <|-- ProductDetailsServlet
    HttpServlet <|-- RegistrationServlet
    HttpServlet <|-- LoginServlet
    HttpServlet <|-- LogoutServlet
    HttpServlet <|-- ProfileServlet
    HttpServlet <|-- CartServlet
    HttpServlet <|-- AddToCartServlet
    HttpServlet <|-- UpdateCartServlet
    HttpServlet <|-- RemoveCartServlet
    HttpServlet <|-- CheckoutServlet
    HttpServlet <|-- OrderConfirmationServlet
    HttpServlet <|-- MyOrdersServlet
    HttpServlet <|-- OrderDetailsServlet
    HttpServlet <|-- WishlistServlet
    HttpServlet <|-- ToggleWishlistServlet
```

### 1.3.3 DAO Interface, Implementation & Utility Class Diagram

```mermaid
classDiagram
    class DBConnection {
        -Properties CONFIG$
        +getConfigValue(envKey, propKey)$ String
        +getConnection()$ Connection
    }
    class FormatUtil {
        +escapeHtml(value)$ String
        +formatPrice(price)$ String
        +resolveImageUrl(imageUrl, contextPath)$ String
    }
    class SecurityUtil {
        +isAdmin(session)$ boolean
        +getOrCreateCsrfToken(session)$ String
        +isValidCsrf(request)$ boolean
    }

    class UserDAO { <<interface>> }
    class CategoryDAO { <<interface>> }
    class ProductDAO { <<interface>> }
    class ProductVariantDAO { <<interface>> }
    class CartDAO { <<interface>> }
    class CartItemDAO { <<interface>> }
    class OrderDAO { <<interface>> }
    class OrderItemDAO { <<interface>> }
    class WishlistDAO { <<interface>> }

    UserDAO <|.. UserDAOImpl
    CategoryDAO <|.. CategoryDAOImpl
    ProductDAO <|.. ProductDAOImpl
    ProductVariantDAO <|.. ProductVariantDAOImpl
    CartDAO <|.. CartDAOImpl
    CartItemDAO <|.. CartItemDAOImpl
    OrderDAO <|.. OrderDAOImpl
    OrderItemDAO <|.. OrderItemDAOImpl
    WishlistDAO <|.. WishlistDAOImpl

    UserDAOImpl ..> DBConnection : gets connection
    CategoryDAOImpl ..> DBConnection : gets connection
    ProductDAOImpl ..> DBConnection : gets connection
    ProductVariantDAOImpl ..> DBConnection : gets connection
    CartDAOImpl ..> DBConnection : gets connection
    CartItemDAOImpl ..> DBConnection : gets connection
    OrderDAOImpl ..> DBConnection : gets connection
    OrderItemDAOImpl ..> DBConnection : gets connection
    WishlistDAOImpl ..> DBConnection : gets connection
```

---

## 1.4 Database Entity-Relationship Overview

```mermaid
erDiagram
    users ||--o| carts : "user_id (UNIQUE)"
    users ||--o{ orders : "user_id"
    users ||--o{ wishlist_items : "user_id (CASCADE)"
    categories ||--o{ products : "category_id"
    products ||--o{ product_variants : "product_id"
    products ||--o{ wishlist_items : "product_id (CASCADE)"
    carts ||--o{ cart_items : "cart_id"
    product_variants ||--o{ cart_items : "variant_id"
    orders ||--o{ order_items : "order_id"
    product_variants ||--o{ order_items : "variant_id"
```

> See [database.md](database.md) for every column, constraint, index, and Java class mapping.

---

## 1.5 Cross-Cutting Security & Filter Flow (`AppSecurityFilter`)

```mermaid
flowchart TD
    In["HTTP Request -> AppSecurityFilter (/*)"] --> Enc["Set UTF-8 encoding"]
    Enc --> Asset{"URI starts with /assets/?"}
    Asset -->|"Yes"| ChainAsset["chain.doFilter -> Static asset"]
    Asset -->|"No"| Sess["Get existing HttpSession (create=false)"]
    Sess --> AdmFlag["Compute isAdmin via SecurityUtil.isAdmin(session)"]
    AdmFlag --> Prot{"Protected route? (/cart, /cart/*, /wishlist, /wishlist/*, /checkout, /profile, /my-orders, /order-details, /order-confirmation, /admin*)"}
    Prot -->|"Yes and userId == null"| RedirLogin["302 Redirect -> /login"]
    Prot -->|"No or userId != null"| AdminPath{"Starts with /admin and !isAdmin?"}
    AdminPath -->|"Yes"| Err403["403 Forbidden"]
    AdminPath -->|"No"| LoggedIn{"Logged in?"}
    LoggedIn -->|"Yes"| LoadBadges["Query headerCartCount (getTotalCartQuantity) & headerWishlistCount (getWishlistCount)"]
    LoggedIn -->|"No"| ZeroBadges["Set counts = 0"]
    LoadBadges --> Chain["chain.doFilter -> Target Servlet"]
    ZeroBadges --> Chain
```

---

## 1.6 Sequence Diagrams for All Important Application Flows

### 1.6.1 Catalog Browsing, Men/Women & Multi-Facet Filtering (`HomeServlet`)

```mermaid
sequenceDiagram
    actor B as Browser
    participant F as AppSecurityFilter
    participant H as HomeServlet
    participant CDAO as CategoryDAOImpl
    participant PDAO as ProductDAOImpl
    participant WDAO as WishlistDAOImpl
    participant DB as MySQL
    participant J as home.jsp

    B->>F: GET /products?categoryGroup=men&brand=Nike&page=1
    F->>H: chain.doFilter (sets header counts if logged in)
    H->>H: Clean & validate keyword, categoryId, categoryGroup, brand, colour, size, minPrice, maxPrice, inStock, sortBy, page
    H->>CDAO: getAllCategories()
    CDAO->>DB: SELECT * FROM categories ORDER BY category_name
    H->>PDAO: getAllBrands()
    PDAO->>DB: SELECT DISTINCT brand FROM products WHERE is_active=TRUE ...
    H->>PDAO: countMatchingProducts(...)
    PDAO->>DB: SELECT COUNT(*) FROM products p WHERE p.is_active=TRUE AND ...
    H->>PDAO: findProducts(..., offset, PAGE_SIZE=9)
    PDAO->>DB: SELECT p.* FROM products p WHERE ... ORDER BY ... LIMIT 9 OFFSET 0
    alt User logged in
        H->>WDAO: getWishlistedProductIds(userId)
        WDAO->>DB: SELECT w.product_id FROM wishlist_items w ...
    end
    H->>J: Forward with categories, brands, products, pagination & filter attributes
    J-->>B: Rendered HTML (with header.jsp & footer.jsp)
```

### 1.6.2 Keyword Search & Product Details (`SearchServlet`, `ProductDetailsServlet`)

```mermaid
sequenceDiagram
    actor B as Browser
    participant S as SearchServlet (/search)
    participant PD as ProductDetailsServlet (/product)
    participant PDAO as ProductDAOImpl
    participant VDAO as ProductVariantDAOImpl
    participant WDAO as WishlistDAOImpl
    participant DB as MySQL

    Note over B,DB: KEYWORD SEARCH
    B->>S: GET /search?keyword=shirt&page=1
    S->>S: Validate categoryId, minPrice, maxPrice (400 if invalid)
    S->>PDAO: countMatchingProducts & findProducts (PAGE_SIZE=12)
    PDAO->>DB: SELECT ... LIKE %shirt% LIMIT 12 OFFSET 0
    S-->>B: Forward -> search-results.jsp

    Note over B,DB: PRODUCT DETAILS
    B->>PD: GET /product?id=101
    PD->>PDAO: getProductById(101)
    PDAO->>DB: SELECT * FROM products WHERE product_id = 101
    PD->>VDAO: getAvailableVariantsByProductId(101)
    VDAO->>DB: SELECT * FROM product_variants WHERE product_id=101 AND stock_quantity > 0
    opt Logged in
        PD->>WDAO: isInWishlist(userId, 101)
    end
    PD-->>B: Forward -> product-details.jsp
```

### 1.6.3 User Registration, Login, Profile & Logout

```mermaid
sequenceDiagram
    actor B as Browser
    participant Reg as RegistrationServlet
    participant Log as LoginServlet
    participant Prof as ProfileServlet
    participant Out as LogoutServlet
    participant UDAO as UserDAOImpl
    participant DB as MySQL

    Note over B,DB: REGISTRATION
    B->>Reg: POST /register (fullName, email, phone, password, confirmPassword, address)
    Reg->>UDAO: emailExists(email) & phoneExists(phone)
    UDAO->>DB: SELECT 1 FROM users WHERE email=? / phone=?
    Reg->>Reg: BCrypt.hashpw(password, BCrypt.gensalt(12))
    Reg->>UDAO: registerUser(user)
    UDAO->>DB: INSERT INTO users (...)
    Reg-->>B: 302 Redirect -> /register?success=1

    Note over B,DB: LOGIN
    B->>Log: POST /login (email, password)
    Log->>UDAO: loginUser(email, password)
    UDAO->>DB: SELECT * FROM users WHERE email=?
    UDAO->>UDAO: BCrypt.checkpw(password, hash)
    Log->>Log: request.changeSessionId() + set userId, loggedInUser, userName, userEmail
    Log-->>B: 302 Redirect -> /products

    Note over B,DB: PROFILE UPDATE
    B->>Prof: POST /profile (fullName, phone, addressLine, city, state, pincode)
    Prof->>Prof: Validate lengths & 6-digit pincode
    Prof->>UDAO: getUserById(userId) -> updateUser(user)
    UDAO->>DB: UPDATE users SET ... WHERE user_id=?
    Prof-->>B: 302 Redirect -> /profile?updated=1

    Note over B,DB: LOGOUT
    B->>Out: GET / POST /logout
    Out->>Out: session.invalidate()
    Out-->>B: 302 Redirect -> /login?logout=success
```

### 1.6.4 Shopping Cart Lifecycle (Add, View, Update, Remove)

```mermaid
sequenceDiagram
    actor B as Browser
    participant Add as AddToCartServlet (/cart/add)
    participant CartS as CartServlet (/cart)
    participant Upd as UpdateCartServlet (/cart/update)
    participant Rem as RemoveCartServlet (/cart/remove)
    participant CDAO as CartDAOImpl
    participant CIDAO as CartItemDAOImpl
    participant DB as MySQL

    B->>Add: POST /cart/add (variantId, quantity)
    Add->>CDAO: getOrCreateCart(userId)
    CDAO->>DB: INSERT INTO carts (user_id) VALUES (?) ON DUPLICATE KEY UPDATE cart_id=cart_id
    Add->>CIDAO: addOrUpdateCartItem(cartItem)
    CIDAO->>DB: BEGIN -> lockVariant (FOR UPDATE) -> lock cart_items -> check stock -> INSERT/UPDATE -> COMMIT
    Add-->>B: 302 Redirect -> /cart?added=1

    B->>CartS: GET /cart
    CartS->>CIDAO: getCartItemsByCartId(cartId) & getCartSubtotal(cartId)
    CartS-->>B: Forward -> cart.jsp (CartDisplayItem list + subtotal)

    B->>Upd: POST /cart/update (cartItemId, quantity)
    Upd->>CIDAO: Verify cart ownership -> updateQuantity(cartItemId, quantity) with FOR UPDATE stock lock
    Upd-->>B: 302 Redirect -> /cart?updated=1

    B->>Rem: POST /cart/remove (cartItemId)
    Rem->>CIDAO: Verify cart ownership -> removeCartItem(cartItemId)
    Rem-->>B: 302 Redirect -> /cart?removed=1
```

### 1.6.5 Transactional Checkout & Order Confirmation (`CheckoutServlet`, `OrderDAOImpl`, `OrderConfirmationServlet`)

```mermaid
sequenceDiagram
    actor B as Browser
    participant CO as CheckoutServlet (/checkout)
    participant ODAO as OrderDAOImpl
    participant DB as MySQL (InnoDB)
    participant OC as OrderConfirmationServlet

    B->>CO: GET /checkout
    CO->>DB: Load User + Cart + CartItems + Subtotal
    CO-->>B: Render checkout.jsp (Address + Payment Method Dropdown)

    B->>CO: POST /checkout (shipping fields + paymentMethod in COD/UPI/CARD/NET_BANKING)
    CO->>CO: Validate fields, 6-digit pincode, paymentMethod; generate FS-... orderNumber
    CO->>ODAO: placeOrder(order, cartId)
    ODAO->>DB: setAutoCommit(false)
    ODAO->>DB: SELECT cart_id FROM carts WHERE cart_id=? AND user_id=? FOR UPDATE
    ODAO->>DB: SELECT cart_items + variants + products FOR UPDATE
    ODAO->>ODAO: Check is_active && stock >= qty; compute server-side totalAmount
    ODAO->>DB: INSERT INTO orders (...)
    ODAO->>DB: Batch INSERT INTO order_items (unit_price snapshot)
    ODAO->>DB: UPDATE product_variants SET stock_quantity = stock_quantity - qty WHERE stock_quantity >= qty
    ODAO->>DB: DELETE FROM cart_items WHERE cart_id=?
    ODAO->>DB: COMMIT (or ROLLBACK on failure)
    CO-->>B: 302 Redirect -> /order-confirmation?orderNumber=FS-...

    B->>OC: GET /order-confirmation?orderNumber=FS-...
    OC->>ODAO: getOrderByOrderNumber(orderNumber) + check order.userId == session userId
    OC-->>B: Forward -> order-confirmation.jsp
```

### 1.6.6 Order History, Order Tracking & Status State Machine (`MyOrdersServlet`, `OrderDetailsServlet`)

```mermaid
sequenceDiagram
    actor B as Browser
    participant MO as MyOrdersServlet (/my-orders)
    participant OD as OrderDetailsServlet (/order-details)
    participant ODAO as OrderDAOImpl
    participant OIDAO as OrderItemDAOImpl
    participant DB as MySQL

    B->>MO: GET /my-orders
    MO->>ODAO: getOrdersByUserId(userId)
    ODAO->>DB: SELECT * FROM orders WHERE user_id=? ORDER BY order_date DESC
    MO-->>B: Forward -> my-orders.jsp

    B->>OD: GET /order-details?id=12
    OD->>ODAO: getOrderByIdAndUserId(12, userId)
    OD->>OIDAO: getOrderItemsByOrderId(12)
    OD->>DB: Resolve ProductVariant & Product per OrderItem
    OD-->>B: Forward -> order-details.jsp (timeline + items + address + payment)
```

```mermaid
stateDiagram-v2
    [*] --> PLACED : Checkout succeeds
    PLACED --> CONFIRMED : OrderDAOImpl.updateOrderStatus
    PLACED --> CANCELLED : OrderDAOImpl.cancelOrder (restores variant stock)
    CONFIRMED --> SHIPPED : OrderDAOImpl.updateOrderStatus
    CONFIRMED --> CANCELLED : OrderDAOImpl.cancelOrder (restores variant stock)
    SHIPPED --> DELIVERED : OrderDAOImpl.updateOrderStatus
    DELIVERED --> [*]
    CANCELLED --> [*]
```

### 1.6.7 Wishlist View & Toggle Flow (`WishlistServlet`, `ToggleWishlistServlet`)

```mermaid
sequenceDiagram
    actor B as Browser
    participant F as AppSecurityFilter
    participant TW as ToggleWishlistServlet (/wishlist/toggle)
    participant WS as WishlistServlet (/wishlist)
    participant WDAO as WishlistDAOImpl
    participant DB as MySQL

    B->>F: POST /wishlist/toggle (productId, action, redirectTo)
    alt Not logged in
        F-->>B: 302 Redirect -> /login
    else Logged in
        F->>TW: chain.doFilter
        TW->>DB: Verify product exists & is_active=TRUE
        TW->>WDAO: addToWishlist / removeFromWishlist / toggleWishlist
        WDAO->>DB: INSERT IGNORE / DELETE FROM wishlist_items
        TW->>TW: sanitizeRedirect(redirectTo)
        TW-->>B: 302 Redirect back to local page
    end

    B->>WS: GET /wishlist
    WS->>WDAO: getWishlistProductsByUserId(userId)
    WS-->>B: Forward -> wishlist.jsp
```

---

## 1.7 Implemented vs. Incomplete / Unwired Features (Verified Audit)

```mermaid
flowchart LR
    subgraph Active["Implemented & Wired"]
        A1["Catalog + Men/Women + Filters + Pagination"]
        A2["Search + Product Details"]
        A3["Register + Login + Logout + Profile"]
        A4["Cart + Multi-Mode Checkout + Orders"]
        A5["Wishlist + Header Count Badges"]
    end

    subgraph Unwired["Exists in Code Only (No Route / UI)"]
        U1["OrderDAOImpl.cancelOrder & updateOrder"]
        U2["OrderDAOImpl.updateOrderStatus & deleteOrder"]
        U3["UserDAOImpl.updatePassword"]
        U4["ProductDAOImpl CRUD (add/update/delete)"]
        U5["SecurityUtil CSRF helpers"]
    end

    subgraph Gaps["Referenced / Missing"]
        G1["/admin/products link in header.jsp -> 404"]
        G2["/login?logout=success message not rendered in login.jsp"]
        G3["No connection pool (DriverManager per call)"]
        G4["No .sql script in repo; no JUnit tests in src/test/java"]
    end
```

- **Important security note**: CSRF token validation is intentionally disabled in `AppSecurityFilter` and JSP forms; `SecurityUtil.getOrCreateCsrfToken` and `SecurityUtil.isValidCsrf` remain unused in `com.fashionstore.util`.
- **Important performance note**: `AppSecurityFilter` queries `carts`, `cart_items`, and `wishlist_items` on every non-asset request for logged-in users, and `CartServlet` / `OrderDetailsServlet` resolve product/variant rows per item in a loop rather than via SQL `JOIN` queries.
