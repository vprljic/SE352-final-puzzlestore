package edu.prljic.puzzlestore.components;

import edu.prljic.puzzlestore.entities.Product;
import edu.prljic.puzzlestore.exceptions.ProductNotFoundException;
import org.springframework.stereotype.Component;
import org.springframework.web.context.annotation.SessionScope;

import java.util.HashMap;
import java.util.Map;

@Component
@SessionScope
public class ShoppingCart {
    private final Map<Long, Integer> items = new HashMap<>();

    public void addProduct(Product product, int quantity) {
        if (items.containsKey(product.getId())) {
            items.replace(product.getId(), items.get(product.getId()) + quantity);
            return;
        }

        items.put(product.getId(), quantity);
    }

    public void updateQuantity(Product product, int quantity) {
        if (!items.containsKey(product.getId()))
            throw new ProductNotFoundException("Product " + product.getId() + " not found in cart");

        items.put(product.getId(), quantity);
    }

    public void removeProduct(Product product) {
        if (!items.containsKey(product.getId()))
            throw new ProductNotFoundException("Product " + product.getId() + " not found in cart");

        items.remove(product.getId());
    }

    public Map<Long, Integer> getItems() {
        return items;
    }

    public void clear() {
        items.clear();
    }
}
