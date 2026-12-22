package com.srikar_dev.ExamSchedulerResourceManager.scheduler;

import java.util.*;

public class GraphColoring {
    public record Result(Map<Long,Integer> colors, List<Long> ordering, int colorsUsed) {}

    public Result welshPowell(Map<Long,Set<Long>> adjacency) {
        if (adjacency == null || adjacency.isEmpty()) {
            return new Result(Collections.emptyMap(), Collections.emptyList(), 0);
        }
        List<Long> vertices = new ArrayList<>(adjacency.keySet());
        Comparator<Long> deterministic = Comparator
            .comparingInt((Long id) -> -adjacency.getOrDefault(id, Collections.emptySet()).size())
            .thenComparingLong(id -> id);
        vertices.sort(deterministic);

        Map<Long,Integer> colors = new LinkedHashMap<>();
        for (Long vertex : vertices) {
            Set<Integer> forbidden = new HashSet<>();
            for (Long neighbor : adjacency.getOrDefault(vertex, Collections.emptySet())) {
                if (colors.containsKey(neighbor)) forbidden.add(colors.get(neighbor));
            }
            int color=0;
            while (forbidden.contains(color)) color++;
            colors.put(vertex,color);
        }
        int used = colors.isEmpty()?0:Collections.max(colors.values())+1;
        return new Result(colors, vertices, used);
    }

    public void validate(Map<Long,Integer> colors, Map<Long,Set<Long>> adjacency) {
        for (var entry : adjacency.entrySet()) {
            Integer own=colors.get(entry.getKey());
            if (own == null) throw new IllegalStateException("Vertex " + entry.getKey() + " was not colored");
            for (Long neighbor : entry.getValue()) {
                if (own.equals(colors.get(neighbor))) {
                    throw new IllegalStateException("Adjacent vertices " + entry.getKey() + " and " + neighbor + " share a slot");
                }
            }
        }
    }
}
