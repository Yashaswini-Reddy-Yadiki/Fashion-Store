package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.OrderItemDAO;
import com.fashionstore.model.OrderItem;
import com.fashionstore.util.DBConnection;

public class OrderItemDAOImpl implements OrderItemDAO {

    // 1. Add a single item to an order
    @Override
    public boolean addOrderItem(OrderItem orderItem) throws SQLException {

        if (!isValidOrderItem(orderItem)) {
            return false;
        }

        String sql = "INSERT INTO order_items "
                   + "(order_id, variant_id, quantity, unit_price) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, orderItem.getOrderId());
            ps.setInt(2, orderItem.getVariantId());
            ps.setInt(3, orderItem.getQuantity());
            ps.setBigDecimal(4, orderItem.getUnitPrice());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        orderItem.setOrderItemId(rs.getInt(1));
                    }
                }

                return true;
            }
        }

        return false;
    }


    // 2. Add multiple items to an order
    @Override
    public boolean addOrderItems(List<OrderItem> orderItems)
            throws SQLException {

        if (orderItems == null || orderItems.isEmpty()) {
            return false;
        }

        for (OrderItem item : orderItems) {
            if (!isValidOrderItem(item)) {
                return false;
            }
        }

        String sql = "INSERT INTO order_items "
                   + "(order_id, variant_id, quantity, unit_price) "
                   + "VALUES (?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try (PreparedStatement ps = con.prepareStatement(
                    sql, Statement.RETURN_GENERATED_KEYS)) {

                for (OrderItem item : orderItems) {

                    ps.setInt(1, item.getOrderId());
                    ps.setInt(2, item.getVariantId());
                    ps.setInt(3, item.getQuantity());
                    ps.setBigDecimal(4, item.getUnitPrice());

                    ps.executeUpdate();

                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {
                            item.setOrderItemId(rs.getInt(1));
                        }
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


    // 3. Update an existing order item
    @Override
    public boolean updateOrderItem(OrderItem orderItem)
            throws SQLException {

        if (!isValidOrderItem(orderItem)
                || orderItem.getOrderItemId() <= 0) {

            return false;
        }

        String sql = "UPDATE order_items SET "
                   + "order_id = ?, "
                   + "variant_id = ?, "
                   + "quantity = ?, "
                   + "unit_price = ? "
                   + "WHERE order_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderItem.getOrderId());
            ps.setInt(2, orderItem.getVariantId());
            ps.setInt(3, orderItem.getQuantity());
            ps.setBigDecimal(4, orderItem.getUnitPrice());
            ps.setInt(5, orderItem.getOrderItemId());

            return ps.executeUpdate() > 0;
        }
    }


    // 4. Update the quantity of an order item
    @Override
    public boolean updateQuantity(int orderItemId, int quantity)
            throws SQLException {

        if (orderItemId <= 0 || quantity <= 0) {
            return false;
        }

        String sql = "UPDATE order_items "
                   + "SET quantity = ? "
                   + "WHERE order_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, orderItemId);

            return ps.executeUpdate() > 0;
        }
    }


    // 5. Delete an order item using order item ID
    @Override
    public boolean deleteOrderItem(int orderItemId)
            throws SQLException {

        String sql = "DELETE FROM order_items "
                   + "WHERE order_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderItemId);

            return ps.executeUpdate() > 0;
        }
    }


    // 6. Delete all items belonging to a particular order
    @Override
    public boolean deleteOrderItemsByOrderId(int orderId)
            throws SQLException {

        String sql = "DELETE FROM order_items WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            ps.executeUpdate();

            return true;
        }
    }


    // 7. Retrieve an order item using order item ID
    @Override
    public OrderItem getOrderItemById(int orderItemId)
            throws SQLException {

        String sql = "SELECT * FROM order_items "
                   + "WHERE order_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderItemId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapOrderItem(rs);
                }
            }
        }

        return null;
    }


    // 8. Retrieve all items belonging to a particular order
    @Override
    public List<OrderItem> getOrderItemsByOrderId(int orderId)
            throws SQLException {

        List<OrderItem> orderItems = new ArrayList<>();

        String sql = "SELECT * FROM order_items "
                   + "WHERE order_id = ? "
                   + "ORDER BY order_item_id";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    orderItems.add(mapOrderItem(rs));
                }
            }
        }

        return orderItems;
    }


    // 9. Retrieve order items associated with a product variant
    @Override
    public List<OrderItem> getOrderItemsByVariantId(int variantId)
            throws SQLException {

        List<OrderItem> orderItems = new ArrayList<>();

        String sql = "SELECT * FROM order_items "
                   + "WHERE variant_id = ? "
                   + "ORDER BY order_item_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    orderItems.add(mapOrderItem(rs));
                }
            }
        }

        return orderItems;
    }


    // 10. Retrieve an order item using order ID and variant ID
    @Override
    public OrderItem getOrderItemByOrderAndVariant(
            int orderId, int variantId) throws SQLException {

        String sql = "SELECT * FROM order_items "
                   + "WHERE order_id = ? AND variant_id = ? "
                   + "ORDER BY order_item_id "
                   + "LIMIT 1";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, variantId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapOrderItem(rs);
                }
            }
        }

        return null;
    }


    // 11. Check whether an order item already exists
    @Override
    public boolean orderItemExists(int orderId, int variantId)
            throws SQLException {

        String sql = "SELECT 1 FROM order_items "
                   + "WHERE order_id = ? AND variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);
            ps.setInt(2, variantId);

            try (ResultSet rs = ps.executeQuery()) {

                return rs.next();
            }
        }
    }


    // 12. Count the number of items in a particular order
    @Override
    public int getOrderItemCount(int orderId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM order_items "
                   + "WHERE order_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, orderId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    // Helper method to validate order item information
    private boolean isValidOrderItem(OrderItem orderItem) {

        return orderItem != null
                && orderItem.getOrderId() > 0
                && orderItem.getVariantId() > 0
                && orderItem.getQuantity() > 0
                && orderItem.getUnitPrice() != null
                && orderItem.getUnitPrice().signum() >= 0;
    }


    // Helper method to convert ResultSet into OrderItem object
    private OrderItem mapOrderItem(ResultSet rs) throws SQLException {

        OrderItem orderItem = new OrderItem();

        orderItem.setOrderItemId(rs.getInt("order_item_id"));
        orderItem.setOrderId(rs.getInt("order_id"));
        orderItem.setVariantId(rs.getInt("variant_id"));
        orderItem.setQuantity(rs.getInt("quantity"));
        orderItem.setUnitPrice(rs.getBigDecimal("unit_price"));

        return orderItem;
    }

}