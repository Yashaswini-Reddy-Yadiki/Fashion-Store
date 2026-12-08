package com.dao.impl;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.ProductVariantDAO;
import com.fashionstore.model.ProductVariant;
import com.fashionstore.util.DBConnection;

public class ProductVariantDAOImpl implements ProductVariantDAO {

    // 1. Add a new product variant
    @Override
    public boolean addVariant(ProductVariant variant) throws SQLException {

        String sql = "INSERT INTO product_variants "
                   + "(product_id, size, stock_quantity) "
                   + "VALUES (?, ?, ?)";

        if (variant == null
                || variant.getProductId() <= 0
                || variant.getSize() == null
                || variant.getSize().trim().isEmpty()
                || variant.getStockQuantity() < 0) {

            return false;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, variant.getProductId());
            ps.setString(2, variant.getSize().trim());
            ps.setInt(3, variant.getStockQuantity());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        variant.setVariantId(rs.getInt(1));
                    }
                }

                return true;
            }
        }

        return false;
    }


    // 2. Update an existing product variant
    @Override
    public boolean updateVariant(ProductVariant variant) throws SQLException {

        String sql = "UPDATE product_variants SET "
                   + "product_id = ?, "
                   + "size = ?, "
                   + "stock_quantity = ? "
                   + "WHERE variant_id = ?";

        if (variant == null
                || variant.getProductId() <= 0
                || variant.getVariantId() <= 0
                || variant.getSize() == null
                || variant.getSize().trim().isEmpty()
                || variant.getStockQuantity() < 0) {

            return false;
        }

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variant.getProductId());
            ps.setString(2, variant.getSize().trim());
            ps.setInt(3, variant.getStockQuantity());
            ps.setInt(4, variant.getVariantId());

            return ps.executeUpdate() > 0;
        }
    }


    // 3. Delete a product variant
    @Override
    public boolean deleteVariant(int variantId) throws SQLException {

        String sql = "DELETE FROM product_variants WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            return ps.executeUpdate() > 0;
        }
    }


    // 4. Retrieve a variant using variant ID
    @Override
    public ProductVariant getVariantById(int variantId)
            throws SQLException {

        String sql = "SELECT * FROM product_variants WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapVariant(rs);
                }
            }
        }

        return null;
    }


    // 5. Retrieve all variants belonging to a product
    @Override
    public List<ProductVariant> getVariantsByProductId(int productId)
            throws SQLException {

        List<ProductVariant> variants = new ArrayList<>();

        String sql = "SELECT * FROM product_variants "
                   + "WHERE product_id = ? "
                   + "ORDER BY size";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    variants.add(mapVariant(rs));
                }
            }
        }

        return variants;
    }


    // 6. Retrieve available variants belonging to a product
    @Override
    public List<ProductVariant> getAvailableVariantsByProductId(int productId)
            throws SQLException {

        List<ProductVariant> variants = new ArrayList<>();

        String sql = "SELECT * FROM product_variants "
                   + "WHERE product_id = ? "
                   + "AND stock_quantity > 0 "
                   + "ORDER BY size";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    variants.add(mapVariant(rs));
                }
            }
        }

        return variants;
    }


    // 7. Retrieve variant using product ID and size
    @Override
    public ProductVariant getVariantByProductIdAndSize(
            int productId, String size) throws SQLException {

        String sql = "SELECT * FROM product_variants "
                   + "WHERE product_id = ? AND size = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);
            ps.setString(2, size);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapVariant(rs);
                }
            }
        }

        return null;
    }


    // 8. Retrieve available sizes for a product
    @Override
    public List<String> getAvailableSizesByProductId(int productId)
            throws SQLException {

        List<String> sizes = new ArrayList<>();

        String sql = "SELECT size FROM product_variants "
                   + "WHERE product_id = ? "
                   + "AND stock_quantity > 0 "
                   + "ORDER BY size";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    sizes.add(rs.getString("size"));
                }
            }
        }

        return sizes;
    }


    // 9. Retrieve stock quantity of a variant
    @Override
    public int getStockQuantity(int variantId) throws SQLException {

        String sql = "SELECT stock_quantity "
                   + "FROM product_variants "
                   + "WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("stock_quantity");
                }
            }
        }

        return 0;
    }


    // 10. Check whether requested quantity is available
    @Override
    public boolean isAvailable(int variantId, int requestedQuantity)
            throws SQLException {

        if (requestedQuantity <= 0) {
            return false;
        }

        String sql = "SELECT 1 FROM product_variants "
                   + "WHERE variant_id = ? "
                   + "AND stock_quantity >= ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, variantId);
            ps.setInt(2, requestedQuantity);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }


    // 11. Update stock quantity
    @Override
    public boolean updateStockQuantity(int variantId, int stockQuantity)
            throws SQLException {

        if (stockQuantity < 0) {
            return false;
        }

        String sql = "UPDATE product_variants "
                   + "SET stock_quantity = ? "
                   + "WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, stockQuantity);
            ps.setInt(2, variantId);

            return ps.executeUpdate() > 0;
        }
    }


    // 12. Decrease stock quantity
    @Override
    public boolean decreaseStock(int variantId, int quantity)
            throws SQLException {

        if (quantity <= 0) {
            return false;
        }

        String sql = "UPDATE product_variants "
                   + "SET stock_quantity = stock_quantity - ? "
                   + "WHERE variant_id = ? "
                   + "AND stock_quantity >= ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, variantId);
            ps.setInt(3, quantity);

            return ps.executeUpdate() > 0;
        }
    }


    // 13. Increase stock quantity
    @Override
    public boolean increaseStock(int variantId, int quantity)
            throws SQLException {

        if (quantity <= 0) {
            return false;
        }

        String sql = "UPDATE product_variants "
                   + "SET stock_quantity = stock_quantity + ? "
                   + "WHERE variant_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, quantity);
            ps.setInt(2, variantId);

            return ps.executeUpdate() > 0;
        }
    }


    // Helper method to convert ResultSet into ProductVariant object
    private ProductVariant mapVariant(ResultSet rs) throws SQLException {

        ProductVariant variant = new ProductVariant();

        variant.setVariantId(rs.getInt("variant_id"));
        variant.setProductId(rs.getInt("product_id"));
        variant.setSize(rs.getString("size"));
        variant.setStockQuantity(rs.getInt("stock_quantity"));

        return variant;
    }

}