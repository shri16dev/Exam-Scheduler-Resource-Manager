package com.srikar_dev.ExamSchedulerResourceManager.controller;

import com.srikar_dev.ExamSchedulerResourceManager.dto.GenerationResult;
import com.srikar_dev.ExamSchedulerResourceManager.entity.ScheduleRun;
import com.srikar_dev.ExamSchedulerResourceManager.repository.ScheduleRunRepository;
import com.srikar_dev.ExamSchedulerResourceManager.service.TimetableService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/timetables")
public class TimetableApiController {
    private final TimetableService timetableService;
    private final ScheduleRunRepository runRepository;

    public TimetableApiController(TimetableService timetableService, ScheduleRunRepository runRepository) {
        this.timetableService=timetableService; this.runRepository=runRepository;
    }

    @PostMapping("/generate")
    public ResponseEntity<GenerationResult> generate(
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate startDate,
        @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate endDate) {
        GenerationResult result=timetableService.generate(startDate,endDate);
        return result.status().equals("FAILED")?ResponseEntity.badRequest().body(result):ResponseEntity.ok(result);
    }

    @GetMapping
    public List<ScheduleRun> list(){ return runRepository.findAll(); }

    @GetMapping("/{id}")
    public ScheduleRun get(@PathVariable Long id){ return runRepository.findById(id).orElseThrow(); }

    @PostMapping("/{id}/publish")
    public ResponseEntity<ScheduleRun> publish(@PathVariable Long id){
        timetableService.publish(id);
        return ResponseEntity.ok(runRepository.findById(id).orElseThrow());
    }

    @PostMapping("/{id}/unpublish")
    public ResponseEntity<ScheduleRun> unpublish(@PathVariable Long id){
        timetableService.unpublish(id);
        return ResponseEntity.ok(runRepository.findById(id).orElseThrow());
    }
}
