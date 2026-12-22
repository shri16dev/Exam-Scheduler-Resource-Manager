package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.Exam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
public interface ExamRepository extends JpaRepository<Exam, Long> {
 Optional<Exam> findByExamCodeIgnoreCase(String examCode);
}
