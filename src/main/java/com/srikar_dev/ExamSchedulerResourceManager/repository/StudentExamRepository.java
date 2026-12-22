package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.StudentExam;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StudentExamRepository extends JpaRepository<StudentExam, Long> {
 Optional<StudentExam> findByStudentIdAndExamId(Long studentId, Long examId);
 List<StudentExam> findByExamIdAndStatus(Long examId, String status);
 List<StudentExam> findByStudentId(Long studentId);
 long countByExamIdAndStatus(Long examId, String status);
}
