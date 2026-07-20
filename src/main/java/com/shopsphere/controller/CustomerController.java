package com.shopsphere.controller;

import com.shopsphere.enums.OrderStatus;
import com.shopsphere.enums.PaymentMethod;
import com.shopsphere.model.*;
import com.shopsphere.service.*;
import com.shopsphere.util.ConsoleScanner;

import java.math.BigDecimal;
import java.util.List;

public class CustomerController {

    private final ProductService productService;
    private final CategoryService categoryService;
    private final CartService cartService;
    private final WishlistService wishlistService;
    private final AddressService addressService;
    private final OrderService orderService;
    private final ReviewService reviewService;
    private final UserService userService;

    private User customer;

    public CustomerController(ProductService productService, CategoryService categoryService, CartService cartService, WishlistService wishlistService, AddressService addressService, OrderService orderService, ReviewService reviewService, UserService userService) {
        this.productService = productService;
        this.categoryService = categoryService;
        this.cartService = cartService;
        this.wishlistService = wishlistService;
        this.addressService = addressService;
        this.orderService = orderService;
        this.reviewService = reviewService;
        this.userService = userService;
    }

    public void start(User customer) {
        this.customer = customer;
        while (true) {
            System.out.println("\n==================================");
            System.out.println("          CUSTOMER MENU           ");
            System.out.println("==================================");
            System.out.println("1. Browse Products");
            System.out.println("2. Search Products");
            System.out.println("3. View Cart");
            System.out.println("4. View Wishlist");
            System.out.println("5. Manage Addresses");
            System.out.println("6. Checkout");
            System.out.println("7. My Orders");
            System.out.println("8. My Reviews");
            System.out.println("9. My Profile");
            System.out.println("10. Logout");
            System.out.println("==================================");

            int choice = ConsoleScanner.readInt("Select an option (1-10): ", 1, 10);
            if (choice == 10) {
                System.out.println("Logging out... Goodbye, " + customer.getFullName() + "!");
                break;
            }
            handleChoice(choice);
        }
    }

    private void handleChoice(int choice) {
        switch (choice) {
            case 1 -> browseProducts();
            case 2 -> searchProducts();
            case 3 -> viewCart();
            case 4 -> viewWishlist();
            case 5 -> manageAddresses();
            case 6 -> checkout();
            case 7 -> myOrders();
            case 8 -> writeProductReview();
            case 9 -> manageProfile();
        }
    }

    // --- Product Catalog Methods ---
    private void browseProducts() {
        System.out.println("\n--- Browse Products ---");
        System.out.println("Do you want to apply filters? (1. Yes / 2. No)");
        int filterChoice = ConsoleScanner.readInt("Enter choice: ", 1, 2);

        Long categoryId = null;
        BigDecimal minPrice = null;
        BigDecimal maxPrice = null;
        String sortBy = "price";
        String sortOrder = "ASC";

        if (filterChoice == 1) {
            // Category Filter
            List<Category> activeCategories = categoryService.getAllActiveCategories();
            System.out.println("\nActive Categories:");
            for (Category c : activeCategories) {
                System.out.println(c.getId() + ". " + c.getName());
            }
            System.out.println("0. No category filter");
            int catId = ConsoleScanner.readInt("Select category ID: ");
            if (catId != 0) {
                categoryId = (long) catId;
            }

            // Price range filter
            minPrice = ConsoleScanner.readBigDecimalOptional("Enter minimum price (or press enter for no min): ", null);
            maxPrice = ConsoleScanner.readBigDecimalOptional("Enter maximum price (or press enter for no max): ", null);

            // Sorting
            System.out.println("Sort by price: (1. Low to High / 2. High to Low / 3. Default)");
            int sortChoice = ConsoleScanner.readInt("Enter sorting choice: ", 1, 3);
            if (sortChoice == 1) {
                sortBy = "price";
                sortOrder = "ASC";
            } else if (sortChoice == 2) {
                sortBy = "price";
                sortOrder = "DESC";
            }
        }

        List<Product> products = productService.browseAndSearchProducts(null, categoryId, minPrice, maxPrice, sortBy, sortOrder, true);
        displayProducts(products);
    }

    private void searchProducts() {
        System.out.println("\n--- Search Products ---");
        String name = ConsoleScanner.readStringRequired("Enter product name to search: ", "Product name");
        List<Product> products = productService.browseAndSearchProducts(name, null, null, null, "price", "ASC", true);
        displayProducts(products);
    }

    private void displayProducts(List<Product> products) {
        if (products.isEmpty()) {
            System.out.println("No products found.");
            return;
        }

        System.out.println("\nAvailable Products:");
        System.out.printf("%-5s | %-25s | %-15s | %-10s | %-30s\n", "ID", "Name", "Price", "Stock", "Description");
        System.out.println("------------------------------------------------------------------------------------------------------");
        for (Product p : products) {
            System.out.printf("%-5d | %-25s | $%-14.2f | %-10d | %-30s\n", p.getId(), p.getName(), p.getPrice(), p.getStockQuantity(), p.getDescription());
        }

        System.out.println("\nOptions: 1. View Product Details / 2. Back");
        int option = ConsoleScanner.readInt("Choose option: ", 1, 2);
        if (option == 1) {
            Long prodId = (long) ConsoleScanner.readInt("Enter Product ID: ");
            viewProductDetails(prodId);
        }
    }

    private void viewProductDetails(Long productId) {
        try {
            Product product = productService.getProductById(productId);
            if (product == null || !product.isActive()) {
                System.out.println("Product not available.");
                return;
            }
            System.out.println("\n--- Product Details ---");
            System.out.println("ID:          " + product.getId());
            System.out.println("Name:        " + product.getName());
            System.out.println("Description: " + product.getDescription());
            System.out.println("Price:       $" + product.getPrice());
            System.out.println("Stock status: " + (product.getStockQuantity() > 0 ? "In Stock (" + product.getStockQuantity() + ")" : "Out of Stock"));

            // Load reviews
            List<Review> reviews = reviewService.getReviewsByProduct(productId);
            if (!reviews.isEmpty()) {
                System.out.println("\nReviews:");
                for (Review r : reviews) {
                    System.out.println("- Rating: " + r.getRating() + "/5 | Comment: " + r.getComment());
                }
            } else {
                System.out.println("\nNo reviews yet for this product.");
            }

            System.out.println("\nOptions: 1. Add to Cart / 2. Add to Wishlist / 3. Back");
            int choice = ConsoleScanner.readInt("Choose option: ", 1, 3);
            if (choice == 1) {
                int quantity = ConsoleScanner.readInt("Enter quantity: ");
                cartService.addProductToCart(customer.getId(), product.getId(), quantity);
                System.out.println(">>> Success: Added to cart!");
            } else if (choice == 2) {
                wishlistService.addProductToWishlist(customer.getId(), product.getId());
                System.out.println(">>> Success: Added to wishlist!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- Cart Methods ---
    private void viewCart() {
        System.out.println("\n--- Shopping Cart ---");
        try {
            List<CartItem> items = cartService.getCartItems(customer.getId());
            if (items.isEmpty()) {
                System.out.println("Your cart is empty.");
                return;
            }

            System.out.printf("%-10s | %-25s | %-12s | %-10s | %-12s\n", "Item ID", "Product", "Unit Price", "Quantity", "Subtotal");
            System.out.println("-----------------------------------------------------------------------------");
            BigDecimal total = BigDecimal.ZERO;
            for (CartItem item : items) {
                Product p = productService.getProductById(item.getProductId());
                BigDecimal sub = p.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                total = total.add(sub);
                System.out.printf("%-10d | %-25s | $%-11.2f | %-10d | $%-11.2f\n", item.getId(), p.getName(), p.getPrice(), item.getQuantity(), sub);
            }
            System.out.println("-----------------------------------------------------------------------------");
            System.out.printf("Total Cart Value: $%-11.2f\n", total);

            System.out.println("\nOptions: 1. Update Quantity / 2. Remove Product / 3. Clear Cart / 4. Checkout / 5. Back");
            int opt = ConsoleScanner.readInt("Choose option: ", 1, 5);
            if (opt == 1) {
                Long itemId = (long) ConsoleScanner.readInt("Enter Cart Item ID: ");
                int qty = ConsoleScanner.readInt("Enter new quantity (0 to remove): ");
                cartService.updateCartItemQuantity(customer.getId(), itemId, qty);
                System.out.println(">>> Success: Cart updated!");
            } else if (opt == 2) {
                Long itemId = (long) ConsoleScanner.readInt("Enter Cart Item ID: ");
                cartService.removeProductFromCart(customer.getId(), itemId);
                System.out.println(">>> Success: Product removed from cart!");
            } else if (opt == 3) {
                cartService.clearCart(customer.getId());
                System.out.println(">>> Success: Cart cleared!");
            } else if (opt == 4) {
                checkout();
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- Wishlist Methods ---
    private void viewWishlist() {
        System.out.println("\n--- Wishlist ---");
        try {
            List<Wishlist> wishlist = wishlistService.getWishlist(customer.getId());
            if (wishlist.isEmpty()) {
                System.out.println("Your wishlist is empty.");
                return;
            }

            for (Wishlist w : wishlist) {
                Product p = productService.getProductById(w.getProductId());
                System.out.println("- Product ID: " + p.getId() + " | Name: " + p.getName() + " | Price: $" + p.getPrice());
            }

            System.out.println("\nOptions: 1. Add Wishlist Product to Cart / 2. Remove Product / 3. Back");
            int opt = ConsoleScanner.readInt("Choose option: ", 1, 3);
            if (opt == 1) {
                Long prodId = (long) ConsoleScanner.readInt("Enter Product ID: ");
                int qty = ConsoleScanner.readInt("Enter quantity: ");
                cartService.addProductToCart(customer.getId(), prodId, qty);
                wishlistService.removeProductFromWishlist(customer.getId(), prodId);
                System.out.println(">>> Success: Product moved to cart!");
            } else if (opt == 2) {
                Long prodId = (long) ConsoleScanner.readInt("Enter Product ID: ");
                wishlistService.removeProductFromWishlist(customer.getId(), prodId);
                System.out.println(">>> Success: Product removed from wishlist!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- Address Management ---
    private void manageAddresses() {
        while (true) {
            System.out.println("\n--- Manage Delivery Addresses ---");
            List<Address> addresses = addressService.getUserAddresses(customer.getId());
            if (addresses.isEmpty()) {
                System.out.println("No addresses saved.");
            } else {
                for (Address addr : addresses) {
                    System.out.println(addr.getId() + ". [" + (addr.isDefault() ? "DEFAULT" : "SAVED") + "] " +
                            addr.getFullName() + ", " + addr.getAddressLine() + ", " + addr.getCity() + ", " +
                            addr.getState() + " - " + addr.getPostalCode() + ", " + addr.getCountry() + " (Phone: " + addr.getPhone() + ")");
                }
            }

            System.out.println("\nOptions: 1. Add Address / 2. Update Address / 3. Delete Address / 4. Set Default Address / 5. Back");
            int choice = ConsoleScanner.readInt("Choose option: ", 1, 5);
            if (choice == 5) break;

            handleAddressChoice(choice);
        }
    }

    private void handleAddressChoice(int choice) {
        try {
            if (choice == 1) {
                System.out.println("\n--- Add New Address ---");
                String name = ConsoleScanner.readStringRequired("Full Name: ", "Full Name");
                String phone = ConsoleScanner.readStringRequired("Phone Number: ", "Phone Number");
                String line = ConsoleScanner.readStringRequired("Address Line: ", "Address Line");
                String city = ConsoleScanner.readStringRequired("City: ", "City");
                String state = ConsoleScanner.readStringRequired("State: ", "State");
                String zip = ConsoleScanner.readStringRequired("Postal Code: ", "Postal Code");
                String country = ConsoleScanner.readStringRequired("Country: ", "Country");
                System.out.println("Set as default? (1. Yes / 2. No)");
                boolean isDefault = ConsoleScanner.readInt("Choice: ", 1, 2) == 1;

                Address addr = new Address();
                addr.setUserId(customer.getId());
                addr.setFullName(name);
                addr.setPhone(phone);
                addr.setAddressLine(line);
                addr.setCity(city);
                addr.setState(state);
                addr.setPostalCode(zip);
                addr.setCountry(country);
                addr.setDefault(isDefault);

                addressService.addAddress(addr);
                System.out.println(">>> Success: Address added!");
            } else if (choice == 2) {
                Long addrId = (long) ConsoleScanner.readInt("Enter Address ID to update: ");
                Address addr = addressService.getAddressById(addrId);
                if (addr == null || !addr.getUserId().equals(customer.getId())) {
                    System.out.println("Address not found.");
                    return;
                }
                System.out.println("\nUpdating Address (Press enter to keep current value):");
                String name = ConsoleScanner.readString("Full Name [" + addr.getFullName() + "]: ");
                String phone = ConsoleScanner.readString("Phone [" + addr.getPhone() + "]: ");
                String line = ConsoleScanner.readString("Address Line [" + addr.getAddressLine() + "]: ");
                String city = ConsoleScanner.readString("City [" + addr.getCity() + "]: ");
                String state = ConsoleScanner.readString("State [" + addr.getState() + "]: ");
                String zip = ConsoleScanner.readString("Postal Code [" + addr.getPostalCode() + "]: ");
                String country = ConsoleScanner.readString("Country [" + addr.getCountry() + "]: ");

                if (!name.isEmpty()) addr.setFullName(name);
                if (!phone.isEmpty()) addr.setPhone(phone);
                if (!line.isEmpty()) addr.setAddressLine(line);
                if (!city.isEmpty()) addr.setCity(city);
                if (!state.isEmpty()) addr.setState(state);
                if (!zip.isEmpty()) addr.setPostalCode(zip);
                if (!country.isEmpty()) addr.setCountry(country);

                addressService.updateAddress(addr);
                System.out.println(">>> Success: Address updated!");
            } else if (choice == 3) {
                Long addrId = (long) ConsoleScanner.readInt("Enter Address ID to delete: ");
                addressService.deleteAddress(customer.getId(), addrId);
                System.out.println(">>> Success: Address deleted!");
            } else if (choice == 4) {
                Long addrId = (long) ConsoleScanner.readInt("Enter Address ID to set as default: ");
                addressService.setDefaultAddress(customer.getId(), addrId);
                System.out.println(">>> Success: Default address updated!");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- Checkout Methods ---
    private void checkout() {
        System.out.println("\n==================================");
        System.out.println("            CHECKOUT              ");
        System.out.println("==================================");
        try {
            List<CartItem> items = cartService.getCartItems(customer.getId());
            if (items.isEmpty()) {
                System.out.println("Your cart is empty. Cannot checkout.");
                return;
            }

            // 1. Choose delivery address
            List<Address> addresses = addressService.getUserAddresses(customer.getId());
            if (addresses.isEmpty()) {
                System.out.println("You must add a delivery address first.");
                return;
            }
            System.out.println("\nSelect Delivery Address:");
            for (Address a : addresses) {
                System.out.println(a.getId() + ". " + a.getFullName() + ", " + a.getAddressLine() + ", " + a.getCity());
            }
            Long addressId = (long) ConsoleScanner.readInt("Enter Address ID: ");

            // Check if address is valid
            Address selectedAddress = addressService.getAddressById(addressId);
            if (selectedAddress == null || !selectedAddress.getUserId().equals(customer.getId())) {
                System.out.println("Invalid address selection.");
                return;
            }

            // 2. Select payment method
            System.out.println("\nSelect Payment Method:");
            System.out.println("1. Cash on Delivery (COD)");
            System.out.println("2. Simulated Card Payment");
            int payChoice = ConsoleScanner.readInt("Enter choice (1-2): ", 1, 2);
            PaymentMethod method = (payChoice == 1) ? PaymentMethod.COD : PaymentMethod.CARD;

            if (method == PaymentMethod.CARD) {
                System.out.println("\n[Simulated Payment Gateway]");
                ConsoleScanner.readStringRequired("Enter Card Number (16-digits): ", "Card Number");
                ConsoleScanner.readStringRequired("Enter Expiry Date (MM/YY): ", "Expiry Date");
                ConsoleScanner.readStringRequired("Enter CVV (3-digits): ", "CVV");
                System.out.println("Processing simulated payment... Approved!");
            }

            // Calculate Order Total from database directly (recaculated)
            BigDecimal total = cartService.calculateCartSubtotal(customer.getId());
            System.out.println("\n===========================");
            System.out.printf("Total Amount due: $%-11.2f\n", total);
            System.out.println("Payment Method:   " + method);
            System.out.println("===========================");

            System.out.println("Place order? (1. Yes / 2. No)");
            int placeChoice = ConsoleScanner.readInt("Confirm order choice: ", 1, 2);
            if (placeChoice == 1) {
                Order order = orderService.placeOrder(customer.getId(), addressId, method);
                System.out.println("\n>>> SUCCESS: Order placed successfully!");
                System.out.println("Order Reference ID: " + order.getId());
                System.out.println("Order Status:       " + order.getStatus());
                System.out.println("Payment Status:     " + order.getPaymentStatus());
            } else {
                System.out.println("Order cancelled/aborted.");
            }
        } catch (Exception e) {
            System.out.println("\n>>> Error during checkout: " + e.getMessage());
        }
    }

    // --- Order History ---
    private void myOrders() {
        System.out.println("\n--- Order History ---");
        try {
            List<Order> orders = orderService.getCustomerOrderHistory(customer.getId());
            if (orders.isEmpty()) {
                System.out.println("You have not placed any orders yet.");
                return;
            }

            System.out.printf("%-10s | %-20s | %-12s | %-12s | %-12s\n", "Order ID", "Date", "Total", "Status", "Payment");
            System.out.println("-----------------------------------------------------------------------------");
            for (Order o : orders) {
                System.out.printf("%-10d | %-20s | $%-11.2f | %-12s | %-12s\n", o.getId(), o.getCreatedAt().toString(), o.getTotalAmount(), o.getStatus(), o.getPaymentStatus());
            }

            System.out.println("\nOptions: 1. View Order Details / 2. Cancel Order / 3. Back");
            int choice = ConsoleScanner.readInt("Choose option: ", 1, 3);
            if (choice == 1) {
                Long orderId = (long) ConsoleScanner.readInt("Enter Order ID: ");
                viewOrderDetails(orderId);
            } else if (choice == 2) {
                Long orderId = (long) ConsoleScanner.readInt("Enter Order ID to cancel: ");
                orderService.cancelOrder(customer.getId(), orderId);
                System.out.println(">>> Success: Order cancelled! Restored inventory stock.");
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void viewOrderDetails(Long orderId) {
        try {
            Order order = orderService.getOrderById(orderId);
            if (order == null || !order.getUserId().equals(customer.getId())) {
                System.out.println("Order not found.");
                return;
            }

            System.out.println("\n--- Order Details ---");
            System.out.println("Order ID:       " + order.getId());
            System.out.println("Order Date:     " + order.getCreatedAt());
            System.out.println("Order Status:   " + order.getStatus());
            System.out.println("Payment Method: " + order.getPaymentMethod());
            System.out.println("Payment Status: " + order.getPaymentStatus());
            System.out.println("Total Price:    $" + order.getTotalAmount());

            System.out.println("\nItems Ordered:");
            List<OrderItem> items = orderService.getOrderItems(orderId);
            System.out.printf("%-25s | %-10s | %-12s | %-12s\n", "Product Name (Snapshot)", "Quantity", "Unit Price", "Subtotal");
            System.out.println("-----------------------------------------------------------------------------");
            for (OrderItem item : items) {
                System.out.printf("%-25s | %-10d | $%-11.2f | $%-11.2f\n", item.getProductNameSnapshot(), item.getQuantity(), item.getUnitPrice(), item.getSubtotal());
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- Reviews ---
    private void writeProductReview() {
        System.out.println("\n--- Write Product Review ---");
        try {
            int prodId = ConsoleScanner.readInt("Enter Product ID you purchased: ");
            int rating = ConsoleScanner.readInt("Enter Rating (1 to 5): ", 1, 5);
            String comment = ConsoleScanner.readString("Enter Review Comment (Optional): ");

            Review review = new Review();
            review.setUserId(customer.getId());
            review.setProductId((long) prodId);
            review.setRating(rating);
            review.setComment(comment);

            reviewService.addOrUpdateReview(review);
            System.out.println(">>> Success: Product review saved!");
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    // --- Profile Management ---
    private void manageProfile() {
        while (true) {
            // Reload user
            customer = userService.findById(customer.getId());
            System.out.println("\n--- My Profile ---");
            System.out.println("Name:  " + customer.getFullName());
            System.out.println("Email: " + customer.getEmail());
            System.out.println("Phone: " + customer.getPhone());
            System.out.println("Role:  " + customer.getRole());

            System.out.println("\nOptions: 1. Update Profile / 2. Change Password / 3. Back");
            int choice = ConsoleScanner.readInt("Choose option: ", 1, 3);
            if (choice == 3) break;

            if (choice == 1) {
                System.out.println("\nUpdate Profile (Press enter to keep current values):");
                String name = ConsoleScanner.readString("Full Name [" + customer.getFullName() + "]: ");
                String phone = ConsoleScanner.readString("Phone [" + customer.getPhone() + "]: ");

                User updated = new User();
                updated.setId(customer.getId());
                updated.setFullName(name.isEmpty() ? customer.getFullName() : name);
                updated.setPhone(phone.isEmpty() ? customer.getPhone() : phone);

                userService.updateProfile(updated);
                System.out.println(">>> Success: Profile updated!");
            } else if (choice == 2) {
                String oldPass = ConsoleScanner.readStringRequired("Enter current password: ", "Current password");
                String newPass = ConsoleScanner.readStringRequired("Enter new password: ", "New password");
                try {
                    userService.changePassword(customer.getId(), oldPass, newPass);
                    System.out.println(">>> Success: Password updated successfully!");
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }
        }
    }
}
