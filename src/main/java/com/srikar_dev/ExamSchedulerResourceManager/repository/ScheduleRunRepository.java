package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.ScheduleRun;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ScheduleRunRepository extends JpaRepository<ScheduleRun, Long> {
 Optional<ScheduleRun> findFirstByPublishedTrueOrderByPublishedAtDesc();
 Optional<ScheduleRun> findFirstByOrderByCreatedAtDesc();
}
