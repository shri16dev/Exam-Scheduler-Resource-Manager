package com.srikar_dev.ExamSchedulerResourceManager.repository;
import com.srikar_dev.ExamSchedulerResourceManager.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
public interface StudentRepository extends JpaRepository<Student, Long> {
 Optional<Student> findByStudentNumberIgnoreCase(String studentNumber);
 List<Student> findByFullNameContainingIgnoreCaseOrStudentNumberContainingIgnoreCase(String name, String number);
}
