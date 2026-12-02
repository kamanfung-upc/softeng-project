package spreadsheet;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Spreadsheet {
    private final Map<Coordinate, Cell> cells = new HashMap<>();
    private final Map<Coordinate, Set<Coordinate>> dependents = new HashMap<>();

    public Cell getCell(Coordinate coordinate) {
        return cells.get(coordinate);
    }

    public Collection<Cell> getCells() {
        return cells.values();
    }

    public void setContent(Coordinate coordinate, Content content) {
        Set<Coordinate> references = content.getReferences();
        Deque<Coordinate> cycle = new ArrayDeque<>();

        if (findCycle(coordinate, references, new HashSet<>(), cycle)) {
            cycle.addLast(coordinate);
            List<String> names = cycle.stream().map(Coordinate::toString).toList();
            throw new SpreadsheetException("Circular dependency: " + String.join(" -> ", names));
        }

        for (Set<Coordinate> set : dependents.values()) {
            set.remove(coordinate);
        }

        for (Coordinate reference : references) {
            dependents.computeIfAbsent(reference, c -> new HashSet<>()).add(coordinate);
        }

        cells.computeIfAbsent(coordinate, Cell::new).setContent(content);

        for (Coordinate dependent : computeOrder(coordinate)) {
            getContent(dependent).compute(this);
        }
    }

    private boolean findCycle(Coordinate current, Set<Coordinate> targets, Set<Coordinate> visited, Deque<Coordinate> path) {
        path.addLast(current);

        if (targets.contains(current)) {
            return true;
        }

        if (visited.add(current)) {
            for (Coordinate dependent : dependents.getOrDefault(current, Set.of())) {
                if (findCycle(dependent, targets, visited, path)) {
                    return true;
                }
            }
        }

        path.removeLast();
        return false;
    }

    private List<Coordinate> computeOrder(Coordinate coordinate) {
        List<Coordinate> order = new ArrayList<>();
        visit(coordinate, new HashSet<>(), order);
        Collections.reverse(order);

        return order;
    }

    private void visit(Coordinate coordinate, Set<Coordinate> visited, List<Coordinate> order) {
        if (visited.add(coordinate)) {
            for (Coordinate dependent : dependents.getOrDefault(coordinate, Set.of())) {
                visit(dependent, visited, order);
            }

            order.add(coordinate);
        }
    }

    public Content getContent(Coordinate coordinate) {
        Cell cell = cells.get(coordinate);


        return cell == null ? null : cell.getContent();
    }

    public double getNumber(Coordinate coordinate) {
        Content content = getContent(coordinate);

        
        return content == null ? 0 : content.getNumber(this);
    }
}
