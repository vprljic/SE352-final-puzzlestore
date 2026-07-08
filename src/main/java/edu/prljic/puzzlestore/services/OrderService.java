package edu.prljic.puzzlestore.services;

import edu.prljic.puzzlestore.components.ShoppingCart;
import edu.prljic.puzzlestore.dtos.CheckoutSubmission;
import edu.prljic.puzzlestore.entities.Order;
import edu.prljic.puzzlestore.entities.User;
import edu.prljic.puzzlestore.payment.model.PaymentRequest;

import java.util.List;
import java.util.Optional;

public interface OrderService {
    Order processCheckout(User user, ShoppingCart cart, CheckoutSubmission submission);
    List<Order> getOrderHistoryForUser(User user);
    Optional<Order> getOrderDetails(String orderId, User user);
}
