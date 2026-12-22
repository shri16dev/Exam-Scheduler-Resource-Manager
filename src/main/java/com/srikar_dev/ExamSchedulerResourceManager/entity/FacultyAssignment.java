package com.srikar_dev.ExamSchedulerResourceManager.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="faculty_assignments", uniqueConstraints=@UniqueConstraint(columnNames={"scheduled_exam_id","faculty_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class FacultyAssignment {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="scheduled_exam_id", nullable=false)
    private ScheduledExam scheduledExam;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="faculty_id", nullable=false)
    private Faculty faculty;
    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="room_id")
    private Room room;
}
