package edu.prljic.puzzlestore.controllers;

import edu.prljic.puzzlestore.components.ShoppingCart;
import edu.prljic.puzzlestore.dtos.*;
import edu.prljic.puzzlestore.entities.*;
import edu.prljic.puzzlestore.services.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.*;
import java.security.Principal;
import java.util.*;

import static edu.prljic.puzzlestore.config.Constants.*;

@Controller
@RequestMapping("/checkout")
public class CheckoutController {
    private final ShoppingCart shoppingCart;
    private final OrderService orderService;
    private final ProductService productService;
    private final UserService userService;

    @Autowired
    public CheckoutController(ShoppingCart shoppingCart, OrderService orderService, ProductService productService, UserService userService) {
        this.shoppingCart = shoppingCart;
        this.orderService = orderService;
        this.productService = productService;
        this.userService = userService;
    }

    @GetMapping
    public String showCheckoutForm(Model model, RedirectAttributes redirectAttributes) {
        if (shoppingCart.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Your cart is empty.");
            return "redirect:/cart";
        }

        BigDecimal subtotal = BigDecimal.ZERO;
        List<CartItemView> cartItems = new ArrayList<>();

        for (Map.Entry<Long, Integer> entry : shoppingCart.getItems().entrySet()) {
            Product product = productService.getActiveProductById(entry.getKey()).orElse(null);
            if (product == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "One or more items in your cart are no longer available.");
                return "redirect:/cart";
            }
            CartItemView itemView = new CartItemView(product, entry.getValue());
            cartItems.add(itemView);
            subtotal = subtotal.add(itemView.getLineTotal());
        }

        // Financial Math
        BigDecimal tax = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shipping = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO
                : STANDARD_SHIPPING_COST;
        BigDecimal total = subtotal.add(tax).add(shipping);

        model.addAttribute("cartItems", cartItems);
        model.addAttribute("subtotal", subtotal);
        model.addAttribute("estimatedTax", tax);
        model.addAttribute("estimatedShipping", shipping);
        model.addAttribute("estimatedTotal", total);
        model.addAttribute("qualifiesForFreeShipping", shipping.compareTo(BigDecimal.ZERO) == 0);

        model.addAttribute("checkoutSubmission", new CheckoutSubmission());

        return "checkout";
    }

    @PostMapping
    public String processCheckout(
            @ModelAttribute("checkoutSubmission") CheckoutSubmission submission,
            Principal principal,
            RedirectAttributes redirectAttributes) {
        if (shoppingCart.getItems().isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Your cart is empty.");
            return "redirect:/cart";
        }

        try {
            User user = userService.getUserByEmail(principal.getName())
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Order completedOrder = orderService.processCheckout(user, shoppingCart, submission);

            redirectAttributes.addFlashAttribute("orderNumber", completedOrder.getOrderNumber());

            return "redirect:/checkout/success";

        } catch (Exception e) {
            // Catch payment declines or validation errors and return to the checkout form
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/checkout";
        }
    }

    @GetMapping("/success")
    public String showSuccessPage(Model model) {
        if (!model.containsAttribute("orderNumber"))
            return "redirect:/";

        return "checkout-success";
    }
}
