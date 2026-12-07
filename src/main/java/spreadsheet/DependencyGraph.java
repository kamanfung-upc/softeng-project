package spreadsheet;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DependencyGraph {
    private final Map<Coordinate, Set<Coordinate>> dependents = new HashMap<>();
    private final Map<Coordinate, Set<Coordinate>> precedents = new HashMap<>();

    public List<Coordinate> findCycle(Coordinate cell, Set<Coordinate> references) {
        
        Deque<Coordinate> path = new ArrayDeque<>();

        if (reaches(cell, references, new HashSet<>(), path)) {
            path.addLast(cell);
            return new ArrayList<>(path);
        }

        return List.of();
    }

    public void set(Coordinate cell, Set<Coordinate> references) {
        for (Coordinate precedent : precedents.getOrDefault(cell, Set.of())) {
            dependents.get(precedent).remove(cell);
        }

        precedents.put(cell, references);

        for (Coordinate reference : references) {
            dependents.computeIfAbsent(reference, c -> new HashSet<>()).add(cell);
        }
    }

    public List<Coordinate> order(Coordinate cell) {
        List<Coordinate> order = new ArrayList<>();

        visit(cell, new HashSet<>(), order);
        Collections.reverse(order);

        return order;
    }

    private boolean reaches(Coordinate current, Set<Coordinate> targets, Set<Coordinate> visited, Deque<Coordinate> path) {
        path.addLast(current);

        if (targets.contains(current)) {
            return true;
        }

        if (visited.add(current)) {
            for (Coordinate dependent : dependents.getOrDefault(current, Set.of())) {
                if (reaches(dependent, targets, visited, path)) {
                    
                    return true;
                }
            }
        }

        path.removeLast();
        return false;
    }

    private void visit(Coordinate cell, Set<Coordinate> visited, List<Coordinate> order) {
        if (visited.add(cell)) {
            for (Coordinate dependent : dependents.getOrDefault(cell, Set.of())) {
                visit(dependent, visited, order);
                
            }

            order.add(cell);
        }
    }
}
