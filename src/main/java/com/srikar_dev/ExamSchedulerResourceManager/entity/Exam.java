package com.srikar_dev.ExamSchedulerResourceManager.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity @Table(name="exams")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Exam {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="exam_code", nullable=false, unique=true, length=50)
    private String examCode;
    @Column(nullable=false, length=180)
    private String title;
    @Column(length=100)
    private String department;
    @Column(length=50)
    private String semester;
    @Column(name="duration_minutes", nullable=false)
    private int durationMinutes;
    @Column(nullable=false)
    private boolean active=true;
    @Column(name="created_at", nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ createdAt=updatedAt=LocalDateTime.now(); }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
