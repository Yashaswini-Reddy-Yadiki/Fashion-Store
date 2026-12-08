package com.fashionstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.fashionstore.model.Order;

public interface OrderDAO {

    // 1. Place a complete order from the customer's cart
    boolean placeOrder(Order order, int cartId) throws SQLException;

    // 2. Update shipping information of an order
    boolean updateOrder(Order order) throws SQLException;

    // 3. Delete a cancelled order
    boolean deleteOrder(int orderId) throws SQLException;

    // 4. Retrieve an order using order ID
    Order getOrderById(int orderId) throws SQLException;

    // 5. Retrieve an order using order number
    Order getOrderByOrderNumber(String orderNumber) throws SQLException;

    // 6. Retrieve a particular order belonging to a customer
    Order getOrderByIdAndUserId(int orderId, int userId)
            throws SQLException;

    // 7. Retrieve all orders belonging to a customer
    List<Order> getOrdersByUserId(int userId) throws SQLException;

    // 8. Retrieve customer orders with pagination
    List<Order> getOrdersByUserId(
            int userId, int offset, int limit) throws SQLException;

    // 9. Retrieve all orders
    List<Order> getAllOrders() throws SQLException;

    // 10. Update order status
    boolean updateOrderStatus(int orderId, String orderStatus)
            throws SQLException;

    // 11. Cancel an eligible customer order
    boolean cancelOrder(int orderId, int userId) throws SQLException;

    // 12. Count orders belonging to a customer
    int countOrdersByUserId(int userId) throws SQLException;

}