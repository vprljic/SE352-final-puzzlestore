package edu.prljic.puzzlestore.controllers;

import edu.prljic.puzzlestore.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    private final ProductService productService;

    @Autowired
    public HomeController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/")
    public String home(Model model) {
        var activeProducts = productService.getAllActiveProducts();
        model.addAttribute("featuredProducts", activeProducts.stream().limit(4).toList());
        model.addAttribute("totalProductCount", activeProducts.size());
        return "home";
    }
}
