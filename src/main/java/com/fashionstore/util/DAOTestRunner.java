package com.fashionstore.util;

import java.math.BigDecimal;
import java.util.List;

import com.dao.impl.CartDAOImpl;
import com.dao.impl.CartItemDAOImpl;
import com.dao.impl.CategoryDAOImpl;
import com.dao.impl.OrderDAOImpl;
import com.dao.impl.OrderItemDAOImpl;
import com.dao.impl.ProductDAOImpl;
import com.dao.impl.ProductVariantDAOImpl;
import com.dao.impl.UserDAOImpl;
import com.fashionstore.dao.*;
import com.fashionstore.model.*;

public class DAOTestRunner {

    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) {

        UserDAO userDAO = new UserDAOImpl();
        CategoryDAO categoryDAO = new CategoryDAOImpl();
        ProductDAO productDAO = new ProductDAOImpl();
        ProductVariantDAO variantDAO = new ProductVariantDAOImpl();
        CartDAO cartDAO = new CartDAOImpl();
        CartItemDAO cartItemDAO = new CartItemDAOImpl();
        OrderDAO orderDAO = new OrderDAOImpl();
        OrderItemDAO orderItemDAO = new OrderItemDAOImpl();


        System.out.println("====================================");
        System.out.println("       FASHION STORE DAO TESTS");
        System.out.println("====================================");


        // ==================================
        // 1. USER DAO TESTS
        // ==================================

        System.out.println("\n--- USER DAO TESTS ---");

        runTest("Get User By ID", () -> {
            User user = userDAO.getUserById(1);
            check(user != null, "User not found");
            System.out.println("User Name: " + user.getFullName());
        });

        runTest("Get User By Email", () -> {
            User user = userDAO.getUserByEmail(
                    "aarav.demo@example.com");

            check(user != null, "User not found");
            System.out.println("Email: " + user.getEmail());
        });

        runTest("Get User By Phone", () -> {
            User user = userDAO.getUserByPhone("9876543210");
            check(user != null, "User not found");
        });

        runTest("Check Email Exists", () -> {
            check(userDAO.emailExists(
                    "aarav.demo@example.com"),
                    "Email should exist");
        });

        runTest("Check Phone Exists", () -> {
            check(userDAO.phoneExists("9876543210"),
                    "Phone should exist");
        });

        runTest("Get All Users", () -> {
            List<User> users = userDAO.getAllUsers();
            check(users.size() >= 3, "Expected sample users");
            System.out.println("Total Users: " + users.size());
        });


        // ==================================
        // 2. CATEGORY DAO TESTS
        // ==================================

        System.out.println("\n--- CATEGORY DAO TESTS ---");

        runTest("Get Category By ID", () -> {
            Category category = categoryDAO.getCategoryById(1);
            check(category != null, "Category not found");
            System.out.println(category.getCategoryName());
        });

        runTest("Get Category By Name", () -> {
            Category category = categoryDAO.getCategoryByName(
                    "Men - T-Shirts");

            check(category != null, "Category not found");
        });

        runTest("Get All Categories", () -> {
            List<Category> categories =
                    categoryDAO.getAllCategories();

            check(categories.size() >= 10,
                    "Expected sample categories");

            System.out.println("Total Categories: "
                    + categories.size());
        });


        // ==================================
        // 3. PRODUCT DAO TESTS
        // ==================================

        System.out.println("\n--- PRODUCT DAO TESTS ---");

        runTest("Get Product By ID", () -> {
            Product product = productDAO.getProductById(101);
            check(product != null, "Product not found");
            System.out.println(product.getProductName());
        });

        runTest("Get All Products", () -> {
            List<Product> products = productDAO.getAllProducts();
            check(!products.isEmpty(), "No products found");
            System.out.println("Total Products: " + products.size());
        });

        runTest("Get All Active Products", () -> {
            List<Product> products =
                    productDAO.getAllActiveProducts();

            check(!products.isEmpty(), "No active products found");
        });

        runTest("Search Products", () -> {
            List<Product> products =
                    productDAO.searchProducts("T-Shirt", 0, 10);

            check(!products.isEmpty(), "No matching products found");
            System.out.println("Search Results: " + products.size());
        });

        runTest("Filter Products", () -> {
            List<Product> products = productDAO.findProducts(
                    null,
                    1,
                    "Black",
                    "M",
                    new BigDecimal("500"),
                    new BigDecimal("1500"),
                    true,
                    "price",
                    "ASC",
                    0,
                    10
            );

            check(!products.isEmpty(), "No matching products found");

            System.out.println("Filtered Products: "
                    + products.size());
        });

        runTest("Count Matching Products", () -> {
            int count = productDAO.countMatchingProducts(
                    null,
                    1,
                    "Black",
                    "M",
                    new BigDecimal("500"),
                    new BigDecimal("1500"),
                    true
            );

            check(count > 0, "Expected matching products");
            System.out.println("Matching Count: " + count);
        });

        runTest("Get New Arrivals", () -> {
            List<Product> products = productDAO.getNewArrivals(5);
            check(!products.isEmpty(), "No new arrivals found");
        });


        // ==================================
        // 4. PRODUCT VARIANT DAO TESTS
        // ==================================

        System.out.println("\n--- PRODUCT VARIANT DAO TESTS ---");

        runTest("Get Variant By ID", () -> {
            ProductVariant variant = variantDAO.getVariantById(1002);
            check(variant != null, "Variant not found");
            System.out.println("Size: " + variant.getSize());
        });

        runTest("Get Variants By Product ID", () -> {
            List<ProductVariant> variants =
                    variantDAO.getVariantsByProductId(101);

            check(!variants.isEmpty(), "No variants found");
            System.out.println("Available Variants: " + variants.size());
        });

        runTest("Get Available Variants", () -> {
            List<ProductVariant> variants =
                    variantDAO.getAvailableVariantsByProductId(101);

            check(!variants.isEmpty(), "No available variants");
        });

        runTest("Get Variant By Product ID And Size", () -> {
            ProductVariant variant =
                    variantDAO.getVariantByProductIdAndSize(101, "M");

            check(variant != null, "Variant not found");
        });

        runTest("Get Available Sizes", () -> {
            List<String> sizes =
                    variantDAO.getAvailableSizesByProductId(101);

            check(!sizes.isEmpty(), "No sizes found");
            System.out.println("Sizes: " + sizes);
        });

        runTest("Get Stock Quantity", () -> {
            int stock = variantDAO.getStockQuantity(1002);

            check(stock == 25, "Unexpected stock quantity");
            System.out.println("Stock: " + stock);
        });

        runTest("Check Stock Availability", () -> {
            check(variantDAO.isAvailable(1002, 2),
                    "Expected stock to be available");
        });


        // ==================================
        // 5. CART DAO TESTS
        // ==================================

        System.out.println("\n--- CART DAO TESTS ---");

        runTest("Get Cart By ID", () -> {
            Cart cart = cartDAO.getCartById(1);
            check(cart != null, "Cart not found");
        });

        runTest("Get Cart By User ID", () -> {
            Cart cart = cartDAO.getCartByUserId(1);
            check(cart != null, "Customer cart not found");
        });

        runTest("Get All Carts", () -> {
            List<Cart> carts = cartDAO.getAllCarts();

            check(!carts.isEmpty(), "No carts found");
            System.out.println("Total Carts: " + carts.size());
        });

        runTest("Check Cart Exists", () -> {
            check(cartDAO.cartExistsByUserId(1),
                    "Expected cart to exist");
        });

        runTest("Get Or Create Cart", () -> {
            Cart cart = cartDAO.getOrCreateCart(1);
            check(cart != null, "Unable to retrieve or create cart");
        });


        // ==================================
        // 6. CART ITEM DAO TESTS
        // ==================================

        System.out.println("\n--- CART ITEM DAO TESTS ---");

        runTest("Get Cart Item By ID", () -> {
            CartItem item = cartItemDAO.getCartItemById(1);
            check(item != null, "Cart item not found");
        });

        runTest("Get Cart Items By Cart ID", () -> {
            List<CartItem> items =
                    cartItemDAO.getCartItemsByCartId(1);

            check(!items.isEmpty(), "No cart items found");
            System.out.println("Cart Items: " + items.size());
        });

        runTest("Get Cart Item By Cart And Variant", () -> {
            CartItem item =
                    cartItemDAO.getCartItemByCartAndVariant(1, 1002);

            check(item != null, "Cart item not found");
        });

        runTest("Check Cart Item Exists", () -> {
            check(cartItemDAO.cartItemExists(1, 1002),
                    "Expected cart item to exist");
        });

        runTest("Get Cart Item Count", () -> {
            int count = cartItemDAO.getCartItemCount(1);

            check(count == 2, "Unexpected cart item count");
            System.out.println("Cart Item Count: " + count);
        });

        runTest("Calculate Cart Subtotal", () -> {
            BigDecimal subtotal =
                    cartItemDAO.getCartSubtotal(1);

            System.out.println("Cart Subtotal: " + subtotal);

            check(subtotal.compareTo(
                    new BigDecimal("2897.00")) == 0,
                    "Unexpected cart subtotal");
        });


        // ==================================
        // 7. ORDER DAO TESTS
        // ==================================

        System.out.println("\n--- ORDER DAO TESTS ---");

        runTest("Get Order By ID", () -> {
            Order order = orderDAO.getOrderById(1);
            check(order != null, "Order not found");
        });

        runTest("Get Order By Order Number", () -> {
            Order order = orderDAO.getOrderByOrderNumber(
                    "FS-DEMO-0001");

            check(order != null, "Order not found");
        });

        runTest("Get Order By ID And User ID", () -> {
            Order order = orderDAO.getOrderByIdAndUserId(1, 1);
            check(order != null, "Customer order not found");
        });

        runTest("Get Orders By User ID", () -> {
            List<Order> orders = orderDAO.getOrdersByUserId(1);

            check(!orders.isEmpty(), "No customer orders found");
        });

        runTest("Get Orders With Pagination", () -> {
            List<Order> orders =
                    orderDAO.getOrdersByUserId(1, 0, 10);

            check(!orders.isEmpty(), "No paginated orders found");
        });

        runTest("Get All Orders", () -> {
            List<Order> orders = orderDAO.getAllOrders();

            check(orders.size() >= 3, "Expected sample orders");
            System.out.println("Total Orders: " + orders.size());
        });

        runTest("Count Customer Orders", () -> {
            int count = orderDAO.countOrdersByUserId(1);

            check(count == 1, "Unexpected order count");
        });


        // ==================================
        // 8. ORDER ITEM DAO TESTS
        // ==================================

        System.out.println("\n--- ORDER ITEM DAO TESTS ---");

        runTest("Get Order Item By ID", () -> {
            OrderItem item = orderItemDAO.getOrderItemById(1);
            check(item != null, "Order item not found");
        });

        runTest("Get Order Items By Order ID", () -> {
            List<OrderItem> items =
                    orderItemDAO.getOrderItemsByOrderId(1);

            check(items.size() == 2, "Unexpected order item count");
            System.out.println("Order Items: " + items.size());
        });

        runTest("Get Order Items By Variant ID", () -> {
            List<OrderItem> items =
                    orderItemDAO.getOrderItemsByVariantId(1001);

            check(!items.isEmpty(), "No matching order items");
        });

        runTest("Get Order Item By Order And Variant", () -> {
            OrderItem item =
                    orderItemDAO.getOrderItemByOrderAndVariant(1, 1001);

            check(item != null, "Order item not found");
        });

        runTest("Check Order Item Exists", () -> {
            check(orderItemDAO.orderItemExists(1, 1001),
                    "Expected order item to exist");
        });

        runTest("Get Order Item Count", () -> {
            int count = orderItemDAO.getOrderItemCount(1);

            check(count == 2, "Unexpected order item count");
        });


        // ==================================
        // FINAL TEST SUMMARY
        // ==================================

        System.out.println("\n====================================");
        System.out.println("          TEST SUMMARY");
        System.out.println("====================================");

        System.out.println("Passed Tests : " + passed);
        System.out.println("Failed Tests : " + failed);

        System.out.println("====================================");
    }


    // Helper method to execute individual tests
    private static void runTest(String testName, TestAction action) {

        try {

            action.execute();

            passed++;

            System.out.println("[PASS] " + testName);

        } catch (Exception e) {

            failed++;

            System.out.println("[FAIL] " + testName);
            System.out.println("Reason: " + e.getMessage());

            e.printStackTrace();
        }
    }


    // Helper method to validate test conditions
    private static void check(boolean condition, String message) {

        if (!condition) {
            throw new AssertionError(message);
        }
    }


    // Functional interface for individual test operations
    @FunctionalInterface
    private interface TestAction {

        void execute() throws Exception;
    }
}