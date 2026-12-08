package com.fashionstore.dao;

import java.sql.SQLException;
import java.util.List;

import com.fashionstore.model.User;

public interface UserDAO {

    // Register a new customer
    boolean registerUser(User user) throws SQLException;

    // Authenticate customer using email and password
    User loginUser(String email, String password) throws SQLException;

    // Retrieve customer using user ID
    User getUserById(int userId) throws SQLException;

    // Retrieve customer using email
    User getUserByEmail(String email) throws SQLException;

    // Retrieve customer using phone number
    User getUserByPhone(String phone) throws SQLException;

    // Update customer profile
    boolean updateUser(User user) throws SQLException;

    // Update customer password
    boolean updatePassword(int userId, String newPasswordHash) throws SQLException;

    // Check whether email already exists
    boolean emailExists(String email) throws SQLException;

    // Check whether phone number already exists
    boolean phoneExists(String phone) throws SQLException;

    // Retrieve all customers
    List<User> getAllUsers() throws SQLException;

}