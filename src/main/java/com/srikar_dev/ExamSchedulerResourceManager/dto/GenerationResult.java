package com.srikar_dev.ExamSchedulerResourceManager.dto;

import java.util.List;

public record GenerationResult(
    String status,
    Long scheduleRunId,
    int scheduledExamCount,
    int totalRegisteredCandidates,
    int colorsUsed,
    int roomAllocationsCount,
    int facultyAssignmentsCount,
    int studentSeatAllocationsCount,
    List<String> warnings,
    List<String> blockingErrors
) {
    public static GenerationResult success(Long id, int exams, int candidates, int colors, int rooms, int faculty, int seats, List<String> warnings) {
        return new GenerationResult("SUCCESS", id, exams, candidates, colors, rooms, faculty, seats, warnings, List.of());
    }
    public static GenerationResult failed(Long id, int exams, int candidates, int colors, int rooms, int faculty, int seats, List<String> warnings, List<String> errors) {
        return new GenerationResult("FAILED", id, exams, candidates, colors, rooms, faculty, seats, warnings, errors);
    }
}
