package com.srikar_dev.ExamSchedulerResourceManager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity @Table(name="student_exams", uniqueConstraints=@UniqueConstraint(columnNames={"student_id","exam_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentExam {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="exam_id", nullable=false)
    private Exam exam;
    @Column(nullable=false, length=20)
    private String status="REGISTERED";
    @Column(name="created_at", nullable=false, updatable=false)
    private LocalDateTime createdAt;
    @PrePersist void onCreate(){ createdAt=LocalDateTime.now(); }
}
