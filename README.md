# ShopSphere Console E-Commerce Application

ShopSphere Console is a complete, professional, layered console-based E-Commerce application in Java. It is built using raw **JDBC** to connect to a **MySQL** database, adhering to strict object-oriented design and clean architecture principles.

This console application is designed as **Phase 1** of a larger project. The entire code structure (domain models, service layer, custom exceptions, and enums) is decoupled from the console UI, allowing an extremely easy future migration to a **Spring Boot REST API** web application.

---

## 1. Features & User Roles

The application fully implements the business logic for two distinct roles:

### Customer Features
- **Registration & Authentication:** Sign up with email validation, phone validation, and password strength checks. Passwords are securely hashed with BCrypt.
- **Product Catalog Browsing:** Search active products, filter by category, filter by price range, and sort by price (Low to High or High to Low).
- **Shopping Cart Management:** Add items to cart (automatic quantity merges and stock availability checks), update quantities, remove items, clear cart, and calculate subtotals.
- **Wishlist Management:** Save products for later, move products from wishlist to cart, and prevent duplicates.
- **Address Management:** Maintain multiple delivery addresses with default flags. Deleted addresses are soft-deleted to maintain older order histories.
- **Checkout Process:** Transaction-guaranteed order creation, atomic stock check-and-deduct, simulated payment processing (Cash on Delivery or Card Payment), and cart clearing.
- **Order Tracking:** View order histories, review snapshots of past item prices, and cancel eligible orders (restoring stock).
- **Reviews & Ratings:** Write and edit 1-5 star reviews with comments for products that have been purchased and delivered.

### Administrator Features
- **Dashboard Summary:** View sales analytics (total customers, active products, total orders, pending/delivered counts, and total completed sales revenue) alongside a low-stock alert feed (stock <= 5).
- **Product CRUD:** Add new products, update product details, deactivate/hide products, and list all catalog items.
- **Category CRUD:** Add new categories, update descriptions, and deactivate categories (which dynamically soft-hides all products inside them).
- **Inventory Management:** Update stock quantities directly.
- **Customer Directory:** Browse all registered customers.
- **Order Management:** View all customer orders, inspect items in detail, and advance order status (e.g. PROCESSING, SHIPPED, DELIVERED, CANCELLED).

---

## 2. Architecture & Design Patterns

The project follows a modular **layered architecture**:

1. **Presentation Layer (`com.shopsphere.controller`):** Console menus and inputs. Reads string lines using a safe parser utility, catches business exceptions, and outputs friendly alerts. Uses **no SQL** and **no direct database calls**.
2. **Business Logic Layer (`com.shopsphere.service`):** Contains the core business rules (validations, calculations, and transactional boundaries). It accepts standard objects and throws domain-specific custom exceptions. Decoupled from `System.in`/`System.out`.
3. **Data Access Object (DAO) Layer (`com.shopsphere.dao`):** Fine-grained JDBC CRUD operations. Uses `PreparedStatement` to prevent SQL injection and try-with-resources for resource cleanup.
4. **Domain Layer (`com.shopsphere.model` & `com.shopsphere.enums`):** Contains clean Java POJOs matching database tables and enums representing statuses.
5. **Config & Util Layer (`com.shopsphere.config` & `com.shopsphere.util`):** Holds properties configurations, password hashing, and validator tools.

### Transaction Management
Transactions are started at the **Service layer** using a custom `ThreadLocal`-based context manager (`DbConnectionManager`). This binds the transaction connection to the executing thread.
- Standard DAOs automatically route queries through the thread's active transaction connection if it exists, otherwise they open a standalone connection.
- If a checkout or cancellation fails midway, the connection is rolled back, guaranteeing database integrity.

---

## 3. Technology Stack

- **Java Version:** 21 (LTS)
- **Build Tool:** Maven
- **Database:** MySQL
- **Driver:** MySQL Connector J (8.3.0)
- **Cryptography:** jBCrypt (0.4)
- **Testing:** JUnit 5 (Jupiter) & Mockito

---

## 4. Package Structure

```
com.shopsphere
├── config
│   └── DbConnectionManager.java       # Database connections and ThreadLocal transactions
├── controller
│   ├── AuthController.java            # Registration and login flow
│   ├── CustomerController.java        # Customer portal options
│   └── AdminController.java           # Admin portal options
├── dao
│   ├── UserDAO.java
│   ├── CategoryDAO.java
│   ├── ProductDAO.java
│   └── ... (Interfaces)
│   └── impl
│       ├── UserDAOImpl.java
│       ├── CategoryDAOImpl.java
│       ├── ProductDAOImpl.java
│       └── ... (JDBC Implementations)
├── model
│   ├── User.java
│   ├── Product.java
│   ├── Category.java
│   └── ... (Domain POJOs)
├── service
│   ├── UserService.java
│   ├── ProductService.java
│   └── ... (Interfaces)
│   └── impl
│       ├── UserServiceImpl.java
│       ├── ProductServiceImpl.java
│       └── ... (Business Rules & Transactions)
├── util
│   ├── PasswordHasher.java            # BCrypt hashing
│   ├── InputValidator.java            # Email/Phone regex and Password complexity checks
│   └── ConsoleScanner.java            # Safe Scanner wrapper
├── exception
│   ├── ShopSphereException.java       # Base custom exception
│   ├── UserNotFoundException.java
│   ├── InsufficientStockException.java
│   └── ... (Domain Custom Exceptions)
├── enums
│   ├── UserRole.java
│   ├── OrderStatus.java
│   ├── PaymentStatus.java
│   └── PaymentMethod.java
└── ShopSphereApp.java                 # Main Program entry point
```

---

## 5. Getting Started & Running

### Prerequisites
1. Ensure **MySQL Server** is running locally.
2. Ensure you have **Java 21** installed (`java -version`).

### MySQL Database Setup
1. Log into your MySQL CLI:
   ```bash
   mysql -u <your_username> -p
   ```
2. Initialize the database schema (this creates the `shopsphere` database and tables):
   ```bash
   source schema.sql
   ```
3. Load the seed data (this sets up categories, products, and the default admin):
   ```bash
   source seed.sql
   ```

### MySQL Configuration
DB connection parameters are stored in `src/main/resources/db.properties`. Ensure the credentials match your local MySQL configuration:
```properties
db.url=jdbc:mysql://127.0.0.1:3306/shopsphere?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
db.username=myuser
db.password=StrongPassword123!
```

---

## 6. How to Build, Test, and Execute

The project includes a portable Maven directory (`apache-maven-3.9.6/`) for builds.

### Compile
```bash
./apache-maven-3.9.6/bin/mvn clean compile
```

### Run Tests
Runs both automated database integration checks and service layer Mockito tests:
```bash
./apache-maven-3.9.6/bin/mvn test
```

### Run Console Application
To launch the console E-Commerce portal:
```bash
./apache-maven-3.9.6/bin/mvn exec:java -Dexec.mainClass="com.shopsphere.ShopSphereApp"
```

---

## 7. Initial Seed Credentials

### Default Admin
- **Email:** `admin@shopsphere.com`
- **Password:** `Admin@123`

### Default Categories
- Electronics, Books, Fashion, Home & Kitchen.

---

## 8. Spring Boot Migration Plan

This project was built to enable a direct, seamless upgrade to **Spring Boot 3.x**. Here is how you can migrate it:

1. **Dependencies:** Replace the `pom.xml` configurations with `spring-boot-starter-web` and `spring-boot-starter-data-jpa`.
2. **Domain Layer:** Annotate the models (`User`, `Product`, `Category`, etc.) with JPA annotations (`@Entity`, `@Table`, `@Id`, `@GeneratedValue`, `@ManyToOne`, `@OneToMany`).
3. **Data Access (DAOs):**
   - Replace the `com.shopsphere.dao` interface-impl pair with Spring Data JPA repositories:
     ```java
     public interface UserRepository extends JpaRepository<User, Long> {
         Optional<User> findByEmail(String email);
     }
     ```
   - Delete all SQL query files under `com.shopsphere.dao.impl`! JPA will generate the queries automatically.
4. **Service Layer:**
   - Add `@Service` annotation to our `impl` classes.
   - Replace manual transaction boundaries (`DbConnectionManager.startTransaction()`, `commitTransaction()`, `rollbackTransaction()`) with standard Spring declarative transactions by adding **`@Transactional`** on the service methods.
   - Inject dependencies using standard constructor injection (supported automatically by Spring).
5. **Controller Layer:**
   - Discard the console controller menus.
   - Convert them into Spring REST Controllers using `@RestController` and `@RequestMapping`:
     ```java
     @RestController
     @RequestMapping("/api/products")
     public class ProductRestController {
         @Autowired
         private ProductService productService;
         
         @GetMapping
         public ResponseEntity<List<Product>> browseProducts(...) {
             return ResponseEntity.ok(productService.browseAndSearchProducts(...));
         }
     }
     ```
6. **Configuration:** Delete `db.properties` and define your database credentials inside `src/main/resources/application.properties` or `application.yml` using standard Spring properties (`spring.datasource.url`, etc.).
