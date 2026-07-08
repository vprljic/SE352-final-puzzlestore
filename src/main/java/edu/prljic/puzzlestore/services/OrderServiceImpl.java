package edu.prljic.puzzlestore.services;

import edu.prljic.puzzlestore.components.ShoppingCart;
import edu.prljic.puzzlestore.dtos.CheckoutSubmission;
import edu.prljic.puzzlestore.entities.*;
import edu.prljic.puzzlestore.enums.OrderStatus;
import edu.prljic.puzzlestore.payment.gateway.PaymentProcessor;
import edu.prljic.puzzlestore.payment.model.*;
import edu.prljic.puzzlestore.repositories.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.*;

import static edu.prljic.puzzlestore.config.Constants.*;

@Service
@Transactional
public class OrderServiceImpl implements  OrderService {
    private final OrderRepository orderRepository;
    private final ProductService productService;
    private final PaymentProcessor paymentProcessor;

    @Autowired
    public OrderServiceImpl(OrderRepository orderRepository, ProductService productService, PaymentProcessor paymentProcessor) {
        this.orderRepository = orderRepository;
        this.productService = productService;
        this.paymentProcessor = paymentProcessor;
    }

    @Override
    public Order processCheckout(User user, ShoppingCart cart, CheckoutSubmission submission) {
        if (cart.getItems().isEmpty())
            throw new IllegalStateException("Cannot process checkout: cart is empty");

        BigDecimal subtotal = BigDecimal.ZERO;
        Order order = new Order();

        for (Map.Entry<Long, Integer> entry : cart.getItems().entrySet()) {
            Product product = productService.getProductById(entry.getKey())
                    .orElseThrow(() -> new IllegalStateException("Product not found."));

            if (!product.isActive()) {
                throw new IllegalStateException("Cannot process checkout: Product '" + product.getName() + "' is no longer active.");
            }

            BigDecimal quantity = new BigDecimal(entry.getValue());
            BigDecimal lineTotal = product.getPrice().multiply(quantity);
            subtotal = subtotal.add(lineTotal);

            // Data snapshot
            OrderItem orderItem = new OrderItem();
            orderItem.setProduct(product);
            orderItem.setHistoricalProductName(product.getName());
            orderItem.setHistoricalUnitPrice(product.getPrice());
            orderItem.setQuantity(entry.getValue());
            orderItem.setLineTotal(lineTotal);

            order.addOrderItem(orderItem);
        }

        // Financial Calculations
        BigDecimal taxAmount = subtotal.multiply(TAX_RATE).setScale(2, RoundingMode.HALF_UP);
        BigDecimal shippingAmount = subtotal.compareTo(FREE_SHIPPING_THRESHOLD) >= 0
                ? BigDecimal.ZERO
                : STANDARD_SHIPPING_COST;
        BigDecimal totalAmount = subtotal.add(taxAmount).add(shippingAmount);

        submission.getPaymentRequest().setAmount(totalAmount);

        // Process payment
        PaymentResult paymentResult = paymentProcessor.processPayment(submission.getPaymentRequest());

        if (paymentResult.getStatus() == PaymentStatus.DECLINED) {
            throw new RuntimeException(paymentResult.getMessage());
        }

        // Order object
        order.setUser(user);
        order.setOrderNumber(generateOrderNumber());
        order.setOrderDateTime(LocalDateTime.now());
        order.setStatus(OrderStatus.PAID);
        order.setTransactionId(paymentResult.getTransactionId());

        order.setSubtotal(subtotal);
        order.setTaxAmount(taxAmount);
        order.setShippingAmount(shippingAmount);
        order.setTotalAmount(totalAmount);

        order.setShippingName(submission.getShippingName());
        order.setShippingAddressLine1(submission.getAddressLine1());
        order.setShippingAddressLine2(submission.getAddressLine2());
        order.setShippingCity(submission.getCity());
        order.setShippingState(submission.getState());
        order.setShippingZip(submission.getZip());

        // Save and clear
        Order savedOrder = orderRepository.save(order);
        cart.clear();

        return savedOrder;
    }

    @Override
    public List<Order> getOrderHistoryForUser(User user) {
        return orderRepository.findByUserOrderByOrderDateTimeDesc(user);
    }

    @Override
    public Optional<Order> getOrderDetails(String orderNumber, User user) {
        Optional<Order> order = orderRepository.findByOrderNumber(orderNumber);

        // Security check
        if (order.isPresent() && !order.get().getUser().getId().equals(user.getId()))
            return Optional.empty();

        return order;
    }

    private String generateOrderNumber() {
        return "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
