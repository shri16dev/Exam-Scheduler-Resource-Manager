package com.srikar_dev.ExamSchedulerResourceManager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="rooms")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Room {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(name="room_code", nullable=false, unique=true, length=50)
    private String roomCode;
    @Column(length=100)
    private String building;
    @Column(nullable=false)
    private int capacity;
    @Column(name="room_type", length=100)
    private String roomType;
    @Column(length=500)
    private String notes;
    @Column(nullable=false)
    private boolean active=true;
    @Column(name="created_at", nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @Column(name="updated_at", nullable=false)
    private LocalDateTime updatedAt;
    @PrePersist void onCreate(){ createdAt=updatedAt=LocalDateTime.now(); }
    @PreUpdate void onUpdate(){ updatedAt=LocalDateTime.now(); }
}
