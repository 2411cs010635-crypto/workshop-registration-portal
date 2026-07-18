package com.workshop.portal.service;

import com.workshop.portal.entity.Workshop;
import com.workshop.portal.repository.WorkshopRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkshopService {

    @Autowired
    private WorkshopRepository workshopRepository;

    public List<Workshop> getAllWorkshops() {
        return workshopRepository.findAll();
    }

    public Workshop getWorkshopById(Long id) {
        return workshopRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Workshop not found with id: " + id));
    }

    public Workshop createWorkshop(Workshop workshop) {
        workshop.setSeatsFilled(0);
        return workshopRepository.save(workshop);
    }

    public Workshop updateWorkshop(Long id, Workshop updated) {
        Workshop existing = getWorkshopById(id);
        existing.setTitle(updated.getTitle());
        existing.setDescription(updated.getDescription());
        existing.setInstructor(updated.getInstructor());
        existing.setWorkshopDate(updated.getWorkshopDate());
        existing.setVenue(updated.getVenue());
        existing.setFee(updated.getFee());
        existing.setCapacity(updated.getCapacity());
        existing.setStatus(updated.getStatus());
        return workshopRepository.save(existing);
    }

    public void deleteWorkshop(Long id) {
        workshopRepository.deleteById(id);
    }

    public void incrementSeatsFilled(Workshop workshop) {
        if (workshop.getCapacity() != null && workshop.getSeatsFilled() >= workshop.getCapacity()) {
            throw new RuntimeException("Workshop is fully booked");
        }
        workshop.setSeatsFilled(workshop.getSeatsFilled() + 1);
        workshopRepository.save(workshop);
    }

    public void decrementSeatsFilled(Workshop workshop) {
        if (workshop.getSeatsFilled() > 0) {
            workshop.setSeatsFilled(workshop.getSeatsFilled() - 1);
            workshopRepository.save(workshop);
        }
    }
}
