package com.srikar_dev.ExamSchedulerResourceManager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.*;

@Entity @Table(name="time_slots")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class TimeSlot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="slot_date", nullable=false)
    private LocalDate slotDate;
    @Column(name="start_time", nullable=false)
    private LocalTime startTime;
    @Column(name="end_time", nullable=false)
    private LocalTime endTime;
    @Column(length=100)
    private String label;
    @Column(nullable=false)
    private boolean active=true;
    @Column(name="created_at", nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ createdAt=updatedAt=LocalDateTime.now(); }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
