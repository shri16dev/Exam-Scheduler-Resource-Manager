package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.StudentSeatAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface StudentSeatAllocationRepository extends JpaRepository<StudentSeatAllocation, Long> {
 List<StudentSeatAllocation> findByScheduledExamId(Long scheduledExamId);
}
