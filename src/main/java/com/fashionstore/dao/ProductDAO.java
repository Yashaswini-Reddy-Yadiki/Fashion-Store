package com.fashionstore.dao;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.fashionstore.model.Product;

public interface ProductDAO {

    // 1. Add a new product
    boolean addProduct(Product product) throws SQLException;

    // 2. Update an existing product
    boolean updateProduct(Product product) throws SQLException;

    // 3. Delete a product using product ID
    boolean deleteProduct(int productId) throws SQLException;

    // 4. Activate or deactivate a product
    boolean updateProductStatus(int productId, boolean isActive) throws SQLException;

    // 5. Retrieve a product using product ID
    Product getProductById(int productId) throws SQLException;

    // 6. Retrieve all products
    List<Product> getAllProducts() throws SQLException;

    // 7. Retrieve all active products
    List<Product> getAllActiveProducts() throws SQLException;

    // 8. Search products using keyword
    List<Product> searchProducts(String keyword, int offset, int limit)
            throws SQLException;

    // 9. Retrieve products using multiple filters, sorting and pagination
    List<Product> findProducts(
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
    ) throws SQLException;

    // 9b. Overload with categoryGroup ("men" / "women") and brand filter
    List<Product> findProducts(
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
    ) throws SQLException;

    // 10. Count products matching the selected filters
    int countMatchingProducts(
            String keyword,
            Integer categoryId,
            String colour,
            String size,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock
    ) throws SQLException;

    // 10b. Overload with categoryGroup and brand filter
    int countMatchingProducts(
            String keyword,
            Integer categoryId,
            String categoryGroup,
            String brand,
            String colour,
            String size,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean inStock
    ) throws SQLException;

    // 11. Retrieve newly added products
    List<Product> getNewArrivals(int limit) throws SQLException;

    // 12. Retrieve distinct active brand names
    List<String> getAllBrands() throws SQLException;

}
