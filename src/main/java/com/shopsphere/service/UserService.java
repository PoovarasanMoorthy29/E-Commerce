package com.shopsphere.service;

import com.shopsphere.model.User;
import java.util.List;

public interface UserService {
    User register(User user, String plainPassword);
    User login(String email, String plainPassword);
    User findById(Long userId);
    boolean updateProfile(User user);
    boolean changePassword(Long userId, String oldPassword, String newPassword);
    List<User> getAllCustomers();
}
