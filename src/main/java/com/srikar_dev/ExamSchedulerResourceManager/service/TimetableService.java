package com.srikar_dev.ExamSchedulerResourceManager.service;

import com.srikar_dev.ExamSchedulerResourceManager.dto.GenerationResult;
import com.srikar_dev.ExamSchedulerResourceManager.entity.*;
import com.srikar_dev.ExamSchedulerResourceManager.repository.*;
import com.srikar_dev.ExamSchedulerResourceManager.scheduler.GraphColoring;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class TimetableService {
    private final ExamRepository examRepository;
    private final StudentExamRepository studentExamRepository;
    private final TimeSlotRepository slotRepository;
    private final RoomRepository roomRepository;
    private final FacultyRepository facultyRepository;
    private final ScheduleRunRepository runRepository;
    private final ScheduledExamRepository scheduledExamRepository;
    private final RoomAllocationRepository roomAllocationRepository;
    private final StudentSeatAllocationRepository seatRepository;
    private final FacultyAssignmentRepository facultyAssignmentRepository;
    private final GraphColoring graphColoring = new GraphColoring();

    public TimetableService(ExamRepository examRepository, StudentExamRepository studentExamRepository,
                            TimeSlotRepository slotRepository, RoomRepository roomRepository,
                            FacultyRepository facultyRepository, ScheduleRunRepository runRepository,
                            ScheduledExamRepository scheduledExamRepository,
                            RoomAllocationRepository roomAllocationRepository,
                            StudentSeatAllocationRepository seatRepository,
                            FacultyAssignmentRepository facultyAssignmentRepository) {
        this.examRepository=examRepository; this.studentExamRepository=studentExamRepository;
        this.slotRepository=slotRepository; this.roomRepository=roomRepository;
        this.facultyRepository=facultyRepository; this.runRepository=runRepository;
        this.scheduledExamRepository=scheduledExamRepository; this.roomAllocationRepository=roomAllocationRepository;
        this.seatRepository=seatRepository; this.facultyAssignmentRepository=facultyAssignmentRepository;
    }

    @Transactional
    public GenerationResult generate(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Start date must be present and not after end date");
        }
        ScheduleRun run = runRepository.save(ScheduleRun.builder()
            .status("DRAFT").published(false).startDate(startDate).endDate(endDate).build());

        List<String> warnings=new ArrayList<>(), errors=new ArrayList<>();
        List<Exam> eligible=examRepository.findAll().stream()
            .filter(Exam::isActive)
            .filter(exam -> {
                long c=studentExamRepository.countByExamIdAndStatus(exam.getId(),"REGISTERED");
                if(c==0) warnings.add("Exam " + exam.getExamCode() + " has zero registered students and was excluded.");
                return c>0;
            }).toList();

        if (eligible.isEmpty()) errors.add("No active exams with registered students are eligible for scheduling.");
        List<TimeSlot> slots=slotRepository.findByActiveTrueAndSlotDateBetweenOrderBySlotDateAscStartTimeAsc(startDate,endDate);
        if(slots.isEmpty()) errors.add("No active time slots are configured for the selected date range.");

        for (Exam exam : eligible) {
            if(exam.getDurationMinutes()<=0) errors.add("Exam " + exam.getExamCode() + " has an invalid duration.");
            if(!slots.stream().anyMatch(s -> Duration.between(s.getStartTime(),s.getEndTime()).toMinutes() >= exam.getDurationMinutes()))
                errors.add("No eligible time slot can accommodate the " + exam.getDurationMinutes() + "-minute exam " + exam.getExamCode() + ".");
        }
        for (StudentExam registration : studentExamRepository.findAll()) {
            if(!registration.getStudent().isActive() || !registration.getExam().isActive())
                errors.add("Registration " + registration.getId() + " contains an inactive student or exam.");
        }

        Map<Long,Set<Long>> adjacency=new HashMap<>();
        for(Exam exam:eligible) adjacency.put(exam.getId(),new HashSet<>());
        for(int i=0;i<eligible.size();i++) {
            Exam a=eligible.get(i);
            Set<Long> aStudents=studentExamRepository.findByExamIdAndStatus(a.getId(),"REGISTERED").stream()
                .map(r->r.getStudent().getId()).collect(Collectors.toSet());
            for(int j=i+1;j<eligible.size();j++) {
                Exam b=eligible.get(j);
                Set<Long> bStudents=studentExamRepository.findByExamIdAndStatus(b.getId(),"REGISTERED").stream()
                    .map(r->r.getStudent().getId()).collect(Collectors.toSet());
                Set<Long> shared=new HashSet<>(aStudents); shared.retainAll(bStudents);
                if(!shared.isEmpty()) {
                    adjacency.get(a.getId()).add(b.getId());
                    adjacency.get(b.getId()).add(a.getId());
                    warnings.add("Exams " + a.getExamCode() + " and " + b.getExamCode() +
                        " share " + shared.size() + " student(s) and will use different slots.");
                }
            }
        }

        GraphColoring.Result colored=graphColoring.welshPowell(adjacency);
        if(!slots.isEmpty()) {
            Set<Integer> used=colored.colors().values().stream().collect(Collectors.toSet());
            int maxSlotIndex=slots.size()-1;
            for(Integer color:used) if(color>maxSlotIndex)
                errors.add("Welsh-Powell requires " + (Collections.max(colored.colors().values())+1) +
                    " slots, but only " + slots.size() + " active slots are available.");
        }
        if(!errors.isEmpty()) return persistFailure(run,errors,warnings,colored);

        graphColoring.validate(colored.colors(),adjacency);
        List<Room> rooms=roomRepository.findByActiveTrueOrderByCapacityAscRoomCodeAsc();
        List<Faculty> faculty=facultyRepository.findAll().stream().filter(Faculty::isActive).toList();
        if(rooms.isEmpty()) errors.add("No active rooms are configured.");
        if(faculty.isEmpty()) errors.add("No active faculty are configured.");
        if(!errors.isEmpty()) return persistFailure(run,errors,warnings,colored);

        Map<Integer,List<TimeSlot>> slotsByColor=new HashMap<>();
        for(int color: colored.colors().values().stream().collect(Collectors.toSet())) {
            slotsByColor.put(color,new ArrayList<>());
        }
        for(var e:colored.colors().entrySet()) {
            Integer color=e.getValue();
            for(TimeSlot slot:slots) slotsByColor.computeIfAbsent(color,k->new ArrayList<>()).add(slot);
        }

        int roomCount=0, facultyCount=0, seatCount=0, candidateTotal=0;
        List<ScheduledExam> scheduled=new ArrayList<>();
        Map<Faculty,Map<TimeSlot,Integer>> facultyOccupancy=new HashMap<>();

        for(Exam exam:eligible) {
            int candidateCount=(int)studentExamRepository.countByExamIdAndStatus(exam.getId(),"REGISTERED");
            candidateTotal+=candidateCount;
            Integer color=colored.colors().get(exam.getId());
            TimeSlot chosen=null;
            for(TimeSlot slot:slots) {
                if(color == null) break;
                long duration=Duration.between(slot.getStartTime(),slot.getEndTime()).toMinutes();
                if(duration>=exam.getDurationMinutes()) {
                    chosen=slot; break;
                }
            }
            // Map each graph color to the next distinct slot, preserving chronological eligibility.
            if(chosen==null) continue;
            int distinctIndex=Math.min(color,slots.size()-1);
            chosen=slots.get(distinctIndex);
            if(Duration.between(chosen.getStartTime(),chosen.getEndTime()).toMinutes()<exam.getDurationMinutes())
                errors.add("Exam " + exam.getExamCode() + " cannot fit in assigned slot " + chosen.getLabel());
            if(!errors.isEmpty()) continue;

            LocalTime end=chosen.getStartTime().plusMinutes(exam.getDurationMinutes());
            ScheduledExam se=scheduledExamRepository.save(ScheduledExam.builder()
                .scheduleRun(run).exam(exam).slot(chosen).candidateCount(candidateCount)
                .startTime(chosen.getStartTime()).endTime(end).build());
            scheduled.add(se);

            int remaining=candidateCount;
            List<RoomAllocation> allocations=new ArrayList<>();
            for(Room room:rooms) {
                boolean roomFree=true;
                for(ScheduledExam prior:scheduled) {
                    if(prior.getId().equals(se.getId())) continue;
                    for(RoomAllocation ra:roomAllocationRepository.findByScheduledExamId(prior.getId())) {
                        if(ra.getRoom().getId().equals(room.getId())
                            && intervalsOverlap(se.getStartTime(),se.getEndTime(),prior.getStartTime(),prior.getEndTime()))
                            roomFree=false;
                    }
                }
                if(roomFree && remaining>0) {
                    int allocation=Math.min(room.getCapacity(),remaining);
                    RoomAllocation ra=roomAllocationRepository.save(RoomAllocation.builder()
                        .scheduledExam(se).room(room).allocatedCapacity(allocation).build());
                    allocations.add(ra); remaining-=allocation; roomCount++;
                }
            }
            if(remaining>0) {
                int available=rooms.stream().mapToInt(Room::getCapacity).sum();
                errors.add("Exam " + exam.getExamCode() + " has " + candidateCount +
                    " registered students, but only " + available + " usable room seats are available (" +
                    remaining + " short).");
                continue;
            }

            List<StudentExam> registrations=studentExamRepository.findByExamIdAndStatus(exam.getId(),"REGISTERED");
            int nextSeat=1;
            Iterator<StudentExam> registrationIterator=registrations.iterator();
            for(RoomAllocation ra:allocations) {
                for(int i=0;i<ra.getAllocatedCapacity() && registrationIterator.hasNext();i++) {
                    StudentExam registration=registrationIterator.next();
                    seatRepository.save(StudentSeatAllocation.builder()
                        .scheduledExam(se).student(registration.getStudent()).room(ra.getRoom())
                        .seatNumber("S" + nextSeat++).build());
                    seatCount++;
                }
            }
            int required=allocations.size();
            int assigned=0;
            for(RoomAllocation ra:allocations) {
                Faculty available=null;
                for(Faculty f:faculty) {
                    boolean occupied=facultyAssignmentRepository.findAll().stream().anyMatch(a ->
                        a.getFaculty().getId().equals(f.getId()) &&
                        intervalsOverlap(se.getStartTime(),se.getEndTime(),
                            a.getScheduledExam().getStartTime(),a.getScheduledExam().getEndTime()));
                    if(!occupied) { available=f; break; }
                }
                if(available==null) break;
                facultyAssignmentRepository.save(FacultyAssignment.builder()
                    .scheduledExam(se).faculty(available).room(ra.getRoom()).build());
                assigned++; facultyCount++;
            }
            if(assigned<required)
                errors.add("Exam " + exam.getExamCode() + " requires " + required +
                    " invigilators, but only " + assigned + " additional faculty are available.");
        }

        if(!errors.isEmpty()) return persistFailure(run,errors,warnings,colored);
        graphColoring.validate(colored.colors(),adjacency);
        run.setStatus("SUCCESS"); run.setDiagnostics("Generated successfully");
        run=runRepository.save(run);
        return GenerationResult.success(run.getId(),scheduled.size(),candidateTotal,colored.colorsUsed(),
            roomCount,facultyCount,seatCount,warnings);
    }

    private GenerationResult persistFailure(ScheduleRun run,List<String> errors,List<String>warnings,GraphColoring.Result colored) {
        run.setStatus("FAILED");
        run.setDiagnostics(String.join("\n",errors));
        run=runRepository.save(run);
        return GenerationResult.failed(run.getId(),0,0,colored.colorsUsed(),0,0,0,warnings,errors);
    }

    private boolean intervalsOverlap(LocalTime aStart,LocalTime aEnd,LocalTime bStart,LocalTime bEnd) {
        return aStart.isBefore(bEnd) && bStart.isBefore(aEnd);
    }

    @Transactional
    public void publish(Long runId) {
        ScheduleRun run=runRepository.findById(runId).orElseThrow(() -> new NoSuchElementException("Timetable not found: " + runId));
        if(!"SUCCESS".equals(run.getStatus())) throw new IllegalStateException("Only successful timetable drafts can be published");
        for(ScheduleRun published:runRepository.findAll()) {
            if(published.isPublished()) { published.setPublished(false); published.setPublishedAt(null); runRepository.save(published); }
        }
        run.setPublished(true); run.setStatus("PUBLISHED"); run.setPublishedAt(LocalDateTime.now());
        runRepository.save(run);
    }

    @Transactional
    public void unpublish(Long runId) {
        ScheduleRun run=runRepository.findById(runId).orElseThrow(() -> new NoSuchElementException("Timetable not found: " + runId));
        run.setPublished(false); run.setPublishedAt(null);
        runRepository.save(run);
    }
}
