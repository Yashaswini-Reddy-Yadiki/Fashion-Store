package com.fashionstore.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.fashionstore.model.CartItem;

public interface CartItemDAO {

    // 1. Add a new item to the cart
    boolean addCartItem(CartItem cartItem) throws SQLException;

    // 2. Add an item or increase its quantity if it already exists
    boolean addOrUpdateCartItem(CartItem cartItem) throws SQLException;

    // 3. Update an existing cart item
    boolean updateCartItem(CartItem cartItem) throws SQLException;

    // 4. Update the quantity of a cart item
    boolean updateQuantity(int cartItemId, int quantity) throws SQLException;

    // 5. Remove an item from the cart using cart item ID
    boolean removeCartItem(int cartItemId) throws SQLException;

    // 6. Retrieve a cart item using cart item ID
    CartItem getCartItemById(int cartItemId) throws SQLException;

    // 7. Retrieve all items belonging to a particular cart
    List<CartItem> getCartItemsByCartId(int cartId) throws SQLException;

    // 8. Retrieve an item using cart ID and variant ID
    CartItem getCartItemByCartAndVariant(int cartId, int variantId)
            throws SQLException;

    // 9. Check whether a particular variant already exists in the cart
    boolean cartItemExists(int cartId, int variantId) throws SQLException;

    // 10. Retrieve the number of distinct items in a cart
    int getCartItemCount(int cartId) throws SQLException;

    // 10b. Retrieve the total unit quantity of all items in a cart
    int getTotalCartQuantity(int cartId) throws SQLException;

    // 11. Calculate the total price of all items in a cart
    BigDecimal getCartSubtotal(int cartId) throws SQLException;

    // 12. Remove all items from a particular cart
    boolean clearCart(int cartId) throws SQLException;

}