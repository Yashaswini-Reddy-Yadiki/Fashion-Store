package com.dao.impl;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.fashionstore.dao.ProductDAO;
import com.fashionstore.model.Product;
import com.fashionstore.util.DBConnection;

public class ProductDAOImpl implements ProductDAO {

    // Helper class for building dynamic filtering queries
    private static class FilterQuery {

        StringBuilder query = new StringBuilder(
                " FROM products p WHERE p.is_active = TRUE ");

        List<Object> parameters = new ArrayList<>();
    }


    // 1. Add a new product
    @Override
    public boolean addProduct(Product product) throws SQLException {

        String sql = "INSERT INTO products "
                + "(category_id, product_name, description, brand, "
                + "colour, price, image_url, is_active) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getDescription());
            ps.setString(4, product.getBrand());
            ps.setString(5, product.getColour());
            ps.setBigDecimal(6, product.getPrice());
            ps.setString(7, product.getImageUrl());
            ps.setBoolean(8, product.isActive());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {

                    if (rs.next()) {
                        product.setProductId(rs.getInt(1));
                    }
                }

                return true;
            }
        }

        return false;
    }


    // 2. Update an existing product
    @Override
    public boolean updateProduct(Product product) throws SQLException {

        String sql = "UPDATE products SET "
                + "category_id = ?, "
                + "product_name = ?, "
                + "description = ?, "
                + "brand = ?, "
                + "colour = ?, "
                + "price = ?, "
                + "image_url = ?, "
                + "is_active = ? "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, product.getCategoryId());
            ps.setString(2, product.getProductName());
            ps.setString(3, product.getDescription());
            ps.setString(4, product.getBrand());
            ps.setString(5, product.getColour());
            ps.setBigDecimal(6, product.getPrice());
            ps.setString(7, product.getImageUrl());
            ps.setBoolean(8, product.isActive());
            ps.setInt(9, product.getProductId());

            return ps.executeUpdate() > 0;
        }
    }


    // 3. Delete a product using product ID
    @Override
    public boolean deleteProduct(int productId) throws SQLException {

        String sql = "DELETE FROM products WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            return ps.executeUpdate() > 0;
        }
    }


    // 4. Activate or deactivate a product
    @Override
    public boolean updateProductStatus(int productId, boolean isActive)
            throws SQLException {

        String sql = "UPDATE products SET is_active = ? "
                + "WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setBoolean(1, isActive);
            ps.setInt(2, productId);

            return ps.executeUpdate() > 0;
        }
    }


    // 5. Retrieve product using product ID
    @Override
    public Product getProductById(int productId) throws SQLException {

        String sql = "SELECT * FROM products WHERE product_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, productId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return mapProduct(rs);
                }
            }
        }

        return null;
    }


    // 6. Retrieve all products
    @Override
    public List<Product> getAllProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        }

        return products;
    }


    // 7. Retrieve all active products
    @Override
    public List<Product> getAllActiveProducts() throws SQLException {

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                   + "WHERE is_active = TRUE "
                   + "ORDER BY created_at DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                products.add(mapProduct(rs));
            }
        }

        return products;
    }


    // 8. Search products using keyword with pagination
    @Override
    public List<Product> searchProducts(String keyword, int offset, int limit)
            throws SQLException {

        return findProducts(
                keyword,
                null,
                null,
                null,
                null,
                null,
                null,
                "newest",
                "DESC",
                offset,
                limit
        );
    }


    // 9. Retrieve products using filters, sorting and pagination
    @Override
    public List<Product> findProducts(
            String keyword,
            Integer categoryId,
            String colour,
            String size,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String sortBy,
            String sortDirection,
            int offset,
            int limit
    ) throws SQLException {

        return findProducts(
                keyword,
                categoryId,
                null,
                null,
                colour,
                size,
                minPrice,
                maxPrice,
                inStock,
                sortBy,
                sortDirection,
                offset,
                limit
        );
    }


    // 9b. Retrieve products with categoryGroup ("men" / "women") and brand filters
    @Override
    public List<Product> findProducts(
            String keyword,
            Integer categoryId,
            String categoryGroup,
            String brand,
            String colour,
            String size,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock,
            String sortBy,
            String sortDirection,
            int offset,
            int limit
    ) throws SQLException {

        validatePagination(offset, limit);

        FilterQuery filter = buildFilterQuery(
                keyword,
                categoryId,
                categoryGroup,
                brand,
                colour,
                size,
                minPrice,
                maxPrice,
                inStock
        );

        String sql = "SELECT p.* " + filter.query
                + " ORDER BY " + getSortColumn(sortBy)
                + " " + getSortDirection(sortDirection)
                + ", p.product_id DESC"
                + " LIMIT ? OFFSET ?";

        List<Product> products = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            int parameterIndex = bindParameters(ps, filter.parameters);

            ps.setInt(parameterIndex++, limit);
            ps.setInt(parameterIndex, offset);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        }

        return products;
    }


    // 10. Count products matching selected filters
    @Override
    public int countMatchingProducts(
            String keyword,
            Integer categoryId,
            String colour,
            String size,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock
    ) throws SQLException {

        return countMatchingProducts(
                keyword,
                categoryId,
                null,
                null,
                colour,
                size,
                minPrice,
                maxPrice,
                inStock
        );
    }


    // 10b. Count products matching selected filters including categoryGroup and brand
    @Override
    public int countMatchingProducts(
            String keyword,
            Integer categoryId,
            String categoryGroup,
            String brand,
            String colour,
            String size,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock
    ) throws SQLException {

        FilterQuery filter = buildFilterQuery(
                keyword,
                categoryId,
                categoryGroup,
                brand,
                colour,
                size,
                minPrice,
                maxPrice,
                inStock
        );

        String sql = "SELECT COUNT(*) " + filter.query;

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            bindParameters(ps, filter.parameters);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }

        return 0;
    }


    // 11. Retrieve newly added products
    @Override
    public List<Product> getNewArrivals(int limit) throws SQLException {

        if (limit <= 0) {
            throw new IllegalArgumentException(
                    "Limit must be greater than zero.");
        }

        List<Product> products = new ArrayList<>();

        String sql = "SELECT * FROM products "
                   + "WHERE is_active = TRUE "
                   + "ORDER BY created_at DESC "
                   + "LIMIT ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, limit);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    products.add(mapProduct(rs));
                }
            }
        }

        return products;
    }


    // 12. Retrieve distinct active brand names
    @Override
    public List<String> getAllBrands() throws SQLException {

        List<String> brands = new ArrayList<>();

        String sql = "SELECT DISTINCT brand FROM products "
                   + "WHERE is_active = TRUE AND brand IS NOT NULL AND TRIM(brand) <> '' "
                   + "ORDER BY brand ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                brands.add(rs.getString("brand"));
            }
        }

        return brands;
    }


    // Helper method to build dynamic filtering conditions
    private FilterQuery buildFilterQuery(
            String keyword,
            Integer categoryId,
            String categoryGroup,
            String brand,
            String colour,
            String size,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock
    ) {

        FilterQuery filter = new FilterQuery();

        // Keyword search
        if (keyword != null && !keyword.trim().isEmpty()) {

            String searchKeyword = "%" + keyword.trim() + "%";

            filter.query.append(
                    " AND (p.product_name LIKE ? "
                  + "OR p.description LIKE ? "
                  + "OR p.brand LIKE ? "
                  + "OR p.colour LIKE ?) "
            );

            filter.parameters.add(searchKeyword);
            filter.parameters.add(searchKeyword);
            filter.parameters.add(searchKeyword);
            filter.parameters.add(searchKeyword);
        }


        // Category filter
        if (categoryId != null) {

            filter.query.append(" AND p.category_id = ? ");

            filter.parameters.add(categoryId);
        }


        // Category group filter ("men" / "women")
        if (categoryGroup != null && !categoryGroup.trim().isEmpty()) {

            String group = categoryGroup.trim().toLowerCase();

            if ("men".equals(group) || "women".equals(group)) {

                filter.query.append(
                        " AND EXISTS ("
                      + "SELECT 1 FROM categories c "
                      + "WHERE c.category_id = p.category_id "
                      + "AND LOWER(c.category_name) LIKE ?) "
                );

                filter.parameters.add(group + "%");
            }
        }


        // Brand filter
        if (brand != null && !brand.trim().isEmpty()) {

            filter.query.append(" AND LOWER(p.brand) = LOWER(?) ");

            filter.parameters.add(brand.trim());
        }


        // Colour filter
        if (colour != null && !colour.trim().isEmpty()) {

            filter.query.append(" AND LOWER(p.colour) = LOWER(?) ");

            filter.parameters.add(colour.trim());
        }


        // Minimum price filter
        if (minPrice != null) {

            filter.query.append(" AND p.price >= ? ");

            filter.parameters.add(minPrice);
        }


        // Maximum price filter
        if (maxPrice != null) {

            filter.query.append(" AND p.price <= ? ");

            filter.parameters.add(maxPrice);
        }


        // Size and availability filters
        if (size != null && !size.trim().isEmpty()) {

            filter.query.append(
                    " AND EXISTS ("
                  + "SELECT 1 FROM product_variants pv "
                  + "WHERE pv.product_id = p.product_id "
                  + "AND pv.size = ?"
            );

            filter.parameters.add(size.trim());

            if (Boolean.TRUE.equals(inStock)) {

                filter.query.append(" AND pv.stock_quantity > 0 ");

            } else if (Boolean.FALSE.equals(inStock)) {

                filter.query.append(" AND pv.stock_quantity = 0 ");
            }

            filter.query.append(") ");

        } else if (inStock != null) {

            if (inStock) {

                filter.query.append(
                        " AND EXISTS ("
                      + "SELECT 1 FROM product_variants pv "
                      + "WHERE pv.product_id = p.product_id "
                      + "AND pv.stock_quantity > 0) "
                );

            } else {

                filter.query.append(
                        " AND NOT EXISTS ("
                      + "SELECT 1 FROM product_variants pv "
                      + "WHERE pv.product_id = p.product_id "
                      + "AND pv.stock_quantity > 0) "
                );
            }
        }

        return filter;
    }


    // Helper method to bind dynamic query parameters
    private int bindParameters(
            PreparedStatement ps,
            List<Object> parameters
    ) throws SQLException {

        int index = 1;

        for (Object parameter : parameters) {

            ps.setObject(index++, parameter);
        }

        return index;
    }


    // Helper method to validate pagination
    private void validatePagination(int offset, int limit) {

        if (offset < 0 || limit <= 0) {

            throw new IllegalArgumentException(
                    "Invalid pagination values.");
        }
    }


    // Helper method to validate sorting column
    private String getSortColumn(String sortBy) {

        if (sortBy == null) {
            return "p.created_at";
        }

        switch (sortBy.toLowerCase()) {

            case "price":
                return "p.price";

            case "name":
            case "product_name":
                return "p.product_name";

            case "newest":
            case "created_at":
                return "p.created_at";

            default:
                return "p.created_at";
        }
    }


    // Helper method to validate sorting direction
    private String getSortDirection(String sortDirection) {

        if ("ASC".equalsIgnoreCase(sortDirection)) {
            return "ASC";
        }

        return "DESC";
    }


    // Helper method to convert ResultSet into Product object
    private Product mapProduct(ResultSet rs) throws SQLException {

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

        return product;
    }

}