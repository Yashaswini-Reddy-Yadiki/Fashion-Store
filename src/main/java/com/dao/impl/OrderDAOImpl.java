package com.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.fashionstore.dao.OrderDAO;
import com.fashionstore.model.Order;
import com.fashionstore.util.DBConnection;

public class OrderDAOImpl implements OrderDAO {

    // Internal class to hold cart information during checkout
    private static class CheckoutItem {

        int variantId;
        int quantity;
        int availableStock;
        BigDecimal price;
        boolean active;
    }


    // 1. Place a complete order
    @Override
    public boolean placeOrder(Order order, int cartId)
            throws SQLException {

        if (order == null
                || order.getUserId() <= 0
                || cartId <= 0
                || !hasValidShippingDetails(order)) {

            return false;
        }

        String paymentMethod = order.getPaymentMethod();
        if (paymentMethod == null || paymentMethod.trim().isEmpty()) {
            paymentMethod = "COD";
        } else {
            paymentMethod = paymentMethod.trim().toUpperCase();
        }

        if (!isValidPaymentMethod(paymentMethod)) {
            return false;
        }

        String orderNumber = order.getOrderNumber();

if (orderNumber == null || orderNumber.trim().isEmpty()) {
    return false;
}

orderNumber = orderNumber.trim();

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Step 1: Verify that the cart belongs to the customer

                String cartSql =
                        "SELECT cart_id FROM carts "
                      + "WHERE cart_id = ? AND user_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                        con.prepareStatement(cartSql)) {

                    ps.setInt(1, cartId);
                    ps.setInt(2, order.getUserId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }


                // Step 2: Retrieve cart items and lock their variants

                String cartItemsSql =
                        "SELECT ci.variant_id, ci.quantity, "
                      + "pv.stock_quantity, p.price, p.is_active "
                      + "FROM cart_items ci "
                      + "JOIN product_variants pv "
                      + "ON ci.variant_id = pv.variant_id "
                      + "JOIN products p "
                      + "ON pv.product_id = p.product_id "
                      + "WHERE ci.cart_id = ? FOR UPDATE";

                List<CheckoutItem> items = new ArrayList<>();

                BigDecimal totalAmount = BigDecimal.ZERO;

                try (PreparedStatement ps =
                        con.prepareStatement(cartItemsSql)) {

                    ps.setInt(1, cartId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            CheckoutItem item = new CheckoutItem();

                            item.variantId = rs.getInt("variant_id");
                            item.quantity = rs.getInt("quantity");

                            item.availableStock =
                                    rs.getInt("stock_quantity");

                            item.price = rs.getBigDecimal("price");

                            item.active = rs.getBoolean("is_active");


                            // Check product availability
                            if (!item.active
                                    || item.quantity <= 0
                                    || item.quantity > item.availableStock) {

                                con.rollback();
                                return false;
                            }

                            BigDecimal itemTotal =
                                    item.price.multiply(
                                            BigDecimal.valueOf(item.quantity));

                            totalAmount = totalAmount.add(itemTotal);

                            items.add(item);
                        }
                    }
                }


                // Do not place an empty order
                if (items.isEmpty()) {
                    con.rollback();
                    return false;
                }


                // Step 3: Insert order into orders table

                String orderSql =
                        "INSERT INTO orders "
                      + "(order_number, user_id, order_status, "
                      + "payment_method, total_amount, "
                      + "shipping_name, shipping_phone, "
                      + "shipping_address_line, shipping_city, "
                      + "shipping_state, shipping_pincode) "
                      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

                int orderId;

                try (PreparedStatement ps = con.prepareStatement(
                        orderSql, PreparedStatement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, orderNumber);
                    ps.setInt(2, order.getUserId());
                    ps.setString(3, "PLACED");
                    ps.setString(4, paymentMethod);
                    ps.setBigDecimal(5, totalAmount);
                    ps.setString(6, order.getShippingName());
                    ps.setString(7, order.getShippingPhone());
                    ps.setString(8, order.getShippingAddressLine());
                    ps.setString(9, order.getShippingCity());
                    ps.setString(10, order.getShippingState());
                    ps.setString(11, order.getShippingPincode());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Unable to generate order ID.");
                        }

                        orderId = rs.getInt(1);
                    }
                }


                // Step 4: Insert order items

                String orderItemSql =
                        "INSERT INTO order_items "
                      + "(order_id, variant_id, quantity, unit_price) "
                      + "VALUES (?, ?, ?, ?)";

                try (PreparedStatement ps =
                        con.prepareStatement(orderItemSql)) {

                    for (CheckoutItem item : items) {

                        ps.setInt(1, orderId);
                        ps.setInt(2, item.variantId);
                        ps.setInt(3, item.quantity);
                        ps.setBigDecimal(4, item.price);

                        ps.addBatch();
                    }

                    int[] results = ps.executeBatch();

                    for (int result : results) {

                        if (result == PreparedStatement.EXECUTE_FAILED) {
                            throw new SQLException(
                                    "Failed to insert order items.");
                        }
                    }
                }


                // Step 5: Reduce product stock

                String stockSql =
                        "UPDATE product_variants "
                      + "SET stock_quantity = stock_quantity - ? "
                      + "WHERE variant_id = ? "
                      + "AND stock_quantity >= ?";

                try (PreparedStatement ps =
                        con.prepareStatement(stockSql)) {

                    for (CheckoutItem item : items) {

                        ps.setInt(1, item.quantity);
                        ps.setInt(2, item.variantId);
                        ps.setInt(3, item.quantity);

                        if (ps.executeUpdate() != 1) {

                            throw new SQLException(
                                    "Insufficient stock for variant: "
                                    + item.variantId);
                        }
                    }
                }


                // Step 6: Clear the customer's cart

                String clearCartSql =
                        "DELETE FROM cart_items WHERE cart_id = ?";

                try (PreparedStatement ps =
                        con.prepareStatement(clearCartSql)) {

                    ps.setInt(1, cartId);
                    ps.executeUpdate();
                }


                // Step 7: Commit the complete order

                con.commit();

                order.setOrderId(orderId);
                order.setOrderNumber(orderNumber);
                order.setOrderStatus("PLACED");
                order.setPaymentMethod(paymentMethod);
                order.setTotalAmount(totalAmount);

                return true;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }


    // 2. Update shipping information of an order
    @Override
    public boolean updateOrder(Order order) throws SQLException {

        if (order == null || !hasValidShippingDetails(order)) {
            return false;
        }

        String sql =
                "UPDATE orders SET "
              + "shipping_name = ?, "
              + "shipping_phone = ?, "
              + "shipping_address_line = ?, "
              + "shipping_city = ?, "
              + "shipping_state = ?, "
              + "shipping_pincode = ? "
              + "WHERE order_id = ? "
              + "AND user_id = ? "
              + "AND order_status = 'PLACED'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, order.getShippingName());
            ps.setString(2, order.getShippingPhone());
            ps.setString(3, order.getShippingAddressLine());
            ps.setString(4, order.getShippingCity());
            ps.setString(5, order.getShippingState());
            ps.setString(6, order.getShippingPincode());
            ps.setInt(7, order.getOrderId());
            ps.setInt(8, order.getUserId());

            return ps.executeUpdate() > 0;
        }
    }


    // 3. Delete a cancelled order
    @Override
    public boolean deleteOrder(int orderId) throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                String checkSql =
                        "SELECT order_status FROM orders "
                      + "WHERE order_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                        con.prepareStatement(checkSql)) {

                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()
                                || !"CANCELLED".equals(
                                        rs.getString("order_status"))) {

                            con.rollback();
                            return false;
                        }
                    }
                }


                // Delete order items first

                String deleteItemsSql =
                        "DELETE FROM order_items WHERE order_id = ?";

                try (PreparedStatement ps =
                        con.prepareStatement(deleteItemsSql)) {

                    ps.setInt(1, orderId);
                    ps.executeUpdate();
                }


                // Delete the cancelled order

                String deleteOrderSql =
                        "DELETE FROM orders WHERE order_id = ?";

                int rowsAffected;

                try (PreparedStatement ps =
                        con.prepareStatement(deleteOrderSql)) {

                    ps.setInt(1, orderId);
                    rowsAffected = ps.executeUpdate();
                }

                con.commit();

                return rowsAffected > 0;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }


    // 4. Retrieve an order using order ID
    @Override
    public Order getOrderById(int orderId) throws SQLException {

        String sql = "SELECT * FROM orders WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        }

        return null;
    }


    // 5. Retrieve an order using order number
    @Override
    public Order getOrderByOrderNumber(String orderNumber)
            throws SQLException {

        String sql = "SELECT * FROM orders WHERE order_number = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, orderNumber);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        }

        return null;
    }


    // 6. Retrieve an order belonging to a particular customer
    @Override
    public Order getOrderByIdAndUserId(int orderId, int userId)
            throws SQLException {

        String sql =
                "SELECT * FROM orders "
              + "WHERE order_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapOrder(rs);
                }
            }
        }

        return null;
    }


    // 7. Retrieve all orders belonging to a customer
    @Override
    public List<Order> getOrdersByUserId(int userId)
            throws SQLException {

        List<Order> orders = new ArrayList<>();

        String sql =
                "SELECT * FROM orders "
              + "WHERE user_id = ? "
              + "ORDER BY order_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        }

        return orders;
    }


    // 8. Retrieve customer orders with pagination
    @Override
    public List<Order> getOrdersByUserId(
            int userId, int offset, int limit) throws SQLException {

        if (offset < 0 || limit <= 0) {
            throw new IllegalArgumentException(
                    "Invalid pagination values.");
        }

        List<Order> orders = new ArrayList<>();

        String sql =
                "SELECT * FROM orders "
              + "WHERE user_id = ? "
              + "ORDER BY order_date DESC "
              + "LIMIT ? OFFSET ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, limit);
            ps.setInt(3, offset);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    orders.add(mapOrder(rs));
                }
            }
        }

        return orders;
    }


    // 9. Retrieve all orders
    @Override
    public List<Order> getAllOrders() throws SQLException {

        List<Order> orders = new ArrayList<>();

        String sql = "SELECT * FROM orders ORDER BY order_date DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                orders.add(mapOrder(rs));
            }
        }

        return orders;
    }


    // 10. Update order status
    @Override
    public boolean updateOrderStatus(int orderId, String orderStatus)
            throws SQLException {

        if (!isValidStatus(orderStatus)) {
            return false;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                String selectSql =
                        "SELECT order_status FROM orders "
                      + "WHERE order_id = ? FOR UPDATE";

                String currentStatus;

                try (PreparedStatement ps =
                        con.prepareStatement(selectSql)) {

                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        currentStatus = rs.getString("order_status");
                    }
                }

                if (!isValidTransition(currentStatus, orderStatus)) {
                    con.rollback();
                    return false;
                }

                String updateSql =
                        "UPDATE orders SET order_status = ? "
                      + "WHERE order_id = ?";

                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {

                    ps.setString(1, orderStatus.toUpperCase());
                    ps.setInt(2, orderId);

                    boolean updated = ps.executeUpdate() > 0;

                    con.commit();

                    return updated;
                }

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }


    // 11. Cancel an eligible customer order
    @Override
    public boolean cancelOrder(int orderId, int userId)
            throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Step 1: Lock and verify the customer's order

                String orderSql =
                        "SELECT order_status FROM orders "
                      + "WHERE order_id = ? "
                      + "AND user_id = ? FOR UPDATE";

                try (PreparedStatement ps =
                        con.prepareStatement(orderSql)) {

                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        String status = rs.getString("order_status");

                        if (!"PLACED".equals(status)
                                && !"CONFIRMED".equals(status)) {

                            con.rollback();
                            return false;
                        }
                    }
                }


                // Step 2: Retrieve the products and quantities

                String itemsSql =
                        "SELECT variant_id, quantity "
                      + "FROM order_items "
                      + "WHERE order_id = ? FOR UPDATE";

                List<int[]> items = new ArrayList<>();

                try (PreparedStatement ps =
                        con.prepareStatement(itemsSql)) {

                    ps.setInt(1, orderId);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {

                            items.add(new int[] {
                                    rs.getInt("variant_id"),
                                    rs.getInt("quantity")
                            });
                        }
                    }
                }


                if (items.isEmpty()) {
                    con.rollback();
                    return false;
                }


                // Step 3: Restore the product stock

                String stockSql =
                        "UPDATE product_variants "
                      + "SET stock_quantity = stock_quantity + ? "
                      + "WHERE variant_id = ?";

                try (PreparedStatement ps =
                        con.prepareStatement(stockSql)) {

                    for (int[] item : items) {

                        ps.setInt(1, item[1]);
                        ps.setInt(2, item[0]);

                        if (ps.executeUpdate() != 1) {
                            throw new SQLException(
                                    "Unable to restore product stock.");
                        }
                    }
                }


                // Step 4: Update order status

                String updateSql =
                        "UPDATE orders SET order_status = 'CANCELLED' "
                      + "WHERE order_id = ? AND user_id = ?";

                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {

                    ps.setInt(1, orderId);
                    ps.setInt(2, userId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Unable to cancel the order.");
                    }
                }

                con.commit();

                return true;

            } catch (SQLException | RuntimeException e) {

                con.rollback();
                throw e;
            }
        }
    }


    // 12. Count customer orders
    @Override
    public int countOrdersByUserId(int userId) throws SQLException {

        String sql =
                "SELECT COUNT(*) FROM orders WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    // Helper method to map ResultSet into Order object
    private Order mapOrder(ResultSet rs) throws SQLException {

        Order order = new Order();

        order.setOrderId(rs.getInt("order_id"));
        order.setOrderNumber(rs.getString("order_number"));
        order.setUserId(rs.getInt("user_id"));
        order.setOrderDate(rs.getTimestamp("order_date"));
        order.setOrderStatus(rs.getString("order_status"));
        order.setPaymentMethod(rs.getString("payment_method"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setShippingName(rs.getString("shipping_name"));
        order.setShippingPhone(rs.getString("shipping_phone"));
        order.setShippingAddressLine(
                rs.getString("shipping_address_line"));
        order.setShippingCity(rs.getString("shipping_city"));
        order.setShippingState(rs.getString("shipping_state"));
        order.setShippingPincode(rs.getString("shipping_pincode"));

        return order;
    }


    // Helper method to generate a unique order number
    private String generateOrderNumber() {

        return "FS" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 20)
                .toUpperCase();
    }


    // Helper method to validate order shipping details
    private boolean hasValidShippingDetails(Order order) {

        return order.getShippingName() != null
                && !order.getShippingName().trim().isEmpty()
                && order.getShippingPhone() != null
                && !order.getShippingPhone().trim().isEmpty()
                && order.getShippingAddressLine() != null
                && !order.getShippingAddressLine().trim().isEmpty()
                && order.getShippingCity() != null
                && !order.getShippingCity().trim().isEmpty()
                && order.getShippingState() != null
                && !order.getShippingState().trim().isEmpty()
                && order.getShippingPincode() != null
                && !order.getShippingPincode().trim().isEmpty();
    }


    // Helper method to validate payment method
    private boolean isValidPaymentMethod(String paymentMethod) {

        if (paymentMethod == null) {
            return false;
        }

        switch (paymentMethod.toUpperCase()) {
            case "COD":
            case "UPI":
            case "CARD":
            case "NET_BANKING":
                return true;
            default:
                return false;
        }
    }


    // Helper method to validate order status
    private boolean isValidStatus(String status) {

        if (status == null) {
            return false;
        }

        return status.equalsIgnoreCase("PLACED")
                || status.equalsIgnoreCase("CONFIRMED")
                || status.equalsIgnoreCase("SHIPPED")
                || status.equalsIgnoreCase("DELIVERED")
                || status.equalsIgnoreCase("CANCELLED");
    }


    // Helper method to validate order status transitions
    private boolean isValidTransition(String current, String next) {

        if (current == null || next == null) {
            return false;
        }

        switch (current) {

            case "PLACED":
                return next.equalsIgnoreCase("CONFIRMED")
                        || next.equalsIgnoreCase("CANCELLED");

            case "CONFIRMED":
                return next.equalsIgnoreCase("SHIPPED")
                        || next.equalsIgnoreCase("CANCELLED");

            case "SHIPPED":
                return next.equalsIgnoreCase("DELIVERED");

            default:
                return false;
        }
    }

}