package com.cognizant.product;

import com.cognizant.common.db.DBConnection;
import org.junit.jupiter.api.*;

import java.math.BigDecimal;
import java.sql.Connection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ProductRepositoryImplTest — Integration tests for ProductRepositoryImpl
 *
 * TYPE: Integration test — connects to real MySQL database.
 *
 * REQUIREMENT: MySQL must be running with online_shopping_db schema loaded.
 * Run sql/01_schema.sql and sql/02_seed_data.sql before running these tests.
 *
 * HOW TO RUN:
 *   mvn test -Dtest=ProductRepositoryImplTest
 *   Or run directly from IntelliJ.
 */
@DisplayName("ProductRepositoryImpl Integration Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ProductRepositoryImplTest {

    private static ProductRepository productRepository;
    private static Connection         connection;
    private static Long               testCategoryId;
    private static Long               testProductId;

    @BeforeAll
    static void setUpAll() {
        connection        = DBConnection.getInstance().getConnection();
        productRepository = new ProductRepositoryImpl(connection);

        // Create a test category
        Category cat = new Category.Builder()
                .name("Test Category " + System.currentTimeMillis())
                .description("Integration test category")
                .build();
        Category saved = productRepository.saveCategory(cat);
        testCategoryId = saved.getId();
    }

    @AfterAll
    static void tearDownAll() {
        // Cleanup is left to the developer to avoid affecting shared DB
        // In CI/CD, use a dedicated test database or H2 in-memory
    }

    @Test
    @org.junit.jupiter.api.Order(1)
    @DisplayName("save() — creates a new product and returns with generated ID")
    void testSaveProduct() {
        Product product = new Product.Builder()
                .categoryId(testCategoryId)
                .name("Test Product " + System.currentTimeMillis())
                .description("Integration test product")
                .price(BigDecimal.valueOf(999.99))
                .stockQty(50)
                .build();

        Product saved = productRepository.save(product);

        assertNotNull(saved);
        assertNotNull(saved.getId());
        assertTrue(saved.getId() > 0);
        assertEquals(product.getName(), saved.getName());
        assertEquals(0, product.getPrice().compareTo(saved.getPrice()));

        testProductId = saved.getId();
    }

    @Test
    @org.junit.jupiter.api.Order(2)
    @DisplayName("findById() — returns product by ID")
    void testFindById() {
        assertNotNull(testProductId, "testSaveProduct must run first");

        Optional<Product> result = productRepository.findById(testProductId);

        assertTrue(result.isPresent());
        assertEquals(testProductId, result.get().getId());
    }

    @Test
    @org.junit.jupiter.api.Order(3)
    @DisplayName("findAll() — returns non-empty list")
    void testFindAll() {
        List<Product> products = productRepository.findAll();
        assertNotNull(products);
        assertFalse(products.isEmpty(), "Should return at least the seeded products");
    }

    @Test
    @org.junit.jupiter.api.Order(4)
    @DisplayName("findByCategory() — returns products for given category")
    void testFindByCategory() {
        List<Product> products = productRepository.findByCategory(testCategoryId);
        assertNotNull(products);
        assertFalse(products.isEmpty());
        products.forEach(p ->
            assertEquals(testCategoryId, p.getCategoryId()));
    }

    @Test
    @org.junit.jupiter.api.Order(5)
    @DisplayName("searchByName() — returns products matching keyword")
    void testSearchByName() {
        List<Product> results = productRepository.searchByName("Test Product");
        assertNotNull(results);
        assertFalse(results.isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(6)
    @DisplayName("updateStock() — correctly updates stock quantity")
    void testUpdateStock() {
        assertNotNull(testProductId);
        productRepository.updateStock(testProductId, 25);
        Optional<Product> updated = productRepository.findById(testProductId);
        assertTrue(updated.isPresent());
        assertEquals(25, updated.get().getStockQty());
    }

    @Test
    @org.junit.jupiter.api.Order(7)
    @DisplayName("findAllCategories() — returns non-empty list")
    void testFindAllCategories() {
        List<Category> categories = productRepository.findAllCategories();
        assertNotNull(categories);
        assertFalse(categories.isEmpty());
    }

    @Test
    @org.junit.jupiter.api.Order(8)
    @DisplayName("deleteById() — soft deletes product (is_active=false)")
    void testDeleteById() {
        assertNotNull(testProductId);
        productRepository.deleteById(testProductId);
        Optional<Product> deleted = productRepository.findById(testProductId);
        assertTrue(deleted.isEmpty(),
            "Soft-deleted product should not appear in findById");
    }
}
