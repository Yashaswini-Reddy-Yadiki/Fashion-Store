# 3. FashionStore — Controller and DAO Interaction Documentation

This document explains how `AppSecurityFilter` and all **17 Servlets** (`com.fashionstore.controller`) interact with **DAO interfaces** (`com.fashionstore.dao`), **DAO implementations** (`com.dao.impl`), **Model classes** (`com.fashionstore.model`), and **MySQL tables** (`fashion_store`).

---

## 3.1 Master Component Interaction Map

```mermaid
flowchart LR
    subgraph Controllers["Filter & Servlets"]
        ASF["AppSecurityFilter"]
        Home["HomeServlet"]
        Search["SearchServlet"]
        PD["ProductDetailsServlet"]
        Reg["RegistrationServlet"]
        Log["LoginServlet"]
        Out["LogoutServlet (No DAO)"]
        Prof["ProfileServlet"]
        AddC["AddToCartServlet"]
        ViewC["CartServlet"]
        UpdC["UpdateCartServlet"]
        RemC["RemoveCartServlet"]
        Chk["CheckoutServlet"]
        Conf["OrderConfirmationServlet"]
        MyO["MyOrdersServlet"]
        OrdD["OrderDetailsServlet"]
        Wish["WishlistServlet"]
        TWish["ToggleWishlistServlet"]
    end

    subgraph DAOs["DAO Interfaces -> Impl Classes"]
        UDAO["UserDAO / UserDAOImpl"]
        CDAO["CategoryDAO / CategoryDAOImpl"]
        PDAO["ProductDAO / ProductDAOImpl"]
        VDAO["ProductVariantDAO / ProductVariantDAOImpl"]
        CartD["CartDAO / CartDAOImpl"]
        CartID["CartItemDAO / CartItemDAOImpl"]
        ODAO["OrderDAO / OrderDAOImpl"]
        OIDAO["OrderItemDAO / OrderItemDAOImpl"]
        WDAO["WishlistDAO / WishlistDAOImpl"]
    end

    ASF --> CartD & CartID & WDAO
    Home --> PDAO & CDAO & WDAO
    Search --> PDAO & CDAO & WDAO
    PD --> PDAO & CDAO & VDAO & WDAO
    Reg --> UDAO
    Log --> UDAO
    Prof --> UDAO
    AddC --> CartD & CartID & VDAO
    ViewC --> CartD & CartID & PDAO & VDAO
    UpdC --> CartD & CartID & VDAO
    RemC --> CartD & CartID
    Chk --> UDAO & CartD & CartID & ODAO
    Conf --> ODAO
    MyO --> ODAO
    OrdD --> ODAO & OIDAO & PDAO & VDAO
    Wish --> WDAO & CDAO
    TWish --> WDAO & PDAO
```

> **Instantiation Pattern**: Every Servlet and `AppSecurityFilter` instantiates its DAO implementations directly inside `init()` using concrete `com.dao.impl.*DAOImpl` constructors stored in `com.fashionstore.dao.*DAO` interface fields (no DI container or singleton factory).

---

## 3.2 Complete Controller → DAO Method Call Matrix

| Component | Route(s) | DAO Interfaces Held | Exact DAO Methods Called | Models Used |
| :--- | :--- | :--- | :--- | :--- |
| `AppSecurityFilter` | `/*` | `CartDAO`, `CartItemDAO`, `WishlistDAO` | `getCartByUserId(userId)`, `getTotalCartQuantity(cartId)`, `getWishlistCount(userId)` | `Cart` |
| `HomeServlet` | `/home`, `/products` | `ProductDAO`, `CategoryDAO`, `WishlistDAO` | `getAllCategories()`, `getAllBrands()`, `countMatchingProducts(...)`, `findProducts(...)`, `getWishlistedProductIds(userId)` | `Category`, `Product` |
| `SearchServlet` | `/search` | `ProductDAO`, `CategoryDAO`, `WishlistDAO` | `getAllCategories()`, `countMatchingProducts(...)`, `findProducts(...)`, `getWishlistedProductIds(userId)` | `Category`, `Product` |
| `ProductDetailsServlet` | `/product` | `ProductDAO`, `CategoryDAO`, `ProductVariantDAO`, `WishlistDAO` | `getProductById(productId)`, `getCategoryById(categoryId)`, `getAvailableVariantsByProductId(productId)`, `isInWishlist(userId, productId)` | `Product`, `Category`, `ProductVariant` |
| `RegistrationServlet` | `/register` | `UserDAO` | `emailExists(email)`, `phoneExists(phone)`, `registerUser(user)` | `User` |
| `LoginServlet` | `/login` | `UserDAO` | `loginUser(email, password)` | `User` |
| `LogoutServlet` | `/logout` | *None* | *None* (`session.invalidate()`) | *None* |
| `ProfileServlet` | `/profile` | `UserDAO` | `getUserById(userId)`, `updateUser(user)` | `User` |
| `AddToCartServlet` | `/cart/add` | `CartDAO`, `CartItemDAO`, `ProductVariantDAO` | `getVariantById(variantId)`, `getOrCreateCart(userId)`, `addOrUpdateCartItem(cartItem)` | `ProductVariant`, `Cart`, `CartItem` |
| `CartServlet` | `/cart` | `CartDAO`, `CartItemDAO`, `ProductDAO`, `ProductVariantDAO` | `getOrCreateCart(userId)`, `getCartItemsByCartId(cartId)`, `getVariantById(variantId)`, `getProductById(productId)`, `getCartSubtotal(cartId)` | `Cart`, `CartItem`, `ProductVariant`, `Product`, `CartDisplayItem` |
| `UpdateCartServlet` | `/cart/update` | `CartDAO`, `CartItemDAO`, `ProductVariantDAO` | `getCartByUserId(userId)`, `getCartItemById(cartItemId)`, `getVariantById(variantId)`, `updateQuantity(cartItemId, quantity)` | `Cart`, `CartItem`, `ProductVariant` |
| `RemoveCartServlet` | `/cart/remove` | `CartDAO`, `CartItemDAO` | `getCartByUserId(userId)`, `getCartItemById(cartItemId)`, `removeCartItem(cartItemId)` | `Cart`, `CartItem` |
| `CheckoutServlet` | `/checkout` | `UserDAO`, `CartDAO`, `CartItemDAO`, `OrderDAO` | `GET`: `getUserById(userId)`, `getCartByUserId(userId)`, `getCartItemsByCartId(cartId)`, `getCartSubtotal(cartId)` — `POST`: `getCartByUserId(userId)`, `getCartItemsByCartId(cartId)`, `getCartSubtotal(cartId)`, `placeOrder(order, cartId)` | `User`, `Cart`, `CartItem`, `Order` |
| `OrderConfirmationServlet` | `/order-confirmation` | `OrderDAO` | `getOrderByOrderNumber(orderNumber)` | `Order` |
| `MyOrdersServlet` | `/my-orders` | `OrderDAO` | `getOrdersByUserId(userId)` | `Order` |
| `OrderDetailsServlet` | `/order-details` | `OrderDAO`, `OrderItemDAO`, `ProductDAO`, `ProductVariantDAO` | `getOrderByIdAndUserId(orderId, userId)`, `getOrderItemsByOrderId(orderId)`, `getVariantById(variantId)`, `getProductById(productId)` | `Order`, `OrderItem`, `ProductVariant`, `Product` |
| `WishlistServlet` | `/wishlist` | `WishlistDAO`, `CategoryDAO` | `getWishlistProductsByUserId(userId)`, `getAllCategories()` | `Product`, `Category` |
| `ToggleWishlistServlet` | `/wishlist/toggle` | `WishlistDAO`, `ProductDAO` | `getProductById(productId)`, `addToWishlist(...)` / `removeFromWishlist(...)` / `toggleWishlist(...)` | `Product` |

---

## 3.3 Detailed Interaction Flows by Domain

### 3.3.1 Storefront & Discovery (`HomeServlet`, `SearchServlet`, `ProductDetailsServlet`)

```mermaid
flowchart TD
    Req["HTTP GET (/products, /search, /product)"] --> Parse["Controller cleans & validates query params"]
    Parse --> PDAO["ProductDAOImpl: dynamic FilterQuery SQL or getProductById"]
    Parse --> CDAO["CategoryDAOImpl: getAllCategories / getCategoryById"]
    Parse --> VDAO["ProductVariantDAOImpl (ProductDetails only): getAvailableVariantsByProductId"]
    Parse --> WDAO["WishlistDAOImpl (if userId != null): getWishlistedProductIds / isInWishlist"]
    PDAO & CDAO & VDAO & WDAO --> Attr["Attach Models + Counts to request.setAttribute(...)"]
    Attr --> Fwd["RequestDispatcher.forward -> home.jsp / search-results.jsp / product-details.jsp"]
```

#### `HomeServlet` (`/home`, `/products`)
- **Inputs**: `keyword`, `categoryId`, `categoryGroup` (`"men"`/`"women"`), `brand`, `colour`, `size`, `minPrice`, `maxPrice`, `inStock`, `sortBy`, `sortDirection`, `page` (`PAGE_SIZE = 9`).
- **Validation**: Invalid price range (`< 0` or `min > max`) resets `minPrice`/`maxPrice` to `null` and sets `filterError`. `currentPage` is clamped to `[1, totalPages]`.
- **Data Flow**:
  1. `categoryDAO.getAllCategories()` → `List<Category>` → `categories` attribute.
  2. `productDAO.getAllBrands()` → `List<String>` → `brands` attribute.
  3. `productDAO.countMatchingProducts(...)` → `int` → computes `totalPages` (`totalProducts` attribute).
  4. `productDAO.findProducts(..., offset, 9)` → `List<Product>` → `products` attribute.
  5. If logged in, `wishlistDAO.getWishlistedProductIds(userId)` → `Set<Integer>` → `wishlistedProductIds`.
  6. Forwards to `/WEB-INF/views/home.jsp`.

#### `SearchServlet` (`/search`)
- **Inputs**: `keyword`, `categoryId`, `minPrice`, `maxPrice`, `sortBy`, `sortDirection`, `page` (`PAGE_SIZE = 12`).
- **Difference vs. `HomeServlet`**: Rejects invalid `categoryId` (`<= 0`) or invalid price ranges with HTTP `400 Bad Request` (`response.sendError`) instead of soft-resetting with `filterError`; does not filter by `categoryGroup`, `brand`, `colour`, `size`, or `inStock`.
- **Forwards to**: `/WEB-INF/views/search-results.jsp`.

#### `ProductDetailsServlet` (`/product?id=...`)
- **Inputs**: `id` (required integer; `400` if missing/non-numeric, `404` if `product == null`).
- **Data Flow**: Loads `Product` (`getProductById`), `Category` (`getCategoryById`), in-stock `ProductVariant` list (`getAvailableVariantsByProductId`), and `boolean inWishlist` (`isInWishlist` if logged in), then forwards to `/WEB-INF/views/product-details.jsp`.

---

### 3.3.2 Authentication & Profile (`RegistrationServlet`, `LoginServlet`, `LogoutServlet`, `ProfileServlet`)

```mermaid
flowchart LR
    Reg["RegistrationServlet (/register)"] -->|"emailExists, phoneExists, registerUser"| UDAO["UserDAOImpl"]
    Log["LoginServlet (/login)"] -->|"loginUser -> BCrypt.checkpw"| UDAO
    Prof["ProfileServlet (/profile)"] -->|"getUserById, updateUser"| UDAO
    UDAO -->|"JDBC"| Users[("users table")]
    Out["LogoutServlet (/logout)"] -->|"session.invalidate()"| LoginPage["302 -> /login?logout=success"]
```

- **`RegistrationServlet` (`/register`)**:
  - `GET`: If `success=1`, sets `successMessage` and forwards to `register.jsp`.
  - `POST`: Validates required fields (`addressLine` is optional), `password.length() >= 8`, `password.equals(confirmPassword)`, `userDAO.emailExists(email)`, and `userDAO.phoneExists(phone)`. Hashes password with `BCrypt.hashpw(password, BCrypt.gensalt(12))`, calls `userDAO.registerUser(user)`, and redirects to `/register?success=1`.
- **`LoginServlet` (`/login`)**:
  - `GET`: Redirects to `/products` if already logged in; otherwise forwards to `login.jsp`.
  - `POST`: Normalizes `email`, calls `userDAO.loginUser(email, password)` (which runs `BCrypt.checkpw`). On success, creates/gets session, calls `request.changeSessionId()`, populates `loggedInUser`, `userId`, `userName`, `userEmail`, and redirects to `/products`.
- **`ProfileServlet` (`/profile`)**:
  - `GET`: Fetches `userDAO.getUserById(userId)`, sets `user` attribute (and `successMessage` if `updated=1`), forwards to `profile.jsp`.
  - `POST`: Validates lengths (`fullName <= 100`, `phone <= 20`, `city <= 100`, `state <= 100`, `pincode <= 10`, `addressLine <= 255`) and 6-digit PIN (`[0-9]{6}`), loads existing `User` (preserving `email` and `passwordHash`), updates editable fields via `userDAO.updateUser(user)`, updates session `userName`, and redirects to `/profile?updated=1`.

---

### 3.3.3 Shopping Cart (`AddToCartServlet`, `CartServlet`, `UpdateCartServlet`, `RemoveCartServlet`)

```mermaid
flowchart TD
    Add["AddToCartServlet (POST /cart/add)"] -->|"1. getVariantById"| VDAO["ProductVariantDAOImpl"]
    Add -->|"2. getOrCreateCart"| CDAO["CartDAOImpl"]
    Add -->|"3. addOrUpdateCartItem (FOR UPDATE)"| CIDAO["CartItemDAOImpl"]

    View["CartServlet (GET /cart)"] -->|"1. getOrCreateCart"| CDAO
    View -->|"2. getCartItemsByCartId & getCartSubtotal"| CIDAO
    View -->|"3. Loop: getVariantById + getProductById -> CartDisplayItem"| PDAO["ProductDAOImpl & ProductVariantDAOImpl"]

    Upd["UpdateCartServlet (POST /cart/update)"] -->|"1. Verify cart & item ownership"| CIDAO
    Upd -->|"2. Check stock & updateQuantity (FOR UPDATE)"| CIDAO

    Rem["RemoveCartServlet (POST /cart/remove)"] -->|"1. Verify cart & item ownership -> removeCartItem"| CIDAO
```

- **Ownership Verification Pattern**: Both `UpdateCartServlet` and `RemoveCartServlet` fetch the user's `Cart` (`cartDAO.getCartByUserId(userId)`) and the target `CartItem` (`cartItemDAO.getCartItemById(cartItemId)`), rejecting with `404` if `cartItem.getCartId() != cart.getCartId()` so one customer cannot modify another customer's cart.
- **Data Aggregation in `CartServlet`**: Loops over `List<CartItem>` and calls `variantDAO.getVariantById` + `productDAO.getProductById` per row to build `List<CartDisplayItem>`, alongside `cartItemDAO.getCartSubtotal(cartId)`.

---

### 3.3.4 Checkout & Orders (`CheckoutServlet`, `OrderConfirmationServlet`, `MyOrdersServlet`, `OrderDetailsServlet`)

```mermaid
flowchart LR
    Chk["CheckoutServlet (/checkout)"] -->|"GET: user, cart, items, subtotal"| UDAO["UserDAOImpl"]
    Chk -->|"POST: placeOrder(order, cartId)"| ODAO["OrderDAOImpl (Single JDBC Transaction)"]
    ODAO -->|"Reads & deletes"| CartDB[("carts + cart_items")]
    ODAO -->|"Locks & decrements"| StockDB[("product_variants")]
    ODAO -->|"Inserts"| OrderDB[("orders + order_items")]

    Conf["OrderConfirmationServlet (/order-confirmation)"] -->|"getOrderByOrderNumber + userId check"| ODAO
    MyO["MyOrdersServlet (/my-orders)"] -->|"getOrdersByUserId"| ODAO
    OrdD["OrderDetailsServlet (/order-details)"] -->|"getOrderByIdAndUserId"| ODAO
    OrdD -->|"getOrderItemsByOrderId"| OIDAO["OrderItemDAOImpl"]
    OrdD -->|"Resolve item details"| ProdDB["ProductVariantDAOImpl + ProductDAOImpl"]
```

- **`CheckoutServlet` (`GET` & `POST /checkout`)**:
  - `GET`: Loads `User`, `Cart`, `cartItems` (redirects to `/cart` if empty), and `subtotal`, forwarding to `checkout.jsp`.
  - `POST`: Validates all shipping fields, 6-digit PIN (`[0-9]{6}`), and `paymentMethod` in `{COD, UPI, CARD, NET_BANKING}`; generates `FS-<20-char-UUID>` `orderNumber`; builds `Order` model; delegates to `orderDAO.placeOrder(order, cartId)`.
  - Inside `OrderDAOImpl.placeOrder`: locks `carts` + `cart_items` + `product_variants` (`FOR UPDATE`), verifies `is_active` & `stock_quantity >= quantity`, computes `totalAmount` on the server, inserts into `orders` and `order_items`, decrements `product_variants.stock_quantity`, clears `cart_items`, and commits atomically.
  - On success, redirects to `/order-confirmation?orderNumber=...`.
- **`OrderConfirmationServlet` (`/order-confirmation`)**:
  - Looks up `orderDAO.getOrderByOrderNumber(orderNumber)` and enforces `order.getUserId() == userId` (`404` otherwise), forwarding to `order-confirmation.jsp`.
- **`MyOrdersServlet` (`/my-orders`) & `OrderDetailsServlet` (`/order-details?id=...`)**:
  - `MyOrdersServlet` retrieves `orderDAO.getOrdersByUserId(userId)` → `my-orders.jsp`.
  - `OrderDetailsServlet` enforces IDOR safety via `orderDAO.getOrderByIdAndUserId(orderId, userId)`, loads `List<OrderItem>` via `orderItemDAO.getOrderItemsByOrderId(orderId)`, resolves `Map<Integer, ProductVariant>` and `Map<Integer, Product>` keyed by `variantId`, and forwards to `order-details.jsp`.

---

### 3.3.5 Wishlist (`WishlistServlet`, `ToggleWishlistServlet`)

```mermaid
flowchart LR
    TW["ToggleWishlistServlet (POST /wishlist/toggle)"] -->|"getProductById (verify active)"| PDAO["ProductDAOImpl"]
    TW -->|"addToWishlist / removeFromWishlist / toggleWishlist"| WDAO["WishlistDAOImpl"]
    TW -->|"sanitizeRedirect (local path only)"| Redir["302 Redirect"]
    WS["WishlistServlet (GET /wishlist)"] -->|"getWishlistProductsByUserId"| WDAO
    WS -->|"getAllCategories"| CDAO["CategoryDAOImpl"]
    WS -->|"forward"| JSP["wishlist.jsp"]
```

---

## 3.4 Audit of Implemented DAO Methods Not Called by Any Controller

These methods exist in `com.dao.impl.*` (some tested by `DAOTestRunner`), but currently have **no Servlet or JSP caller**:

| DAO Implementation | Uncalled Methods | Intended Future Use |
| :--- | :--- | :--- |
| `UserDAOImpl` | `getUserByEmail`, `getUserByPhone`, `updatePassword`, `getAllUsers` | Password change flow, admin user listing |
| `CategoryDAOImpl` | `addCategory`, `updateCategory`, `deleteCategory`, `getCategoryByName` | Admin category management |
| `ProductDAOImpl` | `addProduct`, `updateProduct`, `deleteProduct`, `updateProductStatus`, `getAllProducts`, `getAllActiveProducts`, `searchProducts`, `getNewArrivals` | Admin catalog CRUD (`/admin/products`) |
| `ProductVariantDAOImpl` | `addVariant`, `updateVariant`, `deleteVariant`, `getVariantsByProductId`, `getVariantByProductIdAndSize`, `getAvailableSizesByProductId`, `getStockQuantity`, `isAvailable`, `updateStockQuantity`, `decreaseStock`, `increaseStock` | Admin variant/inventory management |
| `CartDAOImpl` | `createCart`, `getCartById`, `getAllCarts`, `cartExistsByUserId`, `deleteCart` | Cart admin/cleanup utilities |
| `CartItemDAOImpl` | `addCartItem`, `updateCartItem`, `getCartItemByCartAndVariant`, `cartItemExists`, `getCartItemCount`, `clearCart` | Alternative cart operations (`getCartItemCount` replaced in header by `getTotalCartQuantity`) |
| `OrderDAOImpl` | `updateOrder`, `deleteOrder`, `getOrderById`, `getOrdersByUserId(userId, offset, limit)`, `getAllOrders`, `updateOrderStatus`, `cancelOrder`, `countOrdersByUserId` | Customer order cancellation/editing; admin order management & pagination |
| `OrderItemDAOImpl` | `addOrderItem`, `addOrderItems`, `updateOrderItem`, `updateQuantity`, `deleteOrderItem`, `deleteOrderItemsByOrderId`, `getOrderItemById`, `getOrderItemsByVariantId`, `getOrderItemByOrderAndVariant`, `orderItemExists`, `getOrderItemCount` | Standalone order-item management (`OrderDAOImpl.placeOrder` inserts `order_items` directly in batch) |
