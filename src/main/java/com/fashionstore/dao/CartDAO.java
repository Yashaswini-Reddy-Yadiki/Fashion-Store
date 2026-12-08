package com.fashionstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.fashionstore.model.Cart;

public interface CartDAO {

    // 1. Create a new cart for a customer
    boolean createCart(Cart cart) throws SQLException;

    // 2. Retrieve a cart using cart ID
    Cart getCartById(int cartId) throws SQLException;

    // 3. Retrieve a cart using customer ID
    Cart getCartByUserId(int userId) throws SQLException;

    // 4. Retrieve all carts
    List<Cart> getAllCarts() throws SQLException;

    // 5. Check whether a customer already has a cart
    boolean cartExistsByUserId(int userId) throws SQLException;

    // 6. Retrieve an existing cart or create one for the customer
    Cart getOrCreateCart(int userId) throws SQLException;

    // 7. Delete a cart using cart ID
    boolean deleteCart(int cartId) throws SQLException;

}