package com.workshop.portal.service;

import com.workshop.portal.entity.Payment;
import com.workshop.portal.entity.Registration;
import com.workshop.portal.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    @Autowired
    private PaymentRepository paymentRepository;

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private WorkshopService workshopService;

    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    public Payment getPaymentById(Long id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found with id: " + id));
    }

    public Payment processPayment(Long registrationId, Payment.PaymentMethod method) {
        Registration registration = registrationService.getRegistrationById(registrationId);

        if (registration.getStatus() == Registration.RegistrationStatus.CONFIRMED) {
            throw new RuntimeException("Payment already completed for this registration");
        }

        paymentRepository.findByRegistrationId(registrationId).ifPresent(p -> {
            throw new RuntimeException("Payment already exists for this registration");
        });

        Payment payment = new Payment();
        payment.setRegistration(registration);
        payment.setAmount(registration.getWorkshop().getFee());
        payment.setMethod(method);
        payment.setStatus(Payment.PaymentStatus.SUCCESS);
        payment.setTransactionId("TXN-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase());

        Payment saved = paymentRepository.save(payment);

        // confirm registration + increment seats
        registration.setStatus(Registration.RegistrationStatus.CONFIRMED);
        registrationService.save(registration);
        workshopService.incrementSeatsFilled(registration.getWorkshop());

        return saved;
    }

    public Payment getPaymentByRegistration(Long registrationId) {
        return paymentRepository.findByRegistrationId(registrationId)
                .orElseThrow(() -> new RuntimeException("No payment found for registration id: " + registrationId));
    }
}
