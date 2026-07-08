package edu.prljic.puzzlestore.controllers;

import edu.prljic.puzzlestore.entities.Order;
import edu.prljic.puzzlestore.entities.User;
import edu.prljic.puzzlestore.repositories.UserRepository;
import edu.prljic.puzzlestore.services.OrderService;
import edu.prljic.puzzlestore.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/account")
public class AccountController {
    private final OrderService orderService;
    private final UserRepository userRepository;
    private final UserService userService;

    @Autowired
    public AccountController(OrderService orderService, UserRepository userRepository, UserService userService) {
        this.orderService = orderService;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @GetMapping
    public String viewAccount(Principal principal, Model model) {
        model.addAttribute("user", getUser(principal));
        return "account/profile";
    }

    @GetMapping("/edit")
    public String showEditProfileForm(Principal principal, Model model) {
        model.addAttribute("user", getUser(principal));
        return "account/edit-account";
    }

    @PostMapping("/edit")
    public String updateProfile(Principal principal,
                                @RequestParam String firstName,
                                @RequestParam String lastName,
                                RedirectAttributes redirectAttributes) {
        try {
            User user = getUser(principal);
            userService.updateProfile(user, firstName, lastName);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/account/edit";
        }
        return "redirect:/account";
    }

    @GetMapping("/change-password")
    public String showChangePasswordForm() {
        return "account/change-password";
    }

    @PostMapping("/change-password")
    public String changePassword(Principal principal,
                                 @RequestParam String currentPassword,
                                 @RequestParam String newPassword,
                                 @RequestParam String confirmPassword,
                                 RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "New passwords do not match.");
            return "redirect:/account/change-password";
        }

        try {
            User user = getUser(principal);
            userService.changePassword(user, currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully.");
            return "redirect:/account";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/account/change-password";
        }
    }

    @GetMapping("/orders")
    public String viewOrderHistory(Principal principal, Model model) {
        User user = getUser(principal);
        List<Order> orders = orderService.getOrderHistoryForUser(user);
        model.addAttribute("orders", orders);
        return "account/orders";
    }

    @GetMapping("/orders/{orderNumber}")
    public String viewOrderDetails(@PathVariable String orderNumber, Principal principal, Model model) {
        User user = getUser(principal);
        return orderService.getOrderDetails(orderNumber, user)
                .map(order -> {
                    model.addAttribute("order", order);
                    return "account/order-details";
                })
                .orElse("redirect:/account/orders");
    }

    private User getUser(Principal principal) {
        return userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new RuntimeException("User not found"));
    }
}
