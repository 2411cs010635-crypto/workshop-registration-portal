package com.workshop.portal.repository;

import com.workshop.portal.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByRegistrationId(Long registrationId);
}
