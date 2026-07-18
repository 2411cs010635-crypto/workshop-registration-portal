package com.workshop.portal.service;

import com.workshop.portal.entity.Registration;
import com.workshop.portal.entity.Student;
import com.workshop.portal.entity.Workshop;
import com.workshop.portal.repository.RegistrationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RegistrationService {

    @Autowired
    private RegistrationRepository registrationRepository;

    @Autowired
    private StudentService studentService;

    @Autowired
    private WorkshopService workshopService;

    public List<Registration> getAllRegistrations() {
        return registrationRepository.findAll();
    }

    public Registration getRegistrationById(Long id) {
        return registrationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Registration not found with id: " + id));
    }

    public List<Registration> getRegistrationsByStudent(Long studentId) {
        return registrationRepository.findByStudentId(studentId);
    }

    public List<Registration> getRegistrationsByWorkshop(Long workshopId) {
        return registrationRepository.findByWorkshopId(workshopId);
    }

    public Registration registerStudentForWorkshop(Long studentId, Long workshopId) {
        registrationRepository.findByStudentIdAndWorkshopId(studentId, workshopId).ifPresent(r -> {
            throw new RuntimeException("Student is already registered for this workshop");
        });

        Student student = studentService.getStudentById(studentId);
        Workshop workshop = workshopService.getWorkshopById(workshopId);

        if (workshop.getCapacity() != null && workshop.getSeatsFilled() >= workshop.getCapacity()) {
            throw new RuntimeException("Workshop is fully booked");
        }

        Registration registration = new Registration();
        registration.setStudent(student);
        registration.setWorkshop(workshop);
        registration.setStatus(Registration.RegistrationStatus.PENDING_PAYMENT);

        return registrationRepository.save(registration);
    }

    public void cancelRegistration(Long id) {
        Registration registration = getRegistrationById(id);
        if (registration.getStatus() == Registration.RegistrationStatus.CONFIRMED) {
            workshopService.decrementSeatsFilled(registration.getWorkshop());
        }
        registration.setStatus(Registration.RegistrationStatus.CANCELLED);
        registrationRepository.save(registration);
    }

    public Registration save(Registration registration) {
        return registrationRepository.save(registration);
    }
}
