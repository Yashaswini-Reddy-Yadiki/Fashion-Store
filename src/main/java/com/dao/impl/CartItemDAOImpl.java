package com.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.CartItemDAO;
import com.fashionstore.model.CartItem;
import com.fashionstore.util.DBConnection;

public class CartItemDAOImpl implements CartItemDAO {

    // Helper class to hold product stock information
    private static class VariantStock {

        private int stockQuantity;
        private boolean active;

        public VariantStock(int stockQuantity, boolean active) {
            this.stockQuantity = stockQuantity;
            this.active = active;
        }
    }


    // 1. Add a new item to the cart
    @Override
    public boolean addCartItem(CartItem cartItem) throws SQLException {

        if (!isValidCartItem(cartItem)) {
            return false;
        }

        String sql = "INSERT INTO cart_items "
                   + "(cart_id, variant_id, quantity) "
                   + "VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                VariantStock stock = lockVariant(
                        con, cartItem.getVariantId());

                if (stock == null
                        || !stock.active
                        || cartItem.getQuantity() > stock.stockQuantity) {

                    con.rollback();
                    return false;
                }

                try (PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, cartItem.getCartId());
                    ps.setInt(2, cartItem.getVariantId());
                    ps.setInt(3, cartItem.getQuantity());

                    int rowsAffected = ps.executeUpdate();

                    if (rowsAffected > 0) {

                        try (ResultSet rs = ps.getGeneratedKeys()) {

                            if (rs.next()) {
                                cartItem.setCartItemId(rs.getInt(1));
                            }
                        }
                    }

                    con.commit();

                    return rowsAffected > 0;
                }

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }
        }
    }


    // 2. Add an item or increase its quantity if it already exists
    @Override
    public boolean addOrUpdateCartItem(CartItem cartItem)
            throws SQLException {

        if (!isValidCartItem(cartItem)) {
            return false;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                VariantStock stock = lockVariant(
                        con, cartItem.getVariantId());

                if (stock == null || !stock.active) {
                    con.rollback();
                    return false;
                }

                String selectSql = "SELECT cart_item_id, quantity "
                                 + "FROM cart_items "
                                 + "WHERE cart_id = ? AND variant_id = ? "
                                 + "FOR UPDATE";

                int existingQuantity = 0;
                int existingCartItemId = 0;

                try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                    ps.setInt(1, cartItem.getCartId());
                    ps.setInt(2, cartItem.getVariantId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next()) {
                            existingCartItemId =
                                    rs.getInt("cart_item_id");

                            existingQuantity =
                                    rs.getInt("quantity");
                        }
                    }
                }

                int newQuantity =
                        existingQuantity + cartItem.getQuantity();

                if (newQuantity > stock.stockQuantity) {
                    con.rollback();
                    return false;
                }

                int rowsAffected;

                if (existingCartItemId > 0) {

                    String updateSql =
                            "UPDATE cart_items SET quantity = ? "
                          + "WHERE cart_item_id = ?";

                    try (PreparedStatement ps =
                            con.prepareStatement(updateSql)) {

                        ps.setInt(1, newQuantity);
                        ps.setInt(2, existingCartItemId);

                        rowsAffected = ps.executeUpdate();
                    }

                    cartItem.setCartItemId(existingCartItemId);

                } else {

                    String insertSql =
                            "INSERT INTO cart_items "
                          + "(cart_id, variant_id, quantity) "
                          + "VALUES (?, ?, ?)";

                    try (PreparedStatement ps = con.prepareStatement(
                            insertSql, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setInt(1, cartItem.getCartId());
                        ps.setInt(2, cartItem.getVariantId());
                        ps.setInt(3, newQuantity);

                        rowsAffected = ps.executeUpdate();

                        try (ResultSet rs = ps.getGeneratedKeys()) {

                            if (rs.next()) {
                                cartItem.setCartItemId(rs.getInt(1));
                            }
                        }
                    }
                }

                con.commit();

                return rowsAffected > 0;

            } catch (SQLException e) {

                con.rollback();
                throw e;
            }
        }
    }


    // 3. Update an existing cart item
    @Override
    public boolean updateCartItem(CartItem cartItem)
            throws SQLException {

        if (!isValidCartItem(cartItem)
                || cartItem.getCartItemId() <= 0) {

            return false;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                // Check whether the cart item exists
                String checkSql =
                        "SELECT 1 FROM cart_items "
                      + "WHERE cart_item_id = ? AND cart_id = ? "
                      + "FOR UPDATE";

                try (PreparedStatement ps = con.prepareStatement(checkSql)) {

                    ps.setInt(1, cartItem.getCartItemId());
                    ps.setInt(2, cartItem.getCartId());

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }
                    }
                }

                // Lock the selected product variant
                VariantStock stock = lockVariant(
                        con, cartItem.getVariantId());

                if (stock == null
                        || !stock.active
                        || cartItem.getQuantity() > stock.stockQuantity) {

                    con.rollback();
                    return false;
                }

                String updateSql =
                        "UPDATE cart_items SET "
                      + "variant_id = ?, quantity = ? "
                      + "WHERE cart_item_id = ? AND cart_id = ?";

                int rowsAffected;

                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {

                    ps.setInt(1, cartItem.getVariantId());
                    ps.setInt(2, cartItem.getQuantity());
                    ps.setInt(3, cartItem.getCartItemId());
                    ps.setInt(4, cartItem.getCartId());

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


    // 4. Update the quantity of a cart item
    @Override
    public boolean updateQuantity(int cartItemId, int quantity)
            throws SQLException {

        if (cartItemId <= 0 || quantity <= 0) {
            return false;
        }

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                String selectSql =
                        "SELECT variant_id FROM cart_items "
                      + "WHERE cart_item_id = ? FOR UPDATE";

                int variantId;

                try (PreparedStatement ps = con.prepareStatement(selectSql)) {

                    ps.setInt(1, cartItemId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            con.rollback();
                            return false;
                        }

                        variantId = rs.getInt("variant_id");
                    }
                }

                VariantStock stock = lockVariant(con, variantId);

                if (stock == null
                        || !stock.active
                        || quantity > stock.stockQuantity) {

                    con.rollback();
                    return false;
                }

                String updateSql =
                        "UPDATE cart_items SET quantity = ? "
                      + "WHERE cart_item_id = ?";

                int rowsAffected;

                try (PreparedStatement ps =
                        con.prepareStatement(updateSql)) {

                    ps.setInt(1, quantity);
                    ps.setInt(2, cartItemId);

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


    // 5. Remove an item from the cart
    @Override
    public boolean removeCartItem(int cartItemId) throws SQLException {

        String sql = "DELETE FROM cart_items WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartItemId);

            return ps.executeUpdate() > 0;
        }
    }


    // 6. Retrieve a cart item using cart item ID
    @Override
    public CartItem getCartItemById(int cartItemId) throws SQLException {

        String sql = "SELECT * FROM cart_items WHERE cart_item_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartItemId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapCartItem(rs);
                }
            }
        }

        return null;
    }


    // 7. Retrieve all items belonging to a particular cart
    @Override
    public List<CartItem> getCartItemsByCartId(int cartId)
            throws SQLException {

        List<CartItem> cartItems = new ArrayList<>();

        String sql = "SELECT * FROM cart_items "
                   + "WHERE cart_id = ? "
                   + "ORDER BY cart_item_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    cartItems.add(mapCartItem(rs));
                }
            }
        }

        return cartItems;
    }


    // 8. Retrieve an item using cart ID and variant ID
    @Override
    public CartItem getCartItemByCartAndVariant(
            int cartId, int variantId) throws SQLException {

        String sql = "SELECT * FROM cart_items "
                   + "WHERE cart_id = ? AND variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, variantId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapCartItem(rs);
                }
            }
        }

        return null;
    }


    // 9. Check whether a variant already exists in the cart
    @Override
    public boolean cartItemExists(int cartId, int variantId)
            throws SQLException {

        String sql = "SELECT 1 FROM cart_items "
                   + "WHERE cart_id = ? AND variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);
            ps.setInt(2, variantId);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }


    // 10. Retrieve the number of distinct items in a cart
    @Override
    public int getCartItemCount(int cartId) throws SQLException {

        String sql = "SELECT COUNT(*) FROM cart_items WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    // 10b. Retrieve the total unit quantity of all items in a cart
    @Override
    public int getTotalCartQuantity(int cartId) throws SQLException {

        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM cart_items WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    // 11. Calculate the cart subtotal
    @Override
    public BigDecimal getCartSubtotal(int cartId) throws SQLException {

        String sql =
                "SELECT COALESCE(SUM(p.price * ci.quantity), 0.00) "
              + "FROM cart_items ci "
              + "JOIN product_variants pv "
              + "ON ci.variant_id = pv.variant_id "
              + "JOIN products p "
              + "ON pv.product_id = p.product_id "
              + "WHERE ci.cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal(1);
                }
            }
        }

        return BigDecimal.ZERO;
    }


    // 12. Remove all items from a particular cart
    @Override
    public boolean clearCart(int cartId) throws SQLException {

        String sql = "DELETE FROM cart_items WHERE cart_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, cartId);

            ps.executeUpdate();

            // An already-empty cart is also considered successfully cleared.
            return true;
        }
    }


    // Helper method to validate cart item information
    private boolean isValidCartItem(CartItem cartItem) {

        return cartItem != null
                && cartItem.getCartId() > 0
                && cartItem.getVariantId() > 0
                && cartItem.getQuantity() > 0;
    }


    // Helper method to lock a variant and retrieve its stock
    private VariantStock lockVariant(Connection con, int variantId)
            throws SQLException {

        String sql =
                "SELECT pv.stock_quantity, p.is_active "
              + "FROM product_variants pv "
              + "JOIN products p "
              + "ON pv.product_id = p.product_id "
              + "WHERE pv.variant_id = ? "
              + "FOR UPDATE";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    return new VariantStock(
                            rs.getInt("stock_quantity"),
                            rs.getBoolean("is_active")
                    );
                }
            }
        }

        return null;
    }


    // Helper method to convert ResultSet into CartItem object
    private CartItem mapCartItem(ResultSet rs) throws SQLException {

        CartItem cartItem = new CartItem();

        cartItem.setCartItemId(rs.getInt("cart_item_id"));
        cartItem.setCartId(rs.getInt("cart_id"));
        cartItem.setVariantId(rs.getInt("variant_id"));
        cartItem.setQuantity(rs.getInt("quantity"));

        return cartItem;
    }

}