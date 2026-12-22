package com.srikar_dev.ExamSchedulerResourceManager.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity @Table(name="room_allocations", uniqueConstraints=@UniqueConstraint(columnNames={"scheduled_exam_id","room_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class RoomAllocation {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="scheduled_exam_id", nullable=false)
    private ScheduledExam scheduledExam;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="room_id", nullable=false)
    private Room room;
    @Column(name="allocated_capacity", nullable=false)
    private int allocatedCapacity;
}
