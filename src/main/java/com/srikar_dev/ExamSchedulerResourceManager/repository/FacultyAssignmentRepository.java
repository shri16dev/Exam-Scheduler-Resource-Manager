package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.FacultyAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface FacultyAssignmentRepository extends JpaRepository<FacultyAssignment, Long> {
 List<FacultyAssignment> findByScheduledExamId(Long scheduledExamId);
}
