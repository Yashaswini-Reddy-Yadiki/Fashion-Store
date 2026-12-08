package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.fashionstore.dao.WishlistDAO;
import com.fashionstore.model.Product;
import com.fashionstore.util.DBConnection;

public class WishlistDAOImpl implements WishlistDAO {

    @Override
    public boolean addToWishlist(int userId, int productId) throws SQLException {
        if (userId <= 0 || productId <= 0) {
            return false;
        }

        String sql = "INSERT IGNORE INTO wishlist_items (user_id, product_id) "
                   + "SELECT ?, p.product_id FROM products p "
                   + "WHERE p.product_id = ? AND p.is_active = TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);
            ps.executeUpdate();
            return isInWishlist(userId, productId);
        }
    }

    @Override
    public boolean removeFromWishlist(int userId, int productId) throws SQLException {
        if (userId <= 0 || productId <= 0) {
            return false;
        }

        String sql = "DELETE FROM wishlist_items WHERE user_id = ? AND product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean toggleWishlist(int userId, int productId) throws SQLException {
        if (userId <= 0 || productId <= 0) {
            return false;
        }

        if (isInWishlist(userId, productId)) {
            removeFromWishlist(userId, productId);
            return false;
        } else {
            return addToWishlist(userId, productId);
        }
    }

    @Override
    public boolean isInWishlist(int userId, int productId) throws SQLException {
        if (userId <= 0 || productId <= 0) {
            return false;
        }

        String sql = "SELECT 1 FROM wishlist_items w "
                   + "JOIN products p ON w.product_id = p.product_id "
                   + "WHERE w.user_id = ? AND w.product_id = ? AND p.is_active = TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, productId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public List<Product> getWishlistProductsByUserId(int userId) throws SQLException {
        List<Product> products = new ArrayList<>();

        if (userId <= 0) {
            return products;
        }

        String sql = "SELECT p.* FROM wishlist_items w "
                   + "JOIN products p ON w.product_id = p.product_id "
                   + "WHERE w.user_id = ? AND p.is_active = TRUE "
                   + "ORDER BY w.created_at DESC, w.wishlist_item_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product product = new Product();
                    product.setProductId(rs.getInt("product_id"));
                    product.setCategoryId(rs.getInt("category_id"));
                    product.setProductName(rs.getString("product_name"));
                    product.setDescription(rs.getString("description"));
                    product.setBrand(rs.getString("brand"));
                    product.setColour(rs.getString("colour"));
                    product.setPrice(rs.getBigDecimal("price"));
                    product.setImageUrl(rs.getString("image_url"));
                    product.setActive(rs.getBoolean("is_active"));
                    product.setCreatedAt(rs.getTimestamp("created_at"));
                    products.add(product);
                }
            }
        }

        return products;
    }

    @Override
    public Set<Integer> getWishlistedProductIds(int userId) throws SQLException {
        Set<Integer> ids = new HashSet<>();

        if (userId <= 0) {
            return ids;
        }

        String sql = "SELECT w.product_id FROM wishlist_items w "
                   + "JOIN products p ON w.product_id = p.product_id "
                   + "WHERE w.user_id = ? AND p.is_active = TRUE";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ids.add(rs.getInt("product_id"));
                }
            }
        }

        return ids;
    }

    @Override
    public int getWishlistCount(int userId) throws SQLException {
        if (userId <= 0) {
            return 0;
        }

        String sql = "SELECT COUNT(*) FROM wishlist_items w "
                   + "JOIN products p ON w.product_id = p.product_id "
                   + "WHERE w.user_id = ? AND p.is_active = TRUE";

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
}
