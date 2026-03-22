package com.cognizant.app;

import com.cognizant.cart.*;
import com.cognizant.common.auth.*;
import com.cognizant.common.db.DBConnection;
import com.cognizant.common.event.EventBus;
import com.cognizant.common.event.EventType;
import com.cognizant.order.*;
import com.cognizant.payment.*;
import com.cognizant.product.*;
import com.cognizant.review.*;
import com.cognizant.shipping.*;

import java.sql.Connection;

/**
 * AppContext — Manual Dependency Injection Container
 *
 * WHY THIS EXISTS:
 *   In V1 there is no Spring. Someone must:
 *     1. Create every repository impl (passing the DB connection)
 *     2. Create every service impl (passing the repositories)
 *     3. Register EventBus subscribers
 *
 *   AppContext does all of this in one place, in the correct order.
 *   No other class creates instances — they all receive them via constructor.
 *
 * V2 MIGRATION:
 *   DELETE this entire file.
 *   Add @Repository to every *RepositoryImpl.
 *   Add @Service to every *ServiceImpl.
 *   Add @Autowired to constructors.
 *   Spring Boot scans and wires everything automatically.
 *   The EventBus subscribers become @EventListener methods.
 *   This is the ONLY file deleted during the V1 → V2 migration.
 *
 * WIRING ORDER (dependency graph — bottom up):
 *   DB Connection
 *     → All Repository Impls
 *       → All Service Impls
 *         → EventBus subscriptions
 *           → All Menus
 */
public class AppContext {

    // ── Services (exposed for MainMenu) ───────────────────────────────
    public final AuthService     authService;
    public final ProductService  productService;
    public final CartService     cartService;
    public final OrderService    orderService;
    public final PaymentService  paymentService;
    public final ShippingService shippingService;
    public final ReviewService   reviewService;

    // ── Menus (exposed for MainMenu) ──────────────────────────────────
    public final ProductMenu  productMenu;
    public final CartMenu     cartMenu;
    public final OrderMenu    orderMenu;
    public final PaymentMenu  paymentMenu;
    public final ShippingMenu shippingMenu;
    public final ReviewMenu   reviewMenu;

    /**
     * Builds the entire object graph.
     * Called once from Main.java at application startup.
     */
    public AppContext() {
        // ── Step 1: Get the single DB connection ──────────────────────
        Connection conn = DBConnection.getInstance().getConnection();

        // ── Step 2: Create all Repository Implementations ─────────────
        UserRepository       userRepository       = new UserRepositoryImpl(conn);
        ProductRepository    productRepository    = new ProductRepositoryImpl(conn);
        CartRepository       cartRepository       = new CartRepositoryImpl(conn);
        OrderRepository      orderRepository      = new OrderRepositoryImpl(conn);
        PaymentRepository    paymentRepository    = new PaymentRepositoryImpl(conn);
        ShipmentRepository   shipmentRepository   = new ShipmentRepositoryImpl(conn);
        ReviewRepository     reviewRepository     = new ReviewRepositoryImpl(conn);

        // ── Step 3: Create all Service Implementations ────────────────
        this.authService     = new AuthServiceImpl(userRepository);
        this.productService  = new ProductServiceImpl(productRepository);
        this.cartService     = new CartServiceImpl(cartRepository, productRepository);

        // OrderServiceImpl needs CartRepository and ProductRepository
        // to convert cart items into order items during checkout
        OrderServiceImpl orderServiceImpl = new OrderServiceImpl(
            orderRepository, cartRepository, productRepository);
        this.orderService = orderServiceImpl;

        this.paymentService  = new PaymentServiceImpl(paymentRepository, orderRepository);

        // ShippingServiceImpl needs OrderRepository to load order details
        // when it receives the ORDER_PLACED event
        ShippingServiceImpl shippingServiceImpl = new ShippingServiceImpl(
            shipmentRepository, orderRepository);
        this.shippingService = shippingServiceImpl;

        this.reviewService   = new ReviewServiceImpl(reviewRepository, orderRepository);

        // ── Step 4: Register EventBus Subscribers ─────────────────────
        // ORDER_PLACED  → ShippingServiceImpl creates a Shipment record
        EventBus.getInstance().subscribe(EventType.ORDER_PLACED,  shippingServiceImpl);

        // PAYMENT_DONE  → OrderServiceImpl updates order status to CONFIRMED
        EventBus.getInstance().subscribe(EventType.PAYMENT_DONE,  orderServiceImpl);

        // ── Step 5: Create all CLI Menus ──────────────────────────────
        this.productMenu  = new ProductMenu(productService, reviewService);
        this.cartMenu     = new CartMenu(cartService);
        this.orderMenu    = new OrderMenu(orderService);
        this.paymentMenu  = new PaymentMenu(paymentService);
        this.shippingMenu = new ShippingMenu(shippingService);
        this.reviewMenu   = new ReviewMenu(reviewService);

        System.out.println("[AppContext] All services and repositories initialized.");
        System.out.println("[AppContext] EventBus listeners registered.");
    }
}
