package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.CartDAO;
import com.fashionstore.model.Cart;
import com.fashionstore.util.DBConnection;

public class CartDAOImpl implements CartDAO {

    // 1. Create a new cart for a customer
    @Override
    public boolean createCart(Cart cart) throws SQLException {

        if (cart == null || cart.getUserId() <= 0) {
            return false;
        }

        String sql = "INSERT INTO carts (user_id) VALUES (?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, cart.getUserId());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        cart.setCartId(rs.getInt(1));
                    }
                }

                return true;
            }
        }

        return false;
    }


    // 2. Retrieve a cart using cart ID
    @Override
    public Cart getCartById(int cartId) throws SQLException {

        String sql = "SELECT * FROM carts WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapCart(rs);
                }
            }
        }

        return null;
    }


    // 3. Retrieve a cart using customer ID
    @Override
    public Cart getCartByUserId(int userId) throws SQLException {

        String sql = "SELECT * FROM carts WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapCart(rs);
                }
            }
        }

        return null;
    }


    // 4. Retrieve all carts
    @Override
    public List<Cart> getAllCarts() throws SQLException {

        List<Cart> carts = new ArrayList<>();

        String sql = "SELECT * FROM carts ORDER BY cart_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                carts.add(mapCart(rs));
            }
        }

        return carts;
    }


    // 5. Check whether a customer already has a cart
    @Override
    public boolean cartExistsByUserId(int userId) throws SQLException {

        String sql = "SELECT 1 FROM carts WHERE user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }


    // 6. Retrieve an existing cart or create one
    @Override
    public Cart getOrCreateCart(int userId) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException("Invalid user ID.");
        }

        String insertSql =
                "INSERT INTO carts (user_id) VALUES (?) "
              + "ON DUPLICATE KEY UPDATE cart_id = cart_id";

        try (Connection con = DBConnection.getConnection()) {

            // Create cart if one does not already exist
            try (PreparedStatement ps = con.prepareStatement(insertSql)) {

                ps.setInt(1, userId);
                ps.executeUpdate();
            }

            // Retrieve the existing or newly created cart
            String selectSql = "SELECT * FROM carts WHERE user_id = ?";

            try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                ps.setInt(1, userId);

                try (ResultSet rs = ps.executeQuery()) {

                    if (rs.next()) {
                        return mapCart(rs);
                    }
                }
            }
        }

        return null;
    }


    // 7. Delete a cart using cart ID
    @Override
    public boolean deleteCart(int cartId) throws SQLException {

        String deleteItemsSql =
                "DELETE FROM cart_items WHERE cart_id = ?";

        String deleteCartSql =
                "DELETE FROM carts WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // First delete the items belonging to the cart
                try (PreparedStatement ps =
                        con.prepareStatement(deleteItemsSql)) {

                    ps.setInt(1, cartId);
                    ps.executeUpdate();
                }

                // Then delete the cart
                int rowsAffected;

                try (PreparedStatement ps =
                        con.prepareStatement(deleteCartSql)) {

                    ps.setInt(1, cartId);
                    rowsAffected = ps.executeUpdate();
                }

                con.commit();

                return rowsAffected > 0;

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }
        }
    }


    // Helper method to convert ResultSet into Cart object
    private Cart mapCart(ResultSet rs) throws SQLException {

        Cart cart = new Cart();

        cart.setCartId(rs.getInt("cart_id"));
        cart.setUserId(rs.getInt("user_id"));
        cart.setCreatedAt(rs.getTimestamp("created_at"));

        return cart;
    }

}