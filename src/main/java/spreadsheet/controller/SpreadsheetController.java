package spreadsheet.controller;

import java.util.Arrays;
import spreadsheet.Cell;
import spreadsheet.Content;
import spreadsheet.Coordinate;
import spreadsheet.Spreadsheet;
import spreadsheet.s2v.S2VFile;

public class SpreadsheetController {
    private Spreadsheet spreadsheet = new Spreadsheet();

    public void createSpreadsheet() {
        spreadsheet = new Spreadsheet();
    }

    public void loadSpreadsheet(String path) {
        spreadsheet = new S2VFile(path).load();
    }

    public void saveSpreadsheet(String path) {
        new S2VFile(path).save(spreadsheet);
    }

    public void editCell(String coordinate, String content) {
        spreadsheet.setContent(Coordinate.parse(coordinate), Content.of(content));
    }

    public String getCellContent(String coordinate) {
        Content content = spreadsheet.getContent(Coordinate.parse(coordinate));

        return content == null ? "" : content.getText();
    }

    public String getCellValue(String coordinate) {
        Content content = spreadsheet.getContent(Coordinate.parse(coordinate));

        return content == null ? "" : content.getValueText();
    }

    public String[][] getValues() {
        int rows = 0;
        int columns = 0;

        for (Cell cell : spreadsheet.getCells()) {
            rows = Math.max(rows, cell.getCoordinate().getRow());
            columns = Math.max(columns, cell.getCoordinate().getColumnIndex());
        }

        String[][] values = new String[rows][columns];

        for (String[] row : values) {
            Arrays.fill(row, "");
        }

        for (Cell cell : spreadsheet.getCells()) {
            Coordinate coordinate = cell.getCoordinate();
            values[coordinate.getRow() - 1][coordinate.getColumnIndex() - 1] = cell.getContent().getValueText();
        }

        return values;
    }
}
