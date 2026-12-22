package com.srikar_dev.ExamSchedulerResourceManager.scheduler;

import org.junit.jupiter.api.Test;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class GraphColoringTest {
    private final GraphColoring coloring=new GraphColoring();

    @Test void adjacentExamsUseDifferentSlots() {
        Map<Long,Set<Long>> graph=Map.of(1L,new HashSet<>(Set.of(2L)),2L,new HashSet<>(Set.of(1L)));
        var result=coloring.welshPowell(graph);
        assertNotEquals(result.colors().get(1L),result.colors().get(2L));
        coloring.validate(result.colors(),graph);
    }

    @Test void unconnectedExamsMayShareSlot() {
        Map<Long,Set<Long>> graph=Map.of(1L,new HashSet<>(),2L,new HashSet<>());
        var result=coloring.welshPowell(graph);
        assertEquals(result.colors().get(1L),result.colors().get(2L));
    }

    @Test void completeGraphUsesDistinctSlots() {
        Map<Long,Set<Long>> graph=new LinkedHashMap<>();
        graph.put(1L,new HashSet<>(Set.of(2L,3L)));
        graph.put(2L,new HashSet<>(Set.of(1L,3L)));
        graph.put(3L,new HashSet<>(Set.of(1L,2L)));
        var result=coloring.welshPowell(graph);
        assertEquals(3,result.colorsUsed());
        assertEquals(Set.of(0,1,2),new HashSet<>(result.colors().values()));
        coloring.validate(result.colors(),graph);
    }

    @Test void orderingIsDeterministicForEqualDegrees() {
        Map<Long,Set<Long>> graph=new LinkedHashMap<>();
        graph.put(20L,new HashSet<>());
        graph.put(10L,new HashSet<>());
        var first=coloring.welshPowell(graph);
        var second=coloring.welshPowell(graph);
        assertEquals(List.of(10L,20L),first.ordering());
        assertEquals(first.ordering(),second.ordering());
    }

    @Test void emptyGraphHasNoColors() {
        var result=coloring.welshPowell(Collections.emptyMap());
        assertTrue(result.colors().isEmpty());
        assertEquals(0,result.colorsUsed());
    }

    @Test void validatorRejectsCorruptedColoring() {
        Map<Long,Set<Long>> graph=new LinkedHashMap<>();
        graph.put(1L,new HashSet<>(Set.of(2L)));
        graph.put(2L,new HashSet<>(Set.of(1L)));
        Map<Long,Integer> corrupted=new HashMap<>();
        corrupted.put(1L,0); corrupted.put(2L,0);
        assertThrows(IllegalStateException.class,() -> coloring.validate(corrupted,graph));
    }
}
