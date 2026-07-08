package edu.prljic.puzzlestore.payment.gateway;

import edu.prljic.puzzlestore.payment.model.PaymentRequest;
import edu.prljic.puzzlestore.payment.model.PaymentResult;

public interface PaymentProcessor {
    PaymentResult processPayment(PaymentRequest request);
}
