package edu.prljic.puzzlestore.services;

import edu.prljic.puzzlestore.entities.Product;
import edu.prljic.puzzlestore.enums.Category;
import edu.prljic.puzzlestore.enums.Difficulty;

import java.math.BigDecimal;
import java.util.*;

public interface ProductService {
    List<Product> getAllActiveProducts();
    Optional<Product> getActiveProductById(Long id);

    // Admin
    List<Product> getAllProducts();
    Optional<Product> getProductById(Long id);
    Product saveProduct(Product product);
    void toggleProductActiveStatus(Long id);

    /** Permanently deletes a product if it has no order history; otherwise marks it inactive.
     *  @return a message describing what was done. */
    String deleteProduct(Long id);

    // Dynamic search
    List<Product> searchProducts(String keyword, Category category, Difficulty difficulty,
                                 BigDecimal minPrice, BigDecimal maxPrice, boolean activeOnly);
}
