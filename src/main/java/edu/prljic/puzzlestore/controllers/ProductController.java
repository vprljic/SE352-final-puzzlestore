package edu.prljic.puzzlestore.controllers;

import edu.prljic.puzzlestore.entities.Product;
import edu.prljic.puzzlestore.enums.Category;
import edu.prljic.puzzlestore.enums.Difficulty;
import edu.prljic.puzzlestore.repositories.ManufacturerRepository;
import edu.prljic.puzzlestore.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;
    private final ManufacturerRepository manufacturerRepository;

    @Autowired
    public ProductController(ProductService productService, ManufacturerRepository manufacturerRepository) {
        this.productService = productService;
        this.manufacturerRepository = manufacturerRepository;
    }

    @GetMapping
    public String browseProducts(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) Difficulty difficulty,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            Authentication authentication,
            Model model)
    {
        boolean isAdmin = isAdmin(authentication);
        boolean activeOnly = !isAdmin;

        List<Product> products = productService.searchProducts(
                keyword, category, difficulty, minPrice, maxPrice, activeOnly
        );

        model.addAttribute("products", products);
        model.addAttribute("productCount", products.size());
        model.addAttribute("categories", Category.values());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("keyword", keyword);
        model.addAttribute("selectedCategory", category);
        model.addAttribute("selectedDifficulty", difficulty);
        model.addAttribute("minPrice", minPrice);
        model.addAttribute("maxPrice", maxPrice);

        return "products/list";
    }

    @GetMapping("/{id}")
    public String productDetails(@PathVariable Long id, Authentication authentication, Model model) {
        boolean isAdmin = isAdmin(authentication);
        Product product = isAdmin
                ? productService.getProductById(id).orElse(null)
                : productService.getActiveProductById(id).orElse(null);

        if (product == null)
            return "redirect:/products";

        model.addAttribute("product", product);
        return "products/details";
    }

    @PostMapping("/{id}/toggle")
    public String toggleStatus(@PathVariable Long id, Authentication authentication) {
        if (!isAdmin(authentication))
            return "redirect:/login";

        productService.toggleProductActiveStatus(id);
        return "redirect:/products/" + id;
    }

    @GetMapping("/new")
    public String showCreateForm(Model model, Authentication authentication) {
        if (!isAdmin(authentication))
            return "redirect:/products";

        model.addAttribute("product", new Product());
        model.addAttribute("categories", Category.values());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("manufacturers", manufacturerRepository.findAll());
        return "products/form";
    }

    @PostMapping("/new")
    public String createProduct(@ModelAttribute Product product, Authentication authentication) {
        if (!isAdmin(authentication))
            return "redirect:/products";

        product.setAcquiredDate(LocalDate.now());
        productService.saveProduct(product);
        return "redirect:/products";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model, Authentication authentication) {
        if (!isAdmin(authentication))
            return "redirect:/products";

        Product product = productService.getProductById(id).orElse(null);
        if (product == null)
            return "redirect:/products";

        model.addAttribute("product", product);
        model.addAttribute("categories", Category.values());
        model.addAttribute("difficulties", Difficulty.values());
        model.addAttribute("manufacturers", manufacturerRepository.findAll());
        return "products/form";
    }

    @PostMapping("/{id}/edit")
    public String updateProduct(@PathVariable Long id, @ModelAttribute Product product, Authentication authentication) {
        if (!isAdmin(authentication))
            return "redirect:/products";

        // Preserve the acquiredDate from the existing record if it wasn't submitted
        if (product.getAcquiredDate() == null) {
            productService.getProductById(id)
                    .ifPresent(existing -> product.setAcquiredDate(existing.getAcquiredDate()));
        }

        product.setId(id);
        productService.saveProduct(product);
        return "redirect:/products/" + id;
    }

    @PostMapping("/{id}/delete")
    public String deleteProduct(@PathVariable Long id, Authentication authentication, RedirectAttributes redirectAttributes) {
        if (!isAdmin(authentication))
            return "redirect:/login";

        String message = productService.deleteProduct(id);
        redirectAttributes.addFlashAttribute("successMessage", message);
        return "redirect:/products";
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication != null &&
                authentication.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }
}
