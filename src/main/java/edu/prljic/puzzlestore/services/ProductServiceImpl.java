package edu.prljic.puzzlestore.services;

import edu.prljic.puzzlestore.entities.Product;
import edu.prljic.puzzlestore.enums.Category;
import edu.prljic.puzzlestore.enums.Difficulty;
import edu.prljic.puzzlestore.repositories.OrderItemRepository;
import edu.prljic.puzzlestore.repositories.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.*;

@Service
@Transactional
public class ProductServiceImpl implements ProductService {
    private final ProductRepository productRepository;
    private final OrderItemRepository orderItemRepository;
    private final ResourceLoader resourceLoader;

    @Autowired
    public ProductServiceImpl(ProductRepository productRepository,
                              OrderItemRepository orderItemRepository,
                              ResourceLoader resourceLoader) {
        this.productRepository = productRepository;
        this.orderItemRepository = orderItemRepository;
        this.resourceLoader = resourceLoader;
    }

    @Override
    public List<Product> getAllActiveProducts() {
        return productRepository.findByActiveTrue();
    }

    @Override
    public Optional<Product> getActiveProductById(Long id) {
        return productRepository.findById(id).filter(Product::isActive);
    }

    @Override
    public List<Product> getAllProducts() {
        return productRepository.findAll();
    }

    @Override
    public Optional<Product> getProductById(Long id) {
        return productRepository.findById(id);
    }

    @Override
    public Product saveProduct(Product product) {
        return productRepository.save(product);
    }

    @Override
    public void toggleProductActiveStatus(Long id) {
        productRepository.findById(id).ifPresent(product -> {
            product.setActive(!product.isActive());
            productRepository.save(product);
        });
    }

    @Override
    public String deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found: " + id));

        boolean hasOrderHistory = orderItemRepository.existsByProductId(id);

        if (hasOrderHistory) {
            // Cannot permanently delete
            product.setActive(false);
            productRepository.save(product);
            return "Product \"" + product.getName() + "\" is referenced by existing orders and cannot be permanently deleted. It has been deactivated instead.";
        }

        // Safe to delete
        String productCode = product.getProductCode();
        try {
            Resource dir = resourceLoader.getResource("classpath:static/product-images/");
            File folder = dir.getFile();
            File[] images = folder.listFiles((d, name) -> name.startsWith(productCode + "-"));
            if (images != null) {
                for (File img : images) {
                    img.delete();
                }
            }
        } catch (IOException e) {
        }

        String name = product.getName();
        productRepository.delete(product);
        return "Product \"" + name + "\" has been permanently deleted.";
    }

    @Override
    public List<Product> searchProducts(String keyword, Category category, Difficulty difficulty,
                                        BigDecimal minPrice, BigDecimal maxPrice, boolean activeOnly) {

        Specification<Product> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (activeOnly) {
                predicates.add(cb.isTrue(root.get("active")));
            }

            if (keyword != null && !keyword.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + keyword.toLowerCase() + "%"));
            }

            if (category != null) predicates.add(cb.equal(root.get("category"), category));
            if (difficulty != null) predicates.add(cb.equal(root.get("difficulty"), difficulty));
            if (minPrice != null) predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            if (maxPrice != null) predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        return productRepository.findAll(spec);
    }
}
