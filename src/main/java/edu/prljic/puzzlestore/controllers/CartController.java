package edu.prljic.puzzlestore.controllers;

import edu.prljic.puzzlestore.components.ShoppingCart;
import edu.prljic.puzzlestore.dtos.CartItemView;
import edu.prljic.puzzlestore.entities.Product;
import edu.prljic.puzzlestore.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.*;
import java.util.*;

import static edu.prljic.puzzlestore.config.Constants.*;

@Controller
@RequestMapping("/cart")
public class CartController {
    private final ShoppingCart shoppingCart;
    private final ProductService productService;

    @Autowired
    public CartController(ShoppingCart shoppingCart, ProductService productService) {
        this.shoppingCart = shoppingCart;
        this.productService = productService;
    }

    @GetMapping
    public String viewCart(Model model) {
        List<CartItemView> cartItems = new ArrayList<>();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<Long, Integer> entry : shoppingCart.getItems().entrySet()) {
            Product product = productService.getActiveProductById(entry.getKey()).orElse(null);
            if (product != null) {
                CartItemView itemView = new CartItemView(product, entry.getValue());
                cartItems.add(itemView);
                subtotal = subtotal.add(itemView.getLineTotal());
            } else {
                shoppingCart.getItems().remove(entry.getKey());
            }
        }

        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 || subtotal.compareTo(BigDecimal.ZERO) == 0
                ? BigDecimal.ZERO
                : STANDARD_SHIPPING_COST;
        BigDecimal total = subtotal.add(tax).add(shipping);

        boolean qualifiesForFreeShipping = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0 && subtotal.compareTo(BigDecimal.ZERO) > 0;

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("estimatedTax", tax);
        model.addAttribute("estimatedShipping", shipping);
        model.addAttribute("estimatedTotal", total);
        model.addAttribute("qualifiesForFreeShipping", qualifiesForFreeShipping);

        return "cart";
    }

    // Actions

    @PostMapping("/add")
    public String addToCart(@RequestParam Long productId,
                            @RequestParam(defaultValue = "1") int quantity,
                            RedirectAttributes redirectAttributes) {
        Product product = productService.getActiveProductById(productId).orElse(null);
        if (product != null) {
            shoppingCart.addProduct(product, quantity);
            redirectAttributes.addFlashAttribute("successMessage", "Added " + product.getName() + " to your cart.");
        } else
            redirectAttributes.addFlashAttribute("errorMessage", "Product is unavailable.");

        return "redirect:/products/" + productId;
    }

    @PostMapping("/update")
    public String updateQuantity(
            @RequestParam Long productId,
            @RequestParam int quantity,
            RedirectAttributes redirectAttributes) {
        Product product = productService.getActiveProductById(productId).orElse(null);
        if (product != null) {
            if (quantity <= 0)
                shoppingCart.removeProduct(product);
            else
                shoppingCart.updateQuantity(product, quantity);

            redirectAttributes.addFlashAttribute("successMessage", "Cart updated.");
        }

        return "redirect:/cart";
    }

    @PostMapping("/remove")
    public String removeFromCart(@RequestParam Long productId, RedirectAttributes redirectAttributes) {
        Product product = productService.getActiveProductById(productId).orElse(null);
        if (product != null) {
            shoppingCart.removeProduct(product);
            redirectAttributes.addFlashAttribute("successMessage", "Removed " + product.getName() + " from your cart.");
        }

        return "redirect:/cart";
    }
}
