package com.cognizant.product;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.auth.User;
import com.cognizant.common.exception.ValidationException;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * ProductServiceImplTest — Unit tests for ProductServiceImpl
 *
 * Tests: add/update/delete product, role check, validation rules
 * Uses Mockito to mock ProductRepository — no DB needed
 */
@DisplayName("ProductServiceImpl Tests")
class ProductServiceImplTest {

    @Mock
    private ProductRepository productRepository;

    private ProductService productService;
    private AutoCloseable  mocks;

    private static final User ADMIN_USER = new User.Builder()
            .id(1L).name("Admin").email("admin@test.com")
            .passwordHash("hash").role(Role.ADMIN).build();

    private static final User REGULAR_USER = new User.Builder()
            .id(2L).name("User").email("user@test.com")
            .passwordHash("hash").role(Role.USER).build();

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        productService = new ProductServiceImpl(productRepository);
        Session.getInstance().clear();
    }

    @AfterEach
    void tearDown() throws Exception {
        Session.getInstance().clear();
        mocks.close();
    }

    // ── addProduct Tests ──────────────────────────────────────────────

    @Test
    @DisplayName("addProduct() — Admin can add product successfully")
    void testAddProductSuccess() {
        Session.getInstance().setCurrentUser(ADMIN_USER);

        Category cat = new Category.Builder().id(1L).name("Electronics").build();
        when(productRepository.findCategoryById(1L)).thenReturn(Optional.of(cat));

        Product saved = new Product.Builder()
                .id(10L).categoryId(1L).name("Laptop")
                .price(BigDecimal.valueOf(50000)).stockQty(10).build();
        when(productRepository.save(any())).thenReturn(saved);

        Product result = productService.addProduct(
            "Laptop", "Gaming Laptop", BigDecimal.valueOf(50000), 10, 1L);

        assertNotNull(result);
        assertEquals("Laptop", result.getName());
        verify(productRepository).save(any());
    }

    @Test
    @DisplayName("addProduct() — Non-admin throws ValidationException")
    void testAddProductNonAdmin() {
        Session.getInstance().setCurrentUser(REGULAR_USER);

        assertThrows(ValidationException.class,
            () -> productService.addProduct(
                "Laptop", "desc", BigDecimal.valueOf(1000), 5, 1L),
            "Non-admin should not be able to add products"
        );
        verify(productRepository, never()).save(any());
    }

    @Test
    @DisplayName("addProduct() — throws ValidationException for zero price")
    void testAddProductZeroPrice() {
        Session.getInstance().setCurrentUser(ADMIN_USER);

        assertThrows(ValidationException.class,
            () -> productService.addProduct(
                "Laptop", "desc", BigDecimal.ZERO, 5, 1L)
        );
    }

    @Test
    @DisplayName("addProduct() — throws ValidationException for blank name")
    void testAddProductBlankName() {
        Session.getInstance().setCurrentUser(ADMIN_USER);

        assertThrows(ValidationException.class,
            () -> productService.addProduct(
                "", "desc", BigDecimal.valueOf(1000), 5, 1L)
        );
    }

    @Test
    @DisplayName("addProduct() — throws ValidationException for negative stock")
    void testAddProductNegativeStock() {
        Session.getInstance().setCurrentUser(ADMIN_USER);

        assertThrows(ValidationException.class,
            () -> productService.addProduct(
                "Laptop", "desc", BigDecimal.valueOf(1000), -1, 1L)
        );
    }

    // ── getAllProducts Tests ───────────────────────────────────────────

    @Test
    @DisplayName("getAllProducts() — returns list from repository")
    void testGetAllProducts() {
        Session.getInstance().setCurrentUser(REGULAR_USER);

        Product p1 = new Product.Builder().id(1L).categoryId(1L)
                .name("Phone").price(BigDecimal.valueOf(20000)).build();
        Product p2 = new Product.Builder().id(2L).categoryId(1L)
                .name("Laptop").price(BigDecimal.valueOf(50000)).build();

        when(productRepository.findAll()).thenReturn(List.of(p1, p2));

        List<Product> products = productService.getAllProducts();

        assertEquals(2, products.size());
        verify(productRepository).findAll();
    }

    // ── searchProducts Tests ──────────────────────────────────────────

    @Test
    @DisplayName("searchProducts() — throws ValidationException for blank keyword")
    void testSearchBlankKeyword() {
        assertThrows(ValidationException.class,
            () -> productService.searchProducts(""));
    }

    @Test
    @DisplayName("searchProducts() — returns matching products")
    void testSearchProducts() {
        Product p = new Product.Builder().id(1L).categoryId(1L)
                .name("Samsung Phone").price(BigDecimal.valueOf(30000)).build();
        when(productRepository.searchByName("Samsung")).thenReturn(List.of(p));

        List<Product> results = productService.searchProducts("Samsung");

        assertEquals(1, results.size());
        assertEquals("Samsung Phone", results.get(0).getName());
    }

    // ── deleteProduct Tests ───────────────────────────────────────────

    @Test
    @DisplayName("deleteProduct() — Admin can delete existing product")
    void testDeleteProductSuccess() {
        Session.getInstance().setCurrentUser(ADMIN_USER);
        when(productRepository.existsById(1L)).thenReturn(true);

        assertDoesNotThrow(() -> productService.deleteProduct(1L));
        verify(productRepository).deleteById(1L);
    }

    @Test
    @DisplayName("deleteProduct() — Non-admin cannot delete product")
    void testDeleteProductNonAdmin() {
        Session.getInstance().setCurrentUser(REGULAR_USER);

        assertThrows(ValidationException.class,
            () -> productService.deleteProduct(1L));
        verify(productRepository, never()).deleteById(any());
    }
}
