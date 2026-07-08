package edu.prljic.puzzlestore.dtos;

import edu.prljic.puzzlestore.entities.Product;

import java.math.BigDecimal;

public class CartItemView {
    private Product product;
    private int quantity;
    private BigDecimal lineTotal;

    public CartItemView(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
        this.lineTotal = product.getPrice().multiply(new BigDecimal(quantity));
    }

    public Product getProduct() {
        return product;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}
