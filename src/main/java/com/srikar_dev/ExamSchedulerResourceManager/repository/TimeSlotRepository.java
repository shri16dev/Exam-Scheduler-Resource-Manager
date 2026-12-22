package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.TimeSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;
public interface TimeSlotRepository extends JpaRepository<TimeSlot, Long> {
 List<TimeSlot> findByActiveTrueAndSlotDateBetweenOrderBySlotDateAscStartTimeAsc(LocalDate start, LocalDate end);
}
