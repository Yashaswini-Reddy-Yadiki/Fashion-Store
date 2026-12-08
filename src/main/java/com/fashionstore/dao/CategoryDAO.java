package com.fashionstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.fashionstore.model.Category;

public interface CategoryDAO {

    // Add a new category
    boolean addCategory(Category category) throws SQLException;

    // Update an existing category
    boolean updateCategory(Category category) throws SQLException;

    // Delete a category using category ID
    boolean deleteCategory(int categoryId) throws SQLException;

    // Retrieve category using category ID
    Category getCategoryById(int categoryId) throws SQLException;

    // Retrieve category using category name
    Category getCategoryByName(String categoryName) throws SQLException;

    // Retrieve all categories
    List<Category> getAllCategories() throws SQLException;

}