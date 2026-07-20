package com.shopsphere.controller;

import com.shopsphere.enums.UserRole;
import com.shopsphere.model.User;
import com.shopsphere.service.UserService;
import com.shopsphere.util.ConsoleScanner;

public class AuthController {
    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    public User register() {
        System.out.println("\n==================================");
        System.out.println("       CUSTOMER REGISTRATION      ");
        System.out.println("==================================");
        String name = ConsoleScanner.readStringRequired("Enter Full Name: ", "Full name");
        String email = ConsoleScanner.readStringRequired("Enter Email: ", "Email");
        String phone = ConsoleScanner.readStringRequired("Enter Phone Number: ", "Phone number");
        String password = ConsoleScanner.readStringRequired("Enter Password: ", "Password");

        User user = new User();
        user.setFullName(name);
        user.setEmail(email);
        user.setPhone(phone);
        user.setRole(UserRole.CUSTOMER);

        try {
            User registered = userService.register(user, password);
            System.out.println("\n>>> Success: Account registered successfully! Please log in.");
            return registered;
        } catch (Exception e) {
            System.out.println("\n>>> Error: Registration failed: " + e.getMessage());
            return null;
        }
    }

    public User login() {
        System.out.println("\n==================================");
        System.out.println("            USER LOGIN            ");
        System.out.println("==================================");
        String email = ConsoleScanner.readStringRequired("Enter Email: ", "Email");
        String password = ConsoleScanner.readStringRequired("Enter Password: ", "Password");

        try {
            User user = userService.login(email, password);
            System.out.println("\n>>> Success: Logged in successfully as " + user.getRole() + "! Welcome, " + user.getFullName() + ".");
            return user;
        } catch (Exception e) {
            System.out.println("\n>>> Error: Login failed: " + e.getMessage());
            return null;
        }
    }
}
