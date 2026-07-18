package com.workshop.portal.repository;

import com.workshop.portal.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {
    Optional<Attendance> findByRegistrationId(Long registrationId);
    List<Attendance> findByRegistration_Workshop_Id(Long workshopId);
}
