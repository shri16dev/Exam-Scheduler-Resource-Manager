package com.srikar_dev.ExamSchedulerResourceManager.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="student_seat_allocations",
 uniqueConstraints={@UniqueConstraint(columnNames={"scheduled_exam_id","student_id"}),
 @UniqueConstraint(columnNames={"scheduled_exam_id","room_id","seat_number"})})
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class StudentSeatAllocation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="scheduled_exam_id", nullable=false)
    private ScheduledExam scheduledExam;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="student_id", nullable=false)
    private Student student;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="room_id", nullable=false)
    private Room room;
    @Column(name="seat_number", nullable=false, length=20)
    private String seatNumber;
}
