package com.cognizant.product;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.exception.NotFoundException;
import com.cognizant.common.exception.ValidationException;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * ProductServiceImpl — Facade Pattern
 *
 * Coordinates: auth check → validation → repository call.
 * The CLI menu calls this. It never calls the repository directly.
 * This class is IDENTICAL in V2 — only the caller changes.
 */
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;

    public ProductServiceImpl(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Override
    public Product addProduct(String name, String description,
                              BigDecimal price, int stockQty, Long categoryId) {
        // Only ADMIN can add products
        Session.getInstance().requireRole(Role.ADMIN);

        validate(name, price, stockQty, categoryId);

        // Verify category exists
        productRepository.findCategoryById(categoryId)
                .orElseThrow(() -> new NotFoundException("Category not found: " + categoryId));

        Product product = new Product.Builder()
                .name(name.trim())
                .description(description)
                .price(price)
                .stockQty(stockQty)
                .categoryId(categoryId)
                .build();

        return productRepository.save(product);
    }

    @Override
    public Product updateProduct(Long id, String name, String description,
                                 BigDecimal price, int stockQty, Long categoryId) {
        Session.getInstance().requireRole(Role.ADMIN);

        Product existing = productRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Product not found: " + id));

        validate(name, price, stockQty, categoryId);

        Product updated = new Product.Builder()
                .id(existing.getId())
                .name(name.trim())
                .description(description)
                .price(price)
                .stockQty(stockQty)
                .categoryId(categoryId)
                .build();

        return productRepository.update(updated);
    }

    @Override
    public void deleteProduct(Long id) {
        Session.getInstance().requireRole(Role.ADMIN);
        if (!productRepository.existsById(id))
            throw new NotFoundException("Product not found: " + id);
        productRepository.deleteById(id);
    }

    @Override
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public List<Product> getProductsByCategory(Long categoryId) {
        return productRepository.findByCategory(categoryId);
    }

    @Override
    public List<Product> searchProducts(String keyword) {
        if (keyword == null || keyword.isBlank())
            throw new ValidationException("Search keyword cannot be empty.");
        return productRepository.searchByName(keyword.trim());
    }

    @Override
    public List<Category> getAllCategories() {
        return productRepository.findAllCategories();
    }

    @Override
    public Category addCategory(String name, String description) {
        Session.getInstance().requireRole(Role.ADMIN);
        if (name == null || name.isBlank())
            throw new ValidationException("Category name is required.");
        Category category = new Category.Builder()
                .name(name.trim())
                .description(description)
                .build();
        return productRepository.saveCategory(category);
    }

    private void validate(String name, BigDecimal price, int stockQty, Long categoryId) {
        if (name == null || name.isBlank())
            throw new ValidationException("Product name is required.");
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0)
            throw new ValidationException("Product price must be greater than 0.");
        if (stockQty < 0)
            throw new ValidationException("Stock quantity cannot be negative.");
        if (categoryId == null)
            throw new ValidationException("Category is required.");
    }
}
