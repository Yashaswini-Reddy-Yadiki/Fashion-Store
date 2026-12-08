# 2. FashionStore — Database Documentation

> [!NOTE]
> No `.sql` DDL or seed script is stored in the repository. All table names, column definitions, keys, defaults, and `CHECK` constraints below were verified directly from the live `fashion_store` MySQL schema (`INFORMATION_SCHEMA.COLUMNS` and `SHOW CREATE TABLE`).

---

## 2.1 Database Connection Architecture

```mermaid
flowchart LR
    Env["OS Environment Variables (FASHIONSTORE_DB_URL, USER, PASSWORD)"] -->|"Checked first"| Config["DBConnection.getConfigValue()"]
    Props["src/main/resources/db.properties (db.url, db.username, db.password)"] -->|"Fallback"| Config
    Config -->|"Loaded into DriverManager"| Conn["DBConnection.getConnection() (com.mysql.cj.jdbc.Driver)"]
    Conn -->|"New TCP Connection per DAO call"| MySQL[("MySQL: fashion_store (InnoDB, utf8mb4)")]
```

| Property | Env Variable Override | `db.properties` Key | Role |
| :--- | :--- | :--- | :--- |
| JDBC URL | `FASHIONSTORE_DB_URL` | `db.url` | Points to `localhost:3306/fashion_store` (`serverTimezone=Asia/Kolkata`) |
| DB Username | `FASHIONSTORE_DB_USER` | `db.username` | MySQL login user |
| DB Password | `FASHIONSTORE_DB_PASSWORD` | `db.password` | MySQL login password |
| Admin Allowlist | `FASHIONSTORE_ADMIN_EMAILS` | `admin.emails` | Comma-separated emails read by `SecurityUtil.isAdmin` (not a DB column) |

- **Connection Lifecycle**: Every DAO method opens a fresh connection via `try (Connection con = DBConnection.getConnection())` and closes it automatically via try-with-resources. No connection pool (e.g., HikariCP or JNDI `DataSource`) is configured.

---

## 2.2 Complete Entity-Relationship Diagram

```mermaid
erDiagram
    users ||--o| carts : "1:0..1 via user_id"
    users ||--o{ orders : "1:N via user_id"
    users ||--o{ wishlist_items : "1:N via user_id (CASCADE)"
    categories ||--o{ products : "1:N via category_id"
    products ||--o{ product_variants : "1:N via product_id"
    products ||--o{ wishlist_items : "1:N via product_id (CASCADE)"
    carts ||--o{ cart_items : "1:N via cart_id"
    product_variants ||--o{ cart_items : "1:N via variant_id"
    orders ||--o{ order_items : "1:N via order_id"
    product_variants ||--o{ order_items : "1:N via variant_id"

    users {
        int user_id PK
        varchar(100) full_name
        varchar(254) email UK
        varchar(20) phone
        varchar(255) password_hash
        varchar(255) address_line
        varchar(100) city
        varchar(100) state
        varchar(10) pincode
        timestamp created_at
    }
    categories {
        int category_id PK
        varchar(80) category_name UK
        varchar(255) description
    }
    products {
        int product_id PK
        int category_id FK
        varchar(150) product_name
        text description
        varchar(100) brand
        varchar(50) colour
        decimal(10_2) price
        varchar(500) image_url
        tinyint(1) is_active
        timestamp created_at
    }
    product_variants {
        int variant_id PK
        int product_id FK
        varchar(20) size
        int stock_quantity
    }
    carts {
        int cart_id PK
        int user_id FK
        timestamp created_at
    }
    cart_items {
        int cart_item_id PK
        int cart_id FK
        int variant_id FK
        int quantity
    }
    orders {
        int order_id PK
        varchar(30) order_number UK
        int user_id FK
        timestamp order_date
        varchar(20) order_status
        varchar(20) payment_method
        decimal(12_2) total_amount
        varchar(100) shipping_name
        varchar(20) shipping_phone
        varchar(255) shipping_address_line
        varchar(100) shipping_city
        varchar(100) shipping_state
        varchar(10) shipping_pincode
    }
    order_items {
        int order_item_id PK
        int order_id FK
        int variant_id FK
        int quantity
        decimal(10_2) unit_price
    }
    wishlist_items {
        int wishlist_item_id PK
        int user_id FK
        int product_id FK
        timestamp created_at
    }
```

---

## 2.3 Table Relationships & Foreign-Key Matrix

| Child Table | FK Column | Parent Table | Referenced PK | Cardinality | On Delete Behavior |
| :--- | :--- | :--- | :--- | :--- | :--- |
| `products` | `category_id` | `categories` | `category_id` | Many-to-One | Default (`RESTRICT`) |
| `product_variants` | `product_id` | `products` | `product_id` | Many-to-One | Default (`RESTRICT`) |
| `carts` | `user_id` | `users` | `user_id` | One-to-One (`UNIQUE`) | Default (`RESTRICT`) |
| `cart_items` | `cart_id` | `carts` | `cart_id` | Many-to-One | Default (`RESTRICT`) |
| `cart_items` | `variant_id` | `product_variants` | `variant_id` | Many-to-One | Default (`RESTRICT`) |
| `orders` | `user_id` | `users` | `user_id` | Many-to-One | Default (`RESTRICT`) |
| `order_items` | `order_id` | `orders` | `order_id` | Many-to-One | Default (`RESTRICT`) |
| `order_items` | `variant_id` | `product_variants` | `variant_id` | Many-to-One | Default (`RESTRICT`) |
| `wishlist_items` | `user_id` | `users` | `user_id` | Many-to-One | `ON DELETE CASCADE` |
| `wishlist_items` | `product_id` | `products` | `product_id` | Many-to-One | `ON DELETE CASCADE` |

---

## 2.4 Table-by-Table Column Reference & Associated Java Classes

### 2.4.1 `users`
Stores registered customer accounts, BCrypt password hashes, and default shipping addresses.

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `user_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `full_name` | `varchar(100)` | NO | — | Customer full name |
| `email` | `varchar(254)` | NO | `UNI` | Login identifier (normalized lowercase in Java) |
| `phone` | `varchar(20)` | NO | — | Contact phone (checked in `RegistrationServlet`, not DB-unique) |
| `password_hash` | `varchar(255)` | NO | — | Salted BCrypt hash (`BCrypt.gensalt(12)`) |
| `address_line` | `varchar(255)` | YES | `NULL` | Optional street address |
| `city` | `varchar(100)` | NO | — | City name |
| `state` | `varchar(100)` | NO | — | State name |
| `pincode` | `varchar(10)` | NO | — | 6-digit postal PIN code |
| `created_at` | `timestamp` | NO | `CURRENT_TIMESTAMP` | Registration timestamp |

- **Associated Java Classes**: `User` (Model), `UserDAO` / `UserDAOImpl`, `RegistrationServlet`, `LoginServlet`, `ProfileServlet`, `CheckoutServlet`.

---

### 2.4.2 `categories`
Defines product categories (e.g., `Men - T-Shirts`, `Women - Dresses`, `Footwear`, `Accessories`).

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `category_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `category_name` | `varchar(80)` | NO | `UNI` | Display name; `Men...` / `Women...` prefix drives `categoryGroup` filtering |
| `description` | `varchar(255)` | YES | `NULL` | Optional category description |

- **Associated Java Classes**: `Category` (Model), `CategoryDAO` / `CategoryDAOImpl`, `HomeServlet`, `SearchServlet`, `ProductDetailsServlet`, `WishlistServlet`.

---

### 2.4.3 `products`
Master catalog table storing product metadata, pricing, image path, and soft-visibility status.

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `product_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `category_id` | `int` | NO | `MUL` (`FK -> categories.category_id`) | Product category |
| `product_name` | `varchar(150)` | NO | — | Product title |
| `description` | `text` | YES | `NULL` | Detailed description |
| `brand` | `varchar(100)` | YES | `NULL` | Brand name (used in brand filter & display) |
| `colour` | `varchar(50)` | NO | — | Primary colour |
| `price` | `decimal(10,2)` | NO | — | Unit selling price (`CHECK (price > 0)`) |
| `image_url` | `varchar(500)` | NO | — | Relative path (`assets/images/products/...`) or external URL |
| `is_active` | `tinyint(1)` | NO | Default `1` | Soft-active flag (`1` = visible/purchasable) |
| `created_at` | `timestamp` | NO | `CURRENT_TIMESTAMP` | Used for `Newest Arrivals` sorting |

- **Constraints**: `products_chk_1`: `price > 0`; `products_ibfk_1`: `FK category_id`.
- **Associated Java Classes**: `Product` (Model), `ProductDAO` / `ProductDAOImpl`, `HomeServlet`, `SearchServlet`, `ProductDetailsServlet`, `CartServlet`, `OrderDetailsServlet`, `ToggleWishlistServlet`, `WishlistDAOImpl`, `CartItemDAOImpl`, `OrderDAOImpl`.

---

### 2.4.4 `product_variants`
Stores size-specific inventory for each product.

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `variant_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `product_id` | `int` | NO | `MUL` (`FK -> products.product_id`), `UNIQUE (product_id, size)` | Parent product |
| `size` | `varchar(20)` | NO | — | Size label (`S`, `M`, `L`, `XL`, `6`–`10`, etc.) |
| `stock_quantity` | `int` | NO | Default `0` | Available inventory (`CHECK (stock_quantity >= 0)`) |

- **Constraints**: `UNIQUE (product_id, size)`, `product_variants_chk_1`: `stock_quantity >= 0`.
- **Associated Java Classes**: `ProductVariant` (Model), `ProductVariantDAO` / `ProductVariantDAOImpl`, `ProductDetailsServlet`, `AddToCartServlet`, `UpdateCartServlet`, `CartServlet`, `OrderDetailsServlet`, `CartItemDAOImpl`, `OrderDAOImpl`.

---

### 2.4.5 `carts`
Persistent shopping cart header (strictly one row per user).

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `cart_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `user_id` | `int` | NO | `UNI` (`FK -> users.user_id`) | Owning user (`UNIQUE` enforces 1:1) |
| `created_at` | `timestamp` | NO | `CURRENT_TIMESTAMP` | Cart creation timestamp |

- **Associated Java Classes**: `Cart` (Model), `CartDAO` / `CartDAOImpl`, `AppSecurityFilter`, `AddToCartServlet`, `CartServlet`, `UpdateCartServlet`, `RemoveCartServlet`, `CheckoutServlet`, `OrderDAOImpl`.

---

### 2.4.6 `cart_items`
Line items inside a user's cart.

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `cart_item_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `cart_id` | `int` | NO | `MUL` (`FK -> carts.cart_id`), `UNIQUE (cart_id, variant_id)` | Parent cart |
| `variant_id` | `int` | NO | `MUL` (`FK -> product_variants.variant_id`) | Selected size variant |
| `quantity` | `int` | NO | Default `1` | Desired quantity (`CHECK (quantity > 0)`) |

- **Constraints**: `UNIQUE (cart_id, variant_id)`, `cart_items_chk_1`: `quantity > 0`.
- **Associated Java Classes**: `CartItem` (Model), `CartDisplayItem` (DTO), `CartItemDAO` / `CartItemDAOImpl`, `AppSecurityFilter`, `AddToCartServlet`, `CartServlet`, `UpdateCartServlet`, `RemoveCartServlet`, `CheckoutServlet`, `OrderDAOImpl`.

---

### 2.4.7 `orders`
Order header storing immutable order identity, status, payment mode, total amount, and shipping address snapshot.

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `order_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `order_number` | `varchar(30)` | NO | `UNI` | Public order reference (`FS-...` UUID prefix) |
| `user_id` | `int` | NO | `MUL` (`FK -> users.user_id`) | Customer who placed order |
| `order_date` | `timestamp` | NO | `CURRENT_TIMESTAMP` | Order placement timestamp |
| `order_status` | `varchar(20)` | NO | Default `PLACED` | Lifecycle state (`PLACED`, `CONFIRMED`, `SHIPPED`, `DELIVERED`, `CANCELLED`) |
| `payment_method` | `varchar(20)` | NO | Default `COD` | Payment mode (`COD`, `UPI`, `CARD`, `NET_BANKING`) |
| `total_amount` | `decimal(12,2)` | NO | — | Server-calculated order total (`CHECK (total_amount >= 0)`) |
| `shipping_name` | `varchar(100)` | NO | — | Recipient name snapshot |
| `shipping_phone` | `varchar(20)` | NO | — | Recipient phone snapshot |
| `shipping_address_line` | `varchar(255)` | NO | — | Delivery street address snapshot |
| `shipping_city` | `varchar(100)` | NO | — | Delivery city snapshot |
| `shipping_state` | `varchar(100)` | NO | — | Delivery state snapshot |
| `shipping_pincode` | `varchar(10)` | NO | — | Delivery PIN code snapshot |

- **Constraints**:
  - `orders_chk_1`: `order_status IN ('PLACED', 'CONFIRMED', 'SHIPPED', 'DELIVERED', 'CANCELLED')`
  - `orders_chk_2`: `payment_method IN ('COD', 'UPI', 'CARD', 'NET_BANKING')`
  - `orders_chk_3`: `total_amount >= 0`
- **Associated Java Classes**: `Order` (Model), `OrderDAO` / `OrderDAOImpl`, `CheckoutServlet`, `OrderConfirmationServlet`, `MyOrdersServlet`, `OrderDetailsServlet`.

---

### 2.4.8 `order_items`
Purchased line items capturing quantity and historical unit price at checkout time.

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `order_item_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `order_id` | `int` | NO | `MUL` (`FK -> orders.order_id`) | Parent order |
| `variant_id` | `int` | NO | `MUL` (`FK -> product_variants.variant_id`) | Purchased size variant |
| `quantity` | `int` | NO | — | Purchased units (`CHECK (quantity > 0)`) |
| `unit_price` | `decimal(10,2)` | NO | — | Price snapshot at order time (`CHECK (unit_price >= 0)`) |

- **Constraints**: `order_items_chk_1`: `quantity > 0`; `order_items_chk_2`: `unit_price >= 0`.
- **Associated Java Classes**: `OrderItem` (Model), `OrderItemDAO` / `OrderItemDAOImpl`, `OrderDAOImpl`, `OrderDetailsServlet`.

---

### 2.4.9 `wishlist_items`
Stores saved products per user.

| Column | Type | Nullable | Key / Default / Extra | Purpose |
| :--- | :--- | :--- | :--- | :--- |
| `wishlist_item_id` | `int` | NO | `PRI`, `auto_increment` | Surrogate primary key |
| `user_id` | `int` | NO | `MUL` (`FK -> users.user_id ON DELETE CASCADE`) | Owning user |
| `product_id` | `int` | NO | `MUL` (`FK -> products.product_id ON DELETE CASCADE`) | Saved product (`UNIQUE (user_id, product_id)`) |
| `created_at` | `timestamp` | NO | `CURRENT_TIMESTAMP` | Saved timestamp (used to sort newest first) |

- **Associated Java Classes**: `WishlistItem` (Model), `WishlistDAO` / `WishlistDAOImpl`, `AppSecurityFilter`, `WishlistServlet`, `ToggleWishlistServlet`, `HomeServlet`, `SearchServlet`, `ProductDetailsServlet`.

---

## 2.5 How Database Tables Relate to the Java Application

```mermaid
flowchart LR
    MySQL[("MySQL Types: INT, DECIMAL, VARCHAR, TINYINT, TIMESTAMP")] -->|"ResultSet rs"| Map["DAO map*() Methods"]
    Map -->|"BigDecimal (exact money), boolean (is_active), Timestamp"| Model["Java POJOs (com.fashionstore.model)"]
    Model -->|"Request Attributes"| JSP["JSP + FormatUtil (escapeHtml, formatPrice)"]
```

### Key Java ↔ SQL Mapping & Concurrency Mechanisms

1. **Exact Money Representation (`DECIMAL` ↔ `java.math.BigDecimal`)**:
   - `products.price`, `order_items.unit_price`, and `orders.total_amount` map directly to `BigDecimal` via `rs.getBigDecimal(...)` and `ps.setBigDecimal(...)`, avoiding IEEE-754 floating-point rounding errors.
2. **Pessimistic Row Locking (`SELECT ... FOR UPDATE`)**:
   - Used in `CartItemDAOImpl` (`lockVariant`, `updateQuantity`) and `OrderDAOImpl` (`placeOrder`, `cancelOrder`, `deleteOrder`, `updateOrderStatus`) inside `con.setAutoCommit(false)` blocks so concurrent requests cannot race on inventory or order state.
3. **Atomic Idempotent Writes**:
   - `CartDAOImpl.getOrCreateCart`: `INSERT INTO carts (user_id) VALUES (?) ON DUPLICATE KEY UPDATE cart_id = cart_id`.
   - `WishlistDAOImpl.addToWishlist`: `INSERT IGNORE INTO wishlist_items (user_id, product_id) SELECT ?, p.product_id FROM products p WHERE p.product_id = ? AND p.is_active = TRUE`.
4. **Dynamic Query Parameterization (`ProductDAOImpl.FilterQuery`)**:
   - User values are bound strictly via `?` placeholders; `ORDER BY` columns and directions are mapped through Java allowlists (`getSortColumn`, `getSortDirection`).
5. **View Aggregation (`CartDisplayItem`)**:
   - Instead of a database view, `CartServlet` combines `CartItem`, `Product`, and `ProductVariant` into `CartDisplayItem` in Java, while `cartItemDAO.getCartSubtotal` computes the authoritative subtotal via `SUM(p.price * ci.quantity)` in SQL.
