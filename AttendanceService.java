package com.workshop.portal.repository;

import com.workshop.portal.entity.Certificate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface CertificateRepository extends JpaRepository<Certificate, Long> {
    Optional<Certificate> findByRegistrationId(Long registrationId);
}
