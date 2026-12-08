package com.fashionstore.model;

import java.sql.Timestamp;

public class WishlistItem {

    private int wishlistItemId;
    private int userId;
    private int productId;
    private Timestamp createdAt;

    public WishlistItem() {
    }

    public WishlistItem(int wishlistItemId, int userId, int productId, Timestamp createdAt) {
        this.wishlistItemId = wishlistItemId;
        this.userId = userId;
        this.productId = productId;
        this.createdAt = createdAt;
    }

    public int getWishlistItemId() {
        return wishlistItemId;
    }

    public void setWishlistItemId(int wishlistItemId) {
        this.wishlistItemId = wishlistItemId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getProductId() {
        return productId;
    }

    public void setProductId(int productId) {
        this.productId = productId;
    }

    public Timestamp getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Timestamp createdAt) {
        this.createdAt = createdAt;
    }
}
