package com.fashionstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.fashionstore.model.OrderItem;

public interface OrderItemDAO {

    // 1. Add a single item to an order
    boolean addOrderItem(OrderItem orderItem) throws SQLException;

    // 2. Add multiple items to an order
    boolean addOrderItems(List<OrderItem> orderItems) throws SQLException;

    // 3. Update an existing order item
    boolean updateOrderItem(OrderItem orderItem) throws SQLException;

    // 4. Update the quantity of an order item
    boolean updateQuantity(int orderItemId, int quantity) throws SQLException;

    // 5. Delete an order item using order item ID
    boolean deleteOrderItem(int orderItemId) throws SQLException;

    // 6. Delete all items belonging to a particular order
    boolean deleteOrderItemsByOrderId(int orderId) throws SQLException;

    // 7. Retrieve an order item using order item ID
    OrderItem getOrderItemById(int orderItemId) throws SQLException;

    // 8. Retrieve all items belonging to a particular order
    List<OrderItem> getOrderItemsByOrderId(int orderId) throws SQLException;

    // 9. Retrieve order items associated with a product variant
    List<OrderItem> getOrderItemsByVariantId(int variantId) throws SQLException;

    // 10. Retrieve an order item using order ID and variant ID
    OrderItem getOrderItemByOrderAndVariant(int orderId, int variantId)
            throws SQLException;

    // 11. Check whether an order item already exists
    boolean orderItemExists(int orderId, int variantId) throws SQLException;

    // 12. Count the number of items in a particular order
    int getOrderItemCount(int orderId) throws SQLException;

}