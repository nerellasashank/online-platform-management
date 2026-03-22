package com.cognizant.product;

import com.cognizant.common.auth.Role;
import com.cognizant.common.auth.Session;
import com.cognizant.common.exception.AppException;
import com.cognizant.common.util.ConsoleUtil;
import com.cognizant.review.ReviewService;

import java.math.BigDecimal;
import java.util.List;

/**
 * ProductMenu — CLI Menu for Product Catalog domain
 * V2 MIGRATION: Delete this. Replace with ProductController (@RestController).
 */
public class ProductMenu {

    private final ProductService productService;
    private final ReviewService  reviewService;

    public ProductMenu(ProductService productService, ReviewService reviewService) {
        this.productService = productService;
        this.reviewService  = reviewService;
    }

    public void show() {
        boolean back = false;
        while (!back) {
            ConsoleUtil.printHeader("Product Catalog");

            boolean isAdmin = Session.getInstance().getCurrentUser() != null
                    && Session.getInstance().getCurrentUser().getRole() == Role.ADMIN;

            System.out.println("  1. Browse All Products");
            System.out.println("  2. Browse by Category");
            System.out.println("  3. Search Products");
            System.out.println("  4. View Product Details");
            if (isAdmin) {
                System.out.println("  5. Add Product         (Admin)");
                System.out.println("  6. Update Product      (Admin)");
                System.out.println("  7. Delete Product      (Admin)");
                System.out.println("  8. Add Category        (Admin)");
            }
            System.out.println("  0. Back");

            int choice = ConsoleUtil.readMenuChoice();
            System.out.println();

            try {
                switch (choice) {
                    case 1 -> browseAll();
                    case 2 -> browseByCategory();
                    case 3 -> searchProducts();
                    case 4 -> viewDetails();
                    case 5 -> addProduct();
                    case 6 -> updateProduct();
                    case 7 -> deleteProduct();
                    case 8 -> addCategory();
                    case 0 -> back = true;
                    default -> ConsoleUtil.printError("Invalid choice. Please try again.");
                }
            } catch (AppException e) {
                ConsoleUtil.printError(e.getMessage());
                ConsoleUtil.pressEnterToContinue();
            }
        }
    }

    // ── Customer Operations ───────────────────────────────────────────

    private void browseAll() {
        ConsoleUtil.printHeader("All Products");
        List<Product> products = productService.getAllProducts();
        if (products.isEmpty()) {
            System.out.println("  No products available.");
        } else {
            printProductHeader();
            products.forEach(p -> System.out.println("  " + p));
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void browseByCategory() {
        ConsoleUtil.printHeader("Browse by Category");
        List<Category> categories = productService.getAllCategories();
        if (categories.isEmpty()) {
            System.out.println("  No categories available.");
            ConsoleUtil.pressEnterToContinue();
            return;
        }
        System.out.println("  Available Categories:");
        categories.forEach(c -> System.out.println("  " + c));
        ConsoleUtil.printDivider();
        Long catId = (long) ConsoleUtil.readPositiveInt("Enter Category ID");
        List<Product> products = productService.getProductsByCategory(catId);
        if (products.isEmpty()) {
            System.out.println("  No products in this category.");
        } else {
            printProductHeader();
            products.forEach(p -> System.out.println("  " + p));
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void searchProducts() {
        ConsoleUtil.printHeader("Search Products");
        String keyword = ConsoleUtil.readString("Enter search keyword");
        List<Product> products = productService.searchProducts(keyword);
        if (products.isEmpty()) {
            System.out.println("  No products found for: \"" + keyword + "\"");
        } else {
            System.out.println("  Found " + products.size() + " result(s):\n");
            printProductHeader();
            products.forEach(p -> System.out.println("  " + p));
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void viewDetails() {
        ConsoleUtil.printHeader("Product Details");
        Long id = (long) ConsoleUtil.readPositiveInt("Enter Product ID");
        productService.getProductById(id).ifPresentOrElse(
            p -> {
                ConsoleUtil.printDivider();
                System.out.printf("  ID          : %d%n",   p.getId());
                System.out.printf("  Name        : %s%n",   p.getName());
                System.out.printf("  Category    : %s%n",   p.getCategoryName());
                System.out.printf("  Price       : ₹%.2f%n",p.getPrice());
                System.out.printf("  Stock       : %d units%n", p.getStockQty());
                System.out.printf("  Description : %s%n",
                    p.getDescription() != null ? p.getDescription() : "—");
                double avg = reviewService.getAverageRating(id);
                int count  = reviewService.getProductReviews(id).size();
                System.out.printf("  Rating      : %.1f/5.0  (%d reviews)%n", avg, count);
                ConsoleUtil.printDivider();
            },
            () -> ConsoleUtil.printError("Product not found: " + id)
        );
        ConsoleUtil.pressEnterToContinue();
    }

    // ── Admin Operations ──────────────────────────────────────────────

    private void addProduct() {
        ConsoleUtil.printHeader("Add New Product");
        List<Category> categories = productService.getAllCategories();
        System.out.println("  Available Categories:");
        categories.forEach(c -> System.out.println("  " + c));
        ConsoleUtil.printDivider();

        Long   catId  = (long) ConsoleUtil.readPositiveInt("Enter Category ID");
        String name   = ConsoleUtil.readString("Product Name");
        String desc   = ConsoleUtil.readOptionalString("Description");
        double price  = ConsoleUtil.readDouble("Price (₹)");
        int    stock  = ConsoleUtil.readPositiveInt("Stock Quantity");

        Product saved = productService.addProduct(
            name, desc, BigDecimal.valueOf(price), stock, catId);
        ConsoleUtil.printSuccess("Product added successfully! ID: " + saved.getId());
        ConsoleUtil.pressEnterToContinue();
    }

    private void updateProduct() {
        ConsoleUtil.printHeader("Update Product");
        Long id = (long) ConsoleUtil.readPositiveInt("Enter Product ID to update");

        productService.getProductById(id).ifPresentOrElse(
            existing -> {
                System.out.println("  Current: " + existing);
                ConsoleUtil.printDivider();
                System.out.println("  (Press Enter to keep current value)");

                List<Category> cats = productService.getAllCategories();
                cats.forEach(c -> System.out.println("  " + c));

                Long   catId  = (long) ConsoleUtil.readPositiveInt("Category ID");
                String name   = ConsoleUtil.readString("Product Name");
                String desc   = ConsoleUtil.readOptionalString("Description");
                double price  = ConsoleUtil.readDouble("Price (₹)");
                int    stock  = ConsoleUtil.readPositiveInt("Stock Quantity");

                productService.updateProduct(id, name, desc,
                    BigDecimal.valueOf(price), stock, catId);
                ConsoleUtil.printSuccess("Product #" + id + " updated successfully.");
            },
            () -> ConsoleUtil.printError("Product not found: " + id)
        );
        ConsoleUtil.pressEnterToContinue();
    }

    private void deleteProduct() {
        ConsoleUtil.printHeader("Delete Product");
        Long id = (long) ConsoleUtil.readPositiveInt("Enter Product ID to delete");
        if (ConsoleUtil.readConfirmation("Delete Product #" + id + "? This cannot be undone")) {
            productService.deleteProduct(id);
            ConsoleUtil.printSuccess("Product #" + id + " deleted.");
        } else {
            ConsoleUtil.printInfo("Delete cancelled.");
        }
        ConsoleUtil.pressEnterToContinue();
    }

    private void addCategory() {
        ConsoleUtil.printHeader("Add New Category");
        String name = ConsoleUtil.readString("Category Name");
        String desc = ConsoleUtil.readOptionalString("Description");
        Category cat = productService.addCategory(name, desc);
        ConsoleUtil.printSuccess("Category added: " + cat.getName() + " (ID: " + cat.getId() + ")");
        ConsoleUtil.pressEnterToContinue();
    }

    // ── Helpers ───────────────────────────────────────────────────────

    private void printProductHeader() {
        System.out.printf("  %-5s %-30s %-15s %-12s %s%n",
                "ID", "Name", "Category", "Price", "Stock");
        ConsoleUtil.printDivider();
    }
}
