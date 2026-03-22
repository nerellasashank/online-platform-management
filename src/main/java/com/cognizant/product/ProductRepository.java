package com.cognizant.product;

import java.util.List;
import java.util.Optional;

/**
 * ProductRepository — Repository Pattern Interface
 *
 * This interface NEVER changes across V1, V2, V3.
 * V1: ProductRepositoryImpl (JDBC)
 * V2: ProductRepositoryJpaImpl (Spring Data JPA)
 * The service layer always calls this interface only.
 */
public interface ProductRepository {

    Product         save(Product product);
    Optional<Product> findById(Long id);
    List<Product>   findAll();
    List<Product>   findByCategory(Long categoryId);
    List<Product>   searchByName(String keyword);
    Product         update(Product product);
    void            deleteById(Long id);
    boolean         existsById(Long id);
    void            updateStock(Long productId, int newQty);
    List<Category>  findAllCategories();
    Optional<Category> findCategoryById(Long id);
    Category        saveCategory(Category category);
}
