package com.srikar_dev.ExamSchedulerResourceManager.controller;

import com.srikar_dev.ExamSchedulerResourceManager.entity.*;
import com.srikar_dev.ExamSchedulerResourceManager.repository.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class AdminApiController {
    public record StudentRequest(@NotBlank String studentNumber,@NotBlank String fullName,String email,String department,String semester,Boolean active){}
    public record ExamRequest(@NotBlank String examCode,@NotBlank String title,String department,String semester,@Positive int durationMinutes,Boolean active){}
    public record FacultyRequest(@NotBlank String employeeCode,@NotBlank String fullName,String email,String department,Boolean active){}
    public record RoomRequest(@NotBlank String roomCode,String building,@Positive int capacity,String roomType,String notes,Boolean active){}
    public record SlotRequest(@NotNull LocalDate slotDate,@NotNull LocalTime startTime,@NotNull LocalTime endTime,String label,Boolean active){}

    private final StudentRepository students; private final ExamRepository exams;
    private final FacultyRepository faculty; private final RoomRepository rooms;
    private final TimeSlotRepository slots; private final StudentExamRepository registrations;
    public AdminApiController(StudentRepository students,ExamRepository exams,FacultyRepository faculty,
        RoomRepository rooms,TimeSlotRepository slots,StudentExamRepository registrations){
        this.students=students;this.exams=exams;this.faculty=faculty;this.rooms=rooms;this.slots=slots;this.registrations=registrations;
    }

    @GetMapping("/students") public List<Student> students(){return students.findAll();}
    @PostMapping("/students") public ResponseEntity<Student> createStudent(@Valid @RequestBody StudentRequest r){
        Student s=Student.builder().studentNumber(r.studentNumber()).fullName(r.fullName()).email(r.email()).department(r.department()).semester(r.semester()).active(r.active()==null||r.active()).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(students.save(s));
    }

    @GetMapping("/exams") public List<Exam> exams(){return exams.findAll();}
    @PostMapping("/exams") public ResponseEntity<Exam> createExam(@Valid @RequestBody ExamRequest r){
        Exam e=Exam.builder().examCode(r.examCode()).title(r.title()).department(r.department()).semester(r.semester()).durationMinutes(r.durationMinutes()).active(r.active()==null||r.active()).build();
        return ResponseEntity.status(HttpStatus.CREATED).body(exams.save(e));
    }

    @GetMapping("/faculty") public List<Faculty> faculty(){return faculty.findAll();}
    @PostMapping("/faculty") public ResponseEntity<Faculty> createFaculty(@Valid @RequestBody FacultyRequest r){
        return ResponseEntity.status(HttpStatus.CREATED).body(faculty.save(Faculty.builder().employeeCode(r.employeeCode()).fullName(r.fullName()).email(r.email()).department(r.department()).active(r.active()==null||r.active()).build()));
    }

    @GetMapping("/rooms") public List<Room> rooms(){return rooms.findAll();}
    @PostMapping("/rooms") public ResponseEntity<Room> createRoom(@Valid @RequestBody RoomRequest r){
        return ResponseEntity.status(HttpStatus.CREATED).body(rooms.save(Room.builder().roomCode(r.roomCode()).building(r.building()).capacity(r.capacity()).roomType(r.roomType()).notes(r.notes()).active(r.active()==null||r.active()).build()));
    }

    @GetMapping("/time-slots") public List<TimeSlot> slots(){return slots.findAll();}
    @PostMapping("/time-slots") public ResponseEntity<TimeSlot> createSlot(@Valid @RequestBody SlotRequest r){
        if(r.endTime()==null||!r.endTime().isAfter(r.startTime())) throw new IllegalArgumentException("End time must be after start time");
        return ResponseEntity.status(HttpStatus.CREATED).body(slots.save(TimeSlot.builder().slotDate(r.slotDate()).startTime(r.startTime()).endTime(r.endTime()).label(r.label()).active(r.active()==null||r.active()).build()));
    }

    public record RegistrationRequest(@NotNull Long studentId,@NotNull Long examId){}
    @GetMapping("/registrations") public List<StudentExam> registrations(){return registrations.findAll();}
    @PostMapping("/registrations") public ResponseEntity<StudentExam> register(@Valid @RequestBody RegistrationRequest r){
        if(registrations.findByStudentIdAndExamId(r.studentId(),r.examId()).isPresent()) throw new IllegalArgumentException("Duplicate student-exam registration");
        Student s=students.findById(r.studentId()).orElseThrow(); Exam e=exams.findById(r.examId()).orElseThrow();
        return ResponseEntity.status(HttpStatus.CREATED).body(registrations.save(StudentExam.builder().student(s).exam(e).status("REGISTERED").build()));
    }
    @DeleteMapping("/registrations/{id}") public ResponseEntity<Void> removeRegistration(@PathVariable Long id){registrations.deleteById(id);return ResponseEntity.noContent().build();}
}
