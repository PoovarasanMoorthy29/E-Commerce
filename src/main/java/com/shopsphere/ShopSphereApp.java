package com.shopsphere;

import com.shopsphere.controller.AdminController;
import com.shopsphere.controller.AuthController;
import com.shopsphere.controller.CustomerController;
import com.shopsphere.dao.*;
import com.shopsphere.dao.impl.*;
import com.shopsphere.enums.UserRole;
import com.shopsphere.model.Product;
import com.shopsphere.model.User;
import com.shopsphere.service.*;
import com.shopsphere.service.impl.*;
import com.shopsphere.util.ConsoleScanner;

import java.util.List;

public class ShopSphereApp {

    public static void main(String[] args) {
        // 1. Instantiate Data Access Objects (DAOs)
        UserDAO userDAO = new UserDAOImpl();
        CategoryDAO categoryDAO = new CategoryDAOImpl();
        ProductDAO productDAO = new ProductDAOImpl();
        CartDAO cartDAO = new CartDAOImpl();
        CartItemDAO cartItemDAO = new CartItemDAOImpl();
        WishlistDAO wishlistDAO = new WishlistDAOImpl();
        AddressDAO addressDAO = new AddressDAOImpl();
        OrderDAO orderDAO = new OrderDAOImpl();
        OrderItemDAO orderItemDAO = new OrderItemDAOImpl();
        ReviewDAO reviewDAO = new ReviewDAOImpl();

        // 2. Instantiate Service Implementations (Dependency Injection)
        UserService userService = new UserServiceImpl(userDAO, cartDAO);
        CategoryService categoryService = new CategoryServiceImpl(categoryDAO);
        ProductService productService = new ProductServiceImpl(productDAO, categoryDAO);
        CartService cartService = new CartServiceImpl(cartDAO, cartItemDAO, productDAO);
        WishlistService wishlistService = new WishlistServiceImpl(wishlistDAO, productDAO);
        AddressService addressService = new AddressServiceImpl(addressDAO);
        OrderService orderService = new OrderServiceImpl(orderDAO, orderItemDAO, cartDAO, cartItemDAO, productDAO, addressDAO);
        ReviewService reviewService = new ReviewServiceImpl(reviewDAO);
        DashboardService dashboardService = new DashboardServiceImpl(userDAO, productDAO, orderDAO);

        // 3. Instantiate Controllers
        AuthController authController = new AuthController(userService);
        CustomerController customerController = new CustomerController(
                productService, categoryService, cartService, wishlistService,
                addressService, orderService, reviewService, userService
        );
        AdminController adminController = new AdminController(
                productService, categoryService, userService, orderService, dashboardService
        );

        System.out.println("=================================================");
        System.out.println("         WELCOME TO SHOPSPHERE CONSOLE           ");
        System.out.println("=================================================");

        while (true) {
            System.out.println("\n--- Main Portal Menu ---");
            System.out.println("1. Register Account");
            System.out.println("2. Log In");
            System.out.println("3. Browse Product Catalog");
            System.out.println("4. Exit");
            System.out.println("------------------------");

            int choice = ConsoleScanner.readInt("Select choice (1-4): ", 1, 4);
            if (choice == 4) {
                System.out.println("\nThank you for visiting ShopSphere! Exiting app...");
                break;
            }

            switch (choice) {
                case 1 -> authController.register();
                case 2 -> {
                    User user = authController.login();
                    if (user != null) {
                        if (user.getRole() == UserRole.ADMIN) {
                            adminController.start(user);
                        } else {
                            customerController.start(user);
                        }
                    }
                }
                case 3 -> {
                    System.out.println("\n--- Public Product Catalog ---");
                    List<Product> products = productService.getAllActiveProducts();
                    if (products.isEmpty()) {
                        System.out.println("No active products in catalog right now.");
                    } else {
                        System.out.printf("%-5s | %-25s | %-12s | %-12s\n", "ID", "Name", "Price", "Stock Status");
                        System.out.println("------------------------------------------------------------------");
                        for (Product p : products) {
                            System.out.printf("%-5d | %-25s | $%-10.2f | %-12s\n",
                                    p.getId(), p.getName(), p.getPrice(),
                                    (p.getStockQuantity() > 0 ? "In Stock (" + p.getStockQuantity() + ")" : "Out of Stock")
                            );
                        }
                        System.out.println("Note: Register or Log In to add products to your cart and buy!");
                    }
                }
            }
        }
    }
}
