package com.srikar_dev.ExamSchedulerResourceManager.controller;

import com.srikar_dev.ExamSchedulerResourceManager.dto.GenerationResult;
import com.srikar_dev.ExamSchedulerResourceManager.entity.*;
import com.srikar_dev.ExamSchedulerResourceManager.repository.*;
import com.srikar_dev.ExamSchedulerResourceManager.service.TimetableService;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.time.*;
import java.util.*;

@Controller
public class AdminController {
    private final StudentRepository students; private final ExamRepository exams;
    private final FacultyRepository faculty; private final RoomRepository rooms;
    private final TimeSlotRepository slots; private final StudentExamRepository registrations;
    private final ScheduleRunRepository runs; private final ScheduledExamRepository scheduled;
    private final RoomAllocationRepository roomAllocations; private final FacultyAssignmentRepository assignments;
    private final TimetableService timetableService;

    public AdminController(StudentRepository students, ExamRepository exams, FacultyRepository faculty,
        RoomRepository rooms, TimeSlotRepository slots, StudentExamRepository registrations,
        ScheduleRunRepository runs, ScheduledExamRepository scheduled, RoomAllocationRepository roomAllocations,
        FacultyAssignmentRepository assignments, TimetableService timetableService) {
        this.students=students; this.exams=exams; this.faculty=faculty; this.rooms=rooms;
        this.slots=slots; this.registrations=registrations; this.runs=runs; this.scheduled=scheduled;
        this.roomAllocations=roomAllocations; this.assignments=assignments; this.timetableService=timetableService;
    }

    @GetMapping("/")
    public String dashboard(Model model){
        model.addAttribute("studentCount",students.count());
        model.addAttribute("examCount",exams.count());
        model.addAttribute("facultyCount",faculty.count());
        model.addAttribute("roomCount",rooms.count());
        model.addAttribute("registrationCount",registrations.count());
        model.addAttribute("latestRun",runs.findFirstByOrderByCreatedAtDesc().orElse(null));
        return "dashboard";
    }

    @GetMapping("/students")
    public String students(Model model,@RequestParam(required=false) String q){
        model.addAttribute("items",q==null||q.isBlank()?students.findAll():
            students.findByFullNameContainingIgnoreCaseOrStudentNumberContainingIgnoreCase(q,q));
        model.addAttribute("item",new Student()); return "students";
    }
    @PostMapping("/students")
    public String saveStudent(Student student, RedirectAttributes ra){
        if(student.getStudentNumber()==null||student.getStudentNumber().isBlank()) ra.addFlashAttribute("error","Student number is required");
        else students.save(student);
        return "redirect:/students";
    }
    @PostMapping("/students/{id}/deactivate")
    public String deactivateStudent(@PathVariable Long id){ students.findById(id).ifPresent(s->s.setActive(false)); students.findById(id).ifPresent(students::save); return "redirect:/students"; }
    @PostMapping("/students/{id}/delete")
    public String deleteStudent(@PathVariable Long id,RedirectAttributes ra){
        if(registrations.findByStudentId(id).isEmpty()) { students.deleteById(id); ra.addFlashAttribute("success","Student deleted"); }
        else ra.addFlashAttribute("error","Student has registrations and cannot be deleted");
        return "redirect:/students";
    }

    @GetMapping("/exams")
    public String exams(Model model){ model.addAttribute("items",exams.findAll()); model.addAttribute("item",new Exam()); return "exams"; }
    @PostMapping("/exams")
    public String saveExam(Exam exam,RedirectAttributes ra){
        if(exam.getDurationMinutes()<=0){ra.addFlashAttribute("error","Duration must be positive");}
        else exams.save(exam);
        return "redirect:/exams";
    }
    @PostMapping("/exams/{id}/deactivate")
    public String deactivateExam(@PathVariable Long id){ exams.findById(id).ifPresent(e->{e.setActive(false); exams.save(e);}); return "redirect:/exams"; }

    @GetMapping("/faculty")
    public String faculty(Model model){ model.addAttribute("items",faculty.findAll()); model.addAttribute("item",new Faculty()); return "faculty"; }
    @PostMapping("/faculty")
    public String saveFaculty(Faculty f){ faculty.save(f); return "redirect:/faculty"; }
    @PostMapping("/faculty/{id}/deactivate")
    public String deactivateFaculty(@PathVariable Long id){ faculty.findById(id).ifPresent(f->{f.setActive(false); faculty.save(f);}); return "redirect:/faculty"; }

    @GetMapping("/rooms")
    public String rooms(Model model){ model.addAttribute("items",rooms.findAll()); model.addAttribute("item",new Room()); return "rooms"; }
    @PostMapping("/rooms")
    public String saveRoom(Room r,RedirectAttributes ra){
        if(r.getCapacity()<=0) ra.addFlashAttribute("error","Capacity must be positive"); else rooms.save(r);
        return "redirect:/rooms";
    }
    @PostMapping("/rooms/{id}/deactivate")
    public String deactivateRoom(@PathVariable Long id){ rooms.findById(id).ifPresent(r->{r.setActive(false); rooms.save(r);}); return "redirect:/rooms"; }

    @GetMapping("/slots")
    public String slots(Model model){ model.addAttribute("items",slots.findAll()); model.addAttribute("item",new TimeSlot()); return "slots"; }
    @PostMapping("/slots")
    public String saveSlot(TimeSlot slot,RedirectAttributes ra){
        if(slot.getEndTime()==null||slot.getStartTime()==null||!slot.getEndTime().isAfter(slot.getStartTime()))
            ra.addFlashAttribute("error","End time must be after start time");
        else slots.save(slot);
        return "redirect:/slots";
    }

    @GetMapping("/registrations")
    public String registrations(Model model){
        model.addAttribute("items",registrations.findAll());
        model.addAttribute("students",students.findAll());
        model.addAttribute("exams",exams.findAll());
        return "registrations";
    }
    @PostMapping("/registrations")
    public String register(@RequestParam Long studentId,@RequestParam Long examId,RedirectAttributes ra){
        if(registrations.findByStudentIdAndExamId(studentId,examId).isPresent()) ra.addFlashAttribute("error","Duplicate registration");
        else if(students.findById(studentId).isPresent()&&exams.findById(examId).isPresent()) {
            StudentExam r=StudentExam.builder().student(students.findById(studentId).orElseThrow()).exam(exams.findById(examId).orElseThrow()).status("REGISTERED").build();
            registrations.save(r); ra.addFlashAttribute("success","Student registered");
        }
        return "redirect:/registrations";
    }
    @PostMapping("/registrations/{id}/delete")
    public String removeRegistration(@PathVariable Long id){ registrations.deleteById(id); return "redirect:/registrations"; }

    @GetMapping("/timetable/generate")
    public String generatePage(Model model){
        model.addAttribute("latestRun",runs.findFirstByOrderByCreatedAtDesc().orElse(null));
        model.addAttribute("startDate",LocalDate.now());
        model.addAttribute("endDate",LocalDate.now().plusDays(7));
        return "generate";
    }
    @PostMapping("/timetable/generate")
    public String generate(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
                           @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate,
                           RedirectAttributes ra){
        GenerationResult result=timetableService.generate(startDate,endDate);
        ra.addFlashAttribute("result",result);
        ra.addFlashAttribute(result.blockingErrors()!=null&&!result.blockingErrors().isEmpty()?"error":"success",
            result.status()+" timetable run "+result.scheduleRunId());
        return "redirect:/timetable/generate";
    }
    @GetMapping("/timetable")
    public String timetable(Model model,@RequestParam(required=false) Long id){
        ScheduleRun run=id==null?runs.findFirstByPublishedTrueOrderByPublishedAtDesc().orElse(runs.findFirstByOrderByCreatedAtDesc().orElse(null)):runs.findById(id).orElse(null);
        model.addAttribute("run",run);
        model.addAttribute("scheduled",run==null?List.of():scheduled.findByScheduleRunIdOrderByStartTimeAscExamExamCodeAsc(run.getId()));
        model.addAttribute("roomAllocations",roomAllocations);
        model.addAttribute("assignments",assignments);
        return "timetable";
    }
    @PostMapping("/timetable/{id}/publish")
    public String publish(@PathVariable Long id,RedirectAttributes ra){
        try{ timetableService.publish(id); ra.addFlashAttribute("success","Timetable published"); }
        catch(RuntimeException ex){ ra.addFlashAttribute("error",ex.getMessage()); }
        return "redirect:/timetable?id="+id;
    }
    @PostMapping("/timetable/{id}/unpublish")
    public String unpublish(@PathVariable Long id){ timetableService.unpublish(id); return "redirect:/timetable?id="+id; }

    @GetMapping("/timetable/{id}/export.csv")
    public void exportCsv(@PathVariable Long id,HttpServletResponse response) throws IOException{
        ScheduleRun run=runs.findById(id).orElseThrow();
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition","attachment; filename=timetable-"+id+".csv");
        var writer=response.getWriter();
        writer.println("Date,Start,End,Exam,Code,Candidates,Rooms,Invigilators");
        for(ScheduledExam se:scheduled.findByScheduleRunIdOrderByStartTimeAscExamExamCodeAsc(id)){
            String roomsText=roomAllocations.findByScheduledExamId(se.getId()).stream().map(a->a.getRoom().getRoomCode()).reduce((a,b)->a+";"+b).orElse("");
            String facultyText=assignments.findByScheduledExamId(se.getId()).stream().map(a->a.getFaculty().getFullName()).reduce((a,b)->a+";"+b).orElse("");
            writer.printf("%s,%s,%s,%s,%s,%d,%s,%s%n",
                se.getSlot().getSlotDate(),se.getStartTime(),se.getEndTime(),se.getExam().getTitle(),se.getExam().getExamCode(),se.getCandidateCount(),roomsText,facultyText);
        }
    }
}
