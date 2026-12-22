package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.RoomAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RoomAllocationRepository extends JpaRepository<RoomAllocation, Long> {
 List<RoomAllocation> findByScheduledExamId(Long scheduledExamId);
}
