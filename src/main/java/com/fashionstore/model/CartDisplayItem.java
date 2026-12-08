package com.fashionstore.model;

import java.math.BigDecimal;

public class CartDisplayItem {

    private CartItem cartItem;
    private Product product;
    private ProductVariant variant;
    private BigDecimal lineTotal;

    public CartDisplayItem(
            CartItem cartItem,
            Product product,
            ProductVariant variant) {

        this.cartItem = cartItem;
        this.product = product;
        this.variant = variant;

        this.lineTotal = product.getPrice()
                .multiply(BigDecimal.valueOf(cartItem.getQuantity()));
    }

    public CartItem getCartItem() {
        return cartItem;
    }

    public Product getProduct() {
        return product;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}