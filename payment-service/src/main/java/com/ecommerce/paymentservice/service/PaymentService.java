package com.ecommerce.paymentservice.service;

import com.ecommerce.paymentservice.entity.Payment;
import com.ecommerce.paymentservice.event.PaymentEventProducer;
import com.ecommerce.paymentservice.repository.PaymentRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final Logger log = LoggerFactory.getLogger(PaymentService.class);

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private PaymentEventProducer eventProducer;

    public Payment processPayment(Long orderId, Double amount) {
        String status = Math.random() < 0.9 ? "SUCCESS" : "FAILED";
        
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(amount);
        payment.setStatus(status);
        
        Payment saved = paymentRepository.save(payment);
        String txnId = "TXN-" + saved.getId() + "-" + System.currentTimeMillis();
        String customerEmail = "customer" + orderId + "@ecommerce.com";

        // Asynchronous Kafka event streaming replaces synchronous REST notification
        if ("SUCCESS".equalsIgnoreCase(status)) {
            log.info("Payment successful for order {}. Publishing PAYMENT_SUCCESS event", orderId);
            eventProducer.publishPaymentSuccess(saved.getId(), orderId, amount, txnId, customerEmail);
        } else {
            log.warn("Payment failed for order {}. Publishing PAYMENT_FAILED event", orderId);
            eventProducer.publishPaymentFailed(saved.getId(), orderId, amount, "Simulated bank authorization decline", customerEmail);
        }

        return saved;
    }
}
