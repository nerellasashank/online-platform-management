package com.cognizant.product;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * ProductService — Service interface for product domain
 * Called by ProductMenu (V1) and ProductController (V2).
 * Never changes across versions.
 */
public interface ProductService {

    // Product operations
    Product         addProduct(String name, String description, BigDecimal price,
                               int stockQty, Long categoryId);
    Product         updateProduct(Long id, String name, String description,
                                  BigDecimal price, int stockQty, Long categoryId);
    void            deleteProduct(Long id);
    Optional<Product> getProductById(Long id);
    List<Product>   getAllProducts();
    List<Product>   getProductsByCategory(Long categoryId);
    List<Product>   searchProducts(String keyword);

    // Category operations
    List<Category>  getAllCategories();
    Category        addCategory(String name, String description);
}
