package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.ScheduledExam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface ScheduledExamRepository extends JpaRepository<ScheduledExam, Long> {
 List<ScheduledExam> findByScheduleRunIdOrderByStartTimeAscExamExamCodeAsc(Long runId);
}
