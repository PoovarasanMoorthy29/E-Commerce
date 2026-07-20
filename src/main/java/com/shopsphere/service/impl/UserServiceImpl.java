package com.shopsphere.service.impl;

import com.shopsphere.config.DbConnectionManager;
import com.shopsphere.dao.CartDAO;
import com.shopsphere.dao.UserDAO;
import com.shopsphere.exception.InvalidCredentialsException;
import com.shopsphere.exception.ShopSphereException;
import com.shopsphere.exception.UserNotFoundException;
import com.shopsphere.model.Cart;
import com.shopsphere.model.User;
import com.shopsphere.service.UserService;
import com.shopsphere.util.InputValidator;
import com.shopsphere.util.PasswordHasher;

import java.sql.SQLException;
import java.util.List;

public class UserServiceImpl implements UserService {

    private final UserDAO userDAO;
    private final CartDAO cartDAO;

    public UserServiceImpl(UserDAO userDAO, CartDAO cartDAO) {
        this.userDAO = userDAO;
        this.cartDAO = cartDAO;
    }

    @Override
    public User register(User user, String plainPassword) {
        if (user == null) {
            throw new ShopSphereException("User details cannot be null.");
        }
        if (!InputValidator.isNonEmptyString(user.getFullName())) {
            throw new ShopSphereException("Full name is required.");
        }
        if (!InputValidator.isValidEmail(user.getEmail())) {
            throw new ShopSphereException("Invalid email format.");
        }
        if (!InputValidator.isValidPhone(user.getPhone())) {
            throw new ShopSphereException("Invalid phone number. Must be between 10 to 15 digits.");
        }
        if (!InputValidator.isValidPassword(plainPassword)) {
            throw new ShopSphereException("Password is too weak. Must be at least 8 characters, and contain a digit, an uppercase letter, and a special character.");
        }

        try {
            if (userDAO.findByEmail(user.getEmail()) != null) {
                throw new ShopSphereException("Email '" + user.getEmail() + "' is already registered.");
            }
        } catch (SQLException e) {
            throw new ShopSphereException("Database error during email check.", e);
        }

        user.setPasswordHash(PasswordHasher.hash(plainPassword));

        try {
            DbConnectionManager.startTransaction();
            
            // Create user row
            User registeredUser = userDAO.create(user);
            
            // Create associated shopping cart
            Cart cart = new Cart();
            cart.setUserId(registeredUser.getId());
            cartDAO.create(cart);
            
            DbConnectionManager.commitTransaction();
            return registeredUser;
        } catch (Exception e) {
            DbConnectionManager.rollbackTransaction();
            throw new ShopSphereException("Registration failed: " + e.getMessage(), e);
        }
    }

    @Override
    public User login(String email, String plainPassword) {
        if (!InputValidator.isNonEmptyString(email) || !InputValidator.isNonEmptyString(plainPassword)) {
            throw new ShopSphereException("Email and password are required.");
        }
        try {
            User user = userDAO.findByEmail(email);
            if (user == null) {
                throw new UserNotFoundException("User with email '" + email + "' not found.");
            }
            if (!PasswordHasher.check(plainPassword, user.getPasswordHash())) {
                throw new InvalidCredentialsException("Invalid password.");
            }
            return user;
        } catch (SQLException e) {
            throw new ShopSphereException("Database error during login.", e);
        }
    }

    @Override
    public User findById(Long userId) {
        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                throw new UserNotFoundException("User not found.");
            }
            return user;
        } catch (SQLException e) {
            throw new ShopSphereException("Database error fetching user details.", e);
        }
    }

    @Override
    public boolean updateProfile(User user) {
        if (user == null || user.getId() == null) {
            throw new ShopSphereException("User profile details are invalid.");
        }
        if (!InputValidator.isNonEmptyString(user.getFullName())) {
            throw new ShopSphereException("Full name is required.");
        }
        if (!InputValidator.isValidPhone(user.getPhone())) {
            throw new ShopSphereException("Invalid phone format.");
        }

        try {
            // Keep existing password hash and email
            User existing = userDAO.findById(user.getId());
            if (existing == null) {
                throw new UserNotFoundException("User not found.");
            }
            existing.setFullName(user.getFullName());
            existing.setPhone(user.getPhone());
            return userDAO.update(existing);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error during profile update.", e);
        }
    }

    @Override
    public boolean changePassword(Long userId, String oldPassword, String newPassword) {
        if (!InputValidator.isNonEmptyString(oldPassword) || !InputValidator.isNonEmptyString(newPassword)) {
            throw new ShopSphereException("Old and new passwords are required.");
        }
        if (!InputValidator.isValidPassword(newPassword)) {
            throw new ShopSphereException("New password is too weak.");
        }

        try {
            User user = userDAO.findById(userId);
            if (user == null) {
                throw new UserNotFoundException("User not found.");
            }
            if (!PasswordHasher.check(oldPassword, user.getPasswordHash())) {
                throw new InvalidCredentialsException("Current password does not match.");
            }
            user.setPasswordHash(PasswordHasher.hash(newPassword));
            return userDAO.update(user);
        } catch (SQLException e) {
            throw new ShopSphereException("Database error changing password.", e);
        }
    }

    @Override
    public List<User> getAllCustomers() {
        try {
            return userDAO.findAllCustomers();
        } catch (SQLException e) {
            throw new ShopSphereException("Database error retrieving customers.", e);
        }
    }
}
