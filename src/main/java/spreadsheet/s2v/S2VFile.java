package spreadsheet.s2v;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import spreadsheet.Cell;
import spreadsheet.CellIterator;
import spreadsheet.Content;
import spreadsheet.Coordinate;
import spreadsheet.FormulaContent;
import spreadsheet.Spreadsheet;
import spreadsheet.SpreadsheetException;

public class S2VFile {
    private final Path path;

    public S2VFile(String path) {
        this.path = Path.of(path);
    }

    public Spreadsheet load() {
        List<String> lines;

        try {
            lines = Files.readAllLines(path);
        } catch (IOException e) {
            throw new SpreadsheetException("Cannot read file: " + path);
        }

        Spreadsheet spreadsheet = new Spreadsheet();

        for (int row = 1; row <= lines.size(); row++) {
            String[] fields = lines.get(row - 1).split(";", -1);

            for (int col = 1; col <= fields.length; col++) {
                String field = fields[col - 1];

                if (field.isEmpty()) {
                    continue;
                }

                if (field.startsWith("=")) {
                    field = field.replace(',', ';');
                }

                Coordinate coordinate = new Coordinate(Coordinate.columnName(col), row);

                try {
                    spreadsheet.setContent(coordinate, Content.of(field));
                } catch (SpreadsheetException e) {
                    throw new SpreadsheetException("Cell " + coordinate + ": " + e.getMessage());
                }
           
            }
        }
        return spreadsheet;
    }

    public void save(Spreadsheet spreadsheet) {
        StringBuilder text = new StringBuilder();
        CellIterator cells = spreadsheet.iterator();

        int row = 1;
        int col = 1;

        while (cells.hasNext()) {
            Cell cell = cells.next();

            while (row < cell.getCoordinate().getRow()) {
                text.append('\n');
                row++;
                col = 1;
            }

            while (col < cell.getCoordinate().getColumnIndex()) {
                text.append(';');
                col++;
            }

            text.append(field(cell.getContent()));
        }

        if (!text.isEmpty()) {
            text.append('\n');
        }

        try {
            Files.writeString(path, text);
        } catch (IOException e) {
            throw new SpreadsheetException("Cannot write file: " + path);
        }
    }

    private static String field(Content content) {
        String text = content.getText();

        if (content instanceof FormulaContent) {
            text = text.replace(';', ',');
        }

        return text;
    }
    
}
