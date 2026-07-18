package com.workshop.portal.repository;

import com.workshop.portal.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {
    List<Registration> findByStudentId(Long studentId);
    List<Registration> findByWorkshopId(Long workshopId);
    Optional<Registration> findByStudentIdAndWorkshopId(Long studentId, Long workshopId);
}
