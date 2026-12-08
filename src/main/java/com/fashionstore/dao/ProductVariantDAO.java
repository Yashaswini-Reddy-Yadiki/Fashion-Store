package com.fashionstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.fashionstore.model.ProductVariant;

public interface ProductVariantDAO {

    // 1. Add a new product variant
    boolean addVariant(ProductVariant variant) throws SQLException;

    // 2. Update an existing product variant
    boolean updateVariant(ProductVariant variant) throws SQLException;

    // 3. Delete a product variant
    boolean deleteVariant(int variantId) throws SQLException;

    // 4. Retrieve a variant using variant ID
    ProductVariant getVariantById(int variantId) throws SQLException;

    // 5. Retrieve all variants belonging to a product
    List<ProductVariant> getVariantsByProductId(int productId) throws SQLException;

    // 6. Retrieve available variants belonging to a product
    List<ProductVariant> getAvailableVariantsByProductId(int productId)
            throws SQLException;

    // 7. Retrieve a specific variant using product ID and size
    ProductVariant getVariantByProductIdAndSize(int productId, String size)
            throws SQLException;

    // 8. Retrieve available sizes for a product
    List<String> getAvailableSizesByProductId(int productId) throws SQLException;

    // 9. Retrieve stock quantity of a variant
    int getStockQuantity(int variantId) throws SQLException;

    // 10. Check whether requested quantity is available
    boolean isAvailable(int variantId, int requestedQuantity) throws SQLException;

    // 11. Update stock quantity
    boolean updateStockQuantity(int variantId, int stockQuantity)
            throws SQLException;

    // 12. Decrease stock quantity
    boolean decreaseStock(int variantId, int quantity) throws SQLException;

    // 13. Increase stock quantity
    boolean increaseStock(int variantId, int quantity) throws SQLException;

}