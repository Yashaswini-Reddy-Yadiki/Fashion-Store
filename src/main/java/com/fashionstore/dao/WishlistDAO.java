package com.fashionstore.dao;

import java.sql.SQLException;
import java.util.List;
import java.util.Set;

import com.fashionstore.model.Product;

public interface WishlistDAO {

    boolean addToWishlist(int userId, int productId) throws SQLException;

    boolean removeFromWishlist(int userId, int productId) throws SQLException;

    boolean toggleWishlist(int userId, int productId) throws SQLException;

    boolean isInWishlist(int userId, int productId) throws SQLException;

    List<Product> getWishlistProductsByUserId(int userId) throws SQLException;

    Set<Integer> getWishlistedProductIds(int userId) throws SQLException;

    int getWishlistCount(int userId) throws SQLException;

}
