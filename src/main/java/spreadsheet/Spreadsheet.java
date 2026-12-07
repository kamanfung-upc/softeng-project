package spreadsheet;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class Spreadsheet {
    private final Map<Coordinate, Cell> cells = new HashMap<>();
    private final DependencyGraph graph = new DependencyGraph();

    public Cell getCell(Coordinate coordinate) {
        return cells.get(coordinate);
    }

    public Collection<Cell> getCells() {
        return cells.values();
    }

    public CellIterator iterator() {
        return new RowIterator();
    }

    public void setContent(Coordinate coordinate, Content content) {
        Set<Coordinate> references = content.getReferences();
        List<Coordinate> cycle = graph.findCycle(coordinate, references);

        if (!cycle.isEmpty()) {
            List<String> names = cycle.stream().map(Coordinate::toString).toList();
            
            throw new SpreadsheetException(
                "Circular dependency: " + String.join(" -> ", names)
            );
        }

        graph.set(coordinate, references);

        if (content.getText().isEmpty()) {
            cells.remove(coordinate);
        } else {
            cells.computeIfAbsent(coordinate, Cell::new).setContent(content);
        }

        for (Coordinate dependent : graph.order(coordinate)) {
            if (cells.containsKey(dependent)) {
                getContent(dependent).compute(this);
            }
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

    private class RowIterator implements CellIterator {
        private final List<Coordinate> order = new ArrayList<>(cells.keySet());
        private int index = 0;

        RowIterator() {
            order.sort(Comparator.comparing(Coordinate::getRow).thenComparing(Coordinate::getColumnIndex));
        }

        @Override
        public boolean hasNext() {
            return index < order.size();
        }

        @Override
        public Cell next() {
            return cells.get(order.get(index++));
        }
        
    }
}
