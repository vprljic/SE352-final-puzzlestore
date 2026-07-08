package edu.prljic.puzzlestore.payment.model;

public class PaymentResult {
    private PaymentStatus status;
    private String message;
    private String transactionId;

    public PaymentResult() {}
    public PaymentResult(PaymentStatus status, String message, String transactionId) {
        this.status = status;
        this.message = message;
        this.transactionId = transactionId;
    }

    public PaymentStatus getStatus() {
        return status;
    }

    public void setStatus(PaymentStatus status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
}
