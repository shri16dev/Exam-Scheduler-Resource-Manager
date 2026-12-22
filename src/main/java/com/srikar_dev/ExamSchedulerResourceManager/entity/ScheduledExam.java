package com.srikar_dev.ExamSchedulerResourceManager.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalTime;

@Entity @Table(name="scheduled_exams", uniqueConstraints=@UniqueConstraint(columnNames={"schedule_run_id","exam_id"}))
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class ScheduledExam {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="schedule_run_id", nullable=false)
    private ScheduleRun scheduleRun;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="exam_id", nullable=false)
    private Exam exam;
    @ManyToOne(fetch=FetchType.LAZY, optional=false)
    @JoinColumn(name="slot_id", nullable=false)
    private TimeSlot slot;
    @Column(name="candidate_count", nullable=false)
    private int candidateCount;
    @Column(name="start_time", nullable=false)
    private LocalTime startTime;
    @Column(name="end_time", nullable=false)
    private LocalTime endTime;
}
