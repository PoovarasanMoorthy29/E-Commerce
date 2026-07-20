package com.shopsphere.controller;

import com.shopsphere.enums.OrderStatus;
import com.shopsphere.model.*;
import com.shopsphere.service.*;
import com.shopsphere.util.ConsoleScanner;

import java.math.BigDecimal;
import java.util.List;

public class AdminController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final UserService userService;
    private final OrderService orderService;
    private final DashboardService dashboardService;

    public AdminController(ProductService productService, CategoryService categoryService, UserService userService, OrderService orderService, DashboardService dashboardService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.userService = userService;
        this.orderService = orderService;
        this.dashboardService = dashboardService;
    }

    public void start(User admin) {
        while (true) {
            System.out.println("\n==================================");
            System.out.println("            ADMIN MENU            ");
            System.out.println("==================================");
            System.out.println("1. View Dashboard");
            System.out.println("2. Manage Products");
            System.out.println("3. Manage Categories");
            System.out.println("4. Manage Inventory (Update Stock)");
            System.out.println("5. View All Customers");
            System.out.println("6. Manage Orders");
            System.out.println("7. Logout");
            System.out.println("==================================");

            int choice = ConsoleScanner.readInt("Select an option (1-7): ", 1, 7);
            if (choice == 7) {
                System.out.println("Logging out... Goodbye, admin!");
                break;
            }
            handleChoice(choice);
        }
    }

    private void handleChoice(int choice) {
        switch (choice) {
            case 1 -> viewDashboard();
            case 2 -> manageProducts();
            case 3 -> manageCategories();
            case 4 -> manageInventory();
            case 5 -> viewCustomers();
            case 6 -> manageOrders();
        }
    }

    // --- Dashboard ---
    private void viewDashboard() {
        System.out.println("\n=============================================");
        System.out.println("            ADMIN SALES DASHBOARD            ");
        System.out.println("=============================================");
        try {
            DashboardStats stats = dashboardService.getDashboardStats(5); // threshold 5 for low stock
            System.out.println("Total Customers:           " + stats.getTotalCustomers());
            System.out.println("Total Active Products:     " + stats.getTotalActiveProducts());
            System.out.println("Total Orders Placed:       " + stats.getTotalOrders());
            System.out.println("Pending Orders:            " + stats.getPendingOrders());
            System.out.println("Delivered Orders:          " + stats.getDeliveredOrders());
            System.out.printf("Total Completed Revenue:   $%-11.2f\n", stats.getTotalRevenue());
            System.out.println("=============================================");

            List<Product> lowStock = stats.getLowStockProducts();
            if (!lowStock.isEmpty()) {
                System.out.println("\n[WARNING] LOW STOCK ALERTS (Stock <= 5):");
                for (Product p : lowStock) {
                    System.out.println("- Product ID: " + p.getId() + " | Name: " + p.getName() + " | Stock Remaining: " + p.getStockQuantity());
                }
            } else {
                System.out.println("\nInventory Health Check: No products have critically low stock.");
            }
        } catch (Exception e) {
            System.out.println("Error loading dashboard: " + e.getMessage());
        }
    }

    // --- Product Management ---
    private void manageProducts() {
        while (true) {
            System.out.println("\n--- Manage Products ---");
            System.out.println("1. Add Product");
            System.out.println("2. Update Product details");
            System.out.println("3. Deactivate/Hide Product");
            System.out.println("4. View All Products");
            System.out.println("5. Back");
            int choice = ConsoleScanner.readInt("Enter choice (1-5): ", 1, 5);
            if (choice == 5) break;

            try {
                if (choice == 1) {
                    System.out.println("\n--- Add New Product ---");
                    String name = ConsoleScanner.readStringRequired("Name: ", "Product name");
                    String desc = ConsoleScanner.readString("Description: ");
                    BigDecimal price = ConsoleScanner.readBigDecimal("Price: ");
                    int stock = ConsoleScanner.readInt("Initial Stock Quantity: ");
                    int catId = ConsoleScanner.readInt("Category ID: ");

                    Product product = new Product();
                    product.setName(name);
                    product.setDescription(desc);
                    product.setPrice(price);
                    product.setStockQuantity(stock);
                    product.setCategoryId((long) catId);

                    productService.addProduct(product);
                    System.out.println(">>> Success: Product added successfully!");
                } else if (choice == 2) {
                    Long id = (long) ConsoleScanner.readInt("Enter Product ID to update: ");
                    Product prod = productService.getProductById(id);
                    if (prod == null) {
                        System.out.println("Product not found.");
                        return;
                    }
                    System.out.println("\nUpdating Product details (Press enter to retain existing):");
                    String name = ConsoleScanner.readString("Name [" + prod.getName() + "]: ");
                    String desc = ConsoleScanner.readString("Description [" + prod.getDescription() + "]: ");
                    String priceStr = ConsoleScanner.readString("Price [$" + prod.getPrice() + "]: ");
                    String stockStr = ConsoleScanner.readString("Stock [" + prod.getStockQuantity() + "]: ");
                    String catStr = ConsoleScanner.readString("Category ID [" + prod.getCategoryId() + "]: ");
                    System.out.println("Active Status: 1. Active / 2. Inactive");
                    boolean active = ConsoleScanner.readInt("Choice: ", 1, 2) == 1;

                    if (!name.isEmpty()) prod.setName(name);
                    if (!desc.isEmpty()) prod.setDescription(desc);
                    if (!priceStr.isEmpty()) prod.setPrice(new BigDecimal(priceStr));
                    if (!stockStr.isEmpty()) prod.setStockQuantity(Integer.parseInt(stockStr));
                    if (!catStr.isEmpty()) prod.setCategoryId(Long.parseLong(catStr));
                    prod.setActive(active);

                    productService.updateProduct(prod);
                    System.out.println(">>> Success: Product details updated!");
                } else if (choice == 3) {
                    Long id = (long) ConsoleScanner.readInt("Enter Product ID to deactivate: ");
                    productService.deactivateProduct(id);
                    System.out.println(">>> Success: Product deactivated!");
                } else if (choice == 4) {
                    List<Product> products = productService.getAllProducts();
                    System.out.println("\nAll Products in Database:");
                    System.out.printf("%-5s | %-25s | %-12s | %-10s | %-10s | %-10s\n", "ID", "Name", "Price", "Stock", "Category ID", "Active");
                    System.out.println("-------------------------------------------------------------------------------------");
                    for (Product p : products) {
                        System.out.printf("%-5d | %-25s | $%-10.2f | %-10d | %-11d | %-10b\n", p.getId(), p.getName(), p.getPrice(), p.getStockQuantity(), p.getCategoryId(), p.isActive());
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // --- Category Management ---
    private void manageCategories() {
        while (true) {
            System.out.println("\n--- Manage Categories ---");
            System.out.println("1. Add Category");
            System.out.println("2. Update Category details");
            System.out.println("3. Deactivate Category");
            System.out.println("4. View All Categories");
            System.out.println("5. Back");
            int choice = ConsoleScanner.readInt("Enter choice (1-5): ", 1, 5);
            if (choice == 5) break;

            try {
                if (choice == 1) {
                    System.out.println("\n--- Add New Category ---");
                    String name = ConsoleScanner.readStringRequired("Category Name: ", "Category name");
                    String desc = ConsoleScanner.readString("Description: ");

                    Category cat = new Category();
                    cat.setName(name);
                    cat.setDescription(desc);

                    categoryService.addCategory(cat);
                    System.out.println(">>> Success: Category created successfully!");
                } else if (choice == 2) {
                    Long id = (long) ConsoleScanner.readInt("Enter Category ID to update: ");
                    Category cat = categoryService.getCategoryById(id);
                    if (cat == null) {
                        System.out.println("Category not found.");
                        return;
                    }
                    System.out.println("\nUpdating Category details (Press enter to retain existing):");
                    String name = ConsoleScanner.readString("Name [" + cat.getName() + "]: ");
                    String desc = ConsoleScanner.readString("Description [" + cat.getDescription() + "]: ");
                    System.out.println("Active status: 1. Active / 2. Inactive");
                    boolean active = ConsoleScanner.readInt("Choice: ", 1, 2) == 1;

                    if (!name.isEmpty()) cat.setName(name);
                    if (!desc.isEmpty()) cat.setDescription(desc);
                    cat.setActive(active);

                    categoryService.updateCategory(cat);
                    System.out.println(">>> Success: Category details updated!");
                } else if (choice == 3) {
                    Long id = (long) ConsoleScanner.readInt("Enter Category ID to deactivate: ");
                    categoryService.deactivateCategory(id);
                    System.out.println(">>> Success: Category deactivated!");
                } else if (choice == 4) {
                    List<Category> categories = categoryService.getAllCategories();
                    System.out.println("\nAll Categories in Database:");
                    System.out.printf("%-5s | %-25s | %-10s | %-30s\n", "ID", "Name", "Active", "Description");
                    System.out.println("-----------------------------------------------------------------------------");
                    for (Category c : categories) {
                        System.out.printf("%-5d | %-25s | %-10b | %-30s\n", c.getId(), c.getName(), c.isActive(), c.getDescription());
                    }
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    // --- Stock Management ---
    private void manageInventory() {
        System.out.println("\n--- Manage Inventory (Stock Management) ---");
        try {
            Long prodId = (long) ConsoleScanner.readInt("Enter Product ID: ");
            int newQty = ConsoleScanner.readInt("Enter New Stock Quantity: ");
            productService.updateStock(prodId, newQty);
            System.out.println(">>> Success: Inventory updated successfully!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- Customer Views ---
    private void viewCustomers() {
        System.out.println("\n--- Registered Customers List ---");
        try {
            List<User> customers = userService.getAllCustomers();
            if (customers.isEmpty()) {
                System.out.println("No customers registered yet.");
                return;
            }
            System.out.printf("%-5s | %-25s | %-25s | %-15s | %-20s\n", "ID", "Full Name", "Email", "Phone", "Registration Date");
            System.out.println("------------------------------------------------------------------------------------------------------");
            for (User u : customers) {
                System.out.printf("%-5d | %-25s | %-25s | %-15s | %-20s\n", u.getId(), u.getFullName(), u.getEmail(), u.getPhone(), u.getCreatedAt());
            }
        } catch (Exception e) {
            System.out.println("Error loading customers: " + e.getMessage());
        }
    }

    // --- Order Management ---
    private void manageOrders() {
        while (true) {
            System.out.println("\n--- Manage Customer Orders ---");
            System.out.println("1. View All Orders");
            System.out.println("2. View Specific Order Details");
            System.out.println("3. Update Order Status");
            System.out.println("4. Back");
            int choice = ConsoleScanner.readInt("Enter choice (1-4): ", 1, 4);
            if (choice == 4) break;

            try {
                if (choice == 1) {
                    List<Order> orders = orderService.getAllOrders();
                    if (orders.isEmpty()) {
                        System.out.println("No orders exist.");
                        continue;
                    }
                    System.out.printf("%-10s | %-10s | %-20s | %-12s | %-12s | %-12s\n", "Order ID", "User ID", "Date", "Total", "Status", "Payment Status");
                    System.out.println("-------------------------------------------------------------------------------------------");
                    for (Order o : orders) {
                        System.out.printf("%-10d | %-10d | %-20s | $%-11.2f | %-12s | %-12s\n", o.getId(), o.getUserId(), o.getCreatedAt().toString(), o.getTotalAmount(), o.getStatus(), o.getPaymentStatus());
                    }
                } else if (choice == 2) {
                    Long id = (long) ConsoleScanner.readInt("Enter Order ID: ");
                    Order order = orderService.getOrderById(id);
                    if (order == null) {
                        System.out.println("Order not found.");
                        return;
                    }
                    System.out.println("\n--- Order Info ---");
                    System.out.println("Order ID:       " + order.getId());
                    System.out.println("Customer User ID: " + order.getUserId());
                    System.out.println("Order Date:     " + order.getCreatedAt());
                    System.out.println("Order Status:   " + order.getStatus());
                    System.out.println("Payment Method: " + order.getPaymentMethod());
                    System.out.println("Payment Status: " + order.getPaymentStatus());
                    System.out.println("Total Amount:   $" + order.getTotalAmount());

                    System.out.println("\nOrder Items Details:");
                    List<OrderItem> items = orderService.getOrderItems(id);
                    System.out.printf("%-25s | %-10s | %-12s | %-12s\n", "Product Snapshot", "Quantity", "Price", "Subtotal");
                    System.out.println("-----------------------------------------------------------------------------");
                    for (OrderItem item : items) {
                        System.out.printf("%-25s | %-10d | $%-11.2f | $%-11.2f\n", item.getProductNameSnapshot(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal());
                    }
                } else if (choice == 3) {
                    Long id = (long) ConsoleScanner.readInt("Enter Order ID: ");
                    System.out.println("\nSelect New Order Status:");
                    System.out.println("1. CONFIRMED");
                    System.out.println("2. PROCESSING");
                    System.out.println("3. SHIPPED");
                    System.out.println("4. DELIVERED");
                    System.out.println("5. CANCELLED");
                    int statusChoice = ConsoleScanner.readInt("Select Status (1-5): ", 1, 5);

                    OrderStatus newStatus = switch (statusChoice) {
                        case 1 -> OrderStatus.CONFIRMED;
                        case 2 -> OrderStatus.PROCESSING;
                        case 3 -> OrderStatus.SHIPPED;
                        case 4 -> OrderStatus.DELIVERED;
                        default -> OrderStatus.CANCELLED;
                    };

                    orderService.updateOrderStatus(id, newStatus);
                    System.out.println(">>> Success: Order status updated successfully!");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }
}
