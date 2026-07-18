package com.workshop.portal.service;

import com.workshop.portal.entity.Attendance;
import com.workshop.portal.entity.Registration;
import com.workshop.portal.repository.AttendanceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AttendanceService {

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private RegistrationService registrationService;

    public List<Attendance> getAttendanceByWorkshop(Long workshopId) {
        return attendanceRepository.findByRegistration_Workshop_Id(workshopId);
    }

    public Attendance markAttendance(Long registrationId, boolean present) {
        Registration registration = registrationService.getRegistrationById(registrationId);

        if (registration.getStatus() != Registration.RegistrationStatus.CONFIRMED) {
            throw new RuntimeException("Cannot mark attendance: registration is not confirmed (payment pending)");
        }

        Attendance attendance = attendanceRepository.findByRegistrationId(registrationId)
                .orElse(new Attendance());
        attendance.setRegistration(registration);
        attendance.setPresent(present);
        attendance.setMarkedAt(LocalDateTime.now());

        return attendanceRepository.save(attendance);
    }

    public Attendance getByRegistration(Long registrationId) {
        return attendanceRepository.findByRegistrationId(registrationId)
                .orElseThrow(() -> new RuntimeException("Attendance not marked yet for registration id: " + registrationId));
    }
}
