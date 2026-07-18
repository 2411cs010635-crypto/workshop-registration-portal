package com.workshop.portal.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "workshops")
public class Workshop {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Title is required")
    private String title;

    @Column(length = 2000)
    private String description;

    private String instructor;

    @NotNull
    private LocalDate workshopDate;

    private String venue;

    @NotNull(message = "Fee is required")
    private BigDecimal fee;

    private Integer capacity;

    @Column(name = "seats_filled")
    private Integer seatsFilled = 0;

    @Enumerated(EnumType.STRING)
    private WorkshopStatus status = WorkshopStatus.UPCOMING;

    @OneToMany(mappedBy = "workshop", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<Registration> registrations;

    public enum WorkshopStatus {
        UPCOMING, ONGOING, COMPLETED, CANCELLED
    }

    public Workshop() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getInstructor() { return instructor; }
    public void setInstructor(String instructor) { this.instructor = instructor; }

    public LocalDate getWorkshopDate() { return workshopDate; }
    public void setWorkshopDate(LocalDate workshopDate) { this.workshopDate = workshopDate; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public BigDecimal getFee() { return fee; }
    public void setFee(BigDecimal fee) { this.fee = fee; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public Integer getSeatsFilled() { return seatsFilled; }
    public void setSeatsFilled(Integer seatsFilled) { this.seatsFilled = seatsFilled; }

    public WorkshopStatus getStatus() { return status; }
    public void setStatus(WorkshopStatus status) { this.status = status; }
}
