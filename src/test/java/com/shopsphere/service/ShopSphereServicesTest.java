package com.shopsphere.service;

import com.shopsphere.dao.*;
import com.shopsphere.enums.*;
import com.shopsphere.exception.*;
import com.shopsphere.model.*;
import com.shopsphere.service.impl.*;
import com.shopsphere.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class ShopSphereServicesTest {

    private UserService userService;
    private CartService cartService;
    private OrderService orderService;
    private ReviewService reviewService;

    @Mock private UserDAO userDAO;
    @Mock private CartDAO cartDAO;
    @Mock private CartItemDAO cartItemDAO;
    @Mock private ProductDAO productDAO;
    @Mock private AddressDAO addressDAO;
    @Mock private OrderDAO orderDAO;
    @Mock private OrderItemDAO orderItemDAO;
    @Mock private ReviewDAO reviewDAO;

    @BeforeEach
    public void setUp() {
        MockitoAnnotations.openMocks(this);
        userService = new UserServiceImpl(userDAO, cartDAO);
        cartService = new CartServiceImpl(cartDAO, cartItemDAO, productDAO);
        orderService = new OrderServiceImpl(orderDAO, orderItemDAO, cartDAO, cartItemDAO, productDAO, addressDAO);
        reviewService = new ReviewServiceImpl(reviewDAO);
    }

    // Test 1: User registration validation - Weak Password
    @Test
    public void testRegistrationWeakPassword() {
        User user = new User();
        user.setFullName("John Doe");
        user.setEmail("john@example.com");
        user.setPhone("1234567890");

        assertThrows(ShopSphereException.class, () -> {
            userService.register(user, "weak"); // no uppercase/digit/special
        }, "Should throw exception due to weak password");
    }

    // Test 2: User registration validation - Invalid Email
    @Test
    public void testRegistrationInvalidEmail() {
        User user = new User();
        user.setFullName("John Doe");
        user.setEmail("john_at_example.com");
        user.setPhone("1234567890");

        assertThrows(ShopSphereException.class, () -> {
            userService.register(user, "StrongPass123!");
        }, "Should throw exception due to invalid email");
    }

    // Test 3: Login verification
    @Test
    public void testLoginSuccess() throws SQLException {
        User existing = new User();
        existing.setEmail("john@example.com");
        existing.setPasswordHash(PasswordHasher.hash("StrongPass123!"));
        existing.setFullName("John Doe");

        when(userDAO.findByEmail("john@example.com")).thenReturn(existing);

        User loggedIn = userService.login("john@example.com", "StrongPass123!");
        assertNotNull(loggedIn);
        assertEquals("John Doe", loggedIn.getFullName());
    }

    @Test
    public void testLoginFailure() throws SQLException {
        User existing = new User();
        existing.setEmail("john@example.com");
        existing.setPasswordHash(PasswordHasher.hash("StrongPass123!"));

        when(userDAO.findByEmail("john@example.com")).thenReturn(existing);

        assertThrows(InvalidCredentialsException.class, () -> {
            userService.login("john@example.com", "WrongPass123!");
        });
    }

    // Test 4: Cart quantity validation vs Product stock
    @Test
    public void testCartStockValidation() throws SQLException {
        Product p = new Product();
        p.setId(1L);
        p.setName("Smartphone");
        p.setStockQuantity(5);
        p.setActive(true);
        p.setPrice(BigDecimal.valueOf(500.00));

        when(productDAO.findById(1L)).thenReturn(p);

        Cart c = new Cart();
        c.setId(10L);
        when(cartDAO.findByUserId(100L)).thenReturn(c);
        when(cartItemDAO.findByCartAndProduct(10L, 1L)).thenReturn(null);

        // Try adding more than stock
        assertThrows(InsufficientStockException.class, () -> {
            cartService.addProductToCart(100L, 1L, 10);
        });
    }

    // Test 5: Checkout Order Placement
    @Test
    public void testCheckoutFlow() throws SQLException {
        Cart cart = new Cart();
        cart.setId(10L);
        when(cartDAO.findByUserId(100L)).thenReturn(cart);

        List<CartItem> cartItems = new ArrayList<>();
        cartItems.add(new CartItem(1L, 10L, 1L, 2)); // quantity 2
        when(cartItemDAO.findByCartId(10L)).thenReturn(cartItems);

        Product p = new Product();
        p.setId(1L);
        p.setName("Smartphone");
        p.setPrice(BigDecimal.valueOf(500.00));
        p.setStockQuantity(10);
        p.setActive(true);
        when(productDAO.findById(1L)).thenReturn(p);

        Address addr = new Address();
        addr.setId(50L);
        addr.setUserId(100L);
        addr.setActive(true);
        when(addressDAO.findById(50L)).thenReturn(addr);

        when(productDAO.updateStockAtomic(1L, 2)).thenReturn(true);

        Order savedOrder = new Order();
        savedOrder.setId(1000L);
        savedOrder.setUserId(100L);
        savedOrder.setStatus(OrderStatus.CONFIRMED);
        savedOrder.setPaymentStatus(PaymentStatus.PAID);
        savedOrder.setTotalAmount(BigDecimal.valueOf(1000.00));
        when(orderDAO.create(any(Order.class))).thenReturn(savedOrder);

        Order placed = orderService.placeOrder(100L, 50L, PaymentMethod.CARD);
        assertNotNull(placed);
        assertEquals(BigDecimal.valueOf(1000.00), placed.getTotalAmount());
        assertEquals(OrderStatus.CONFIRMED, placed.getStatus());
        assertEquals(PaymentStatus.PAID, placed.getPaymentStatus());
    }

    // Test 6: Order cancellation stock restoration
    @Test
    public void testOrderCancellationRules() throws SQLException {
        Order order = new Order();
        order.setId(1000L);
        order.setUserId(100L);
        order.setStatus(OrderStatus.CONFIRMED);
        order.setPaymentStatus(PaymentStatus.PAID);
        order.setTotalAmount(BigDecimal.valueOf(1000.00));

        when(orderDAO.findById(1000L)).thenReturn(order);

        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(1L, 1000L, 1L, "Smartphone", 2, BigDecimal.valueOf(500.00), BigDecimal.valueOf(1000.00)));
        when(orderItemDAO.findByOrderId(1000L)).thenReturn(items);

        when(orderDAO.update(any(Order.class))).thenReturn(true);

        boolean cancelled = orderService.cancelOrder(100L, 1000L);
        assertTrue(cancelled);
        verify(productDAO, times(1)).restoreStock(1L, 2);
    }

    // Test 7: Review eligibility
    @Test
    public void testReviewEligibility() throws SQLException {
        Review review = new Review();
        review.setUserId(100L);
        review.setProductId(1L);
        review.setRating(5);
        review.setComment("Excellent!");

        // If user hasn't purchased product, should fail
        when(reviewDAO.hasPurchasedProduct(100L, 1L)).thenReturn(false);

        assertThrows(ShopSphereException.class, () -> {
            reviewService.addOrUpdateReview(review);
        });
    }
}
