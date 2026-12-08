package spreadsheet;

import java.util.Objects;

public class Coordinate {
    private static final int MAX_ROW = 1048576;
    private static final int MAX_COLUMN = 16384;

    private final String column;
    private final int row;

    public Coordinate(String column, int row) {
        this.column = column;
        this.row = row;
    }

    public static Coordinate parse(String text) {
        int i = 0;
        while (i < text.length() && Character.isLetter(text.charAt(i))) {
            i++;
        }

        if (!text.matches("[A-Za-z]{1,3}[0-9]+")) {
            throw new SpreadsheetException("Invalid coordinate: " + text);
        }

        try {
            int row = Integer.parseInt(text.substring(i));
            Coordinate coordinate = new Coordinate(text.substring(0, i).toUpperCase(), row);
            
            if (row < 1 || row > MAX_ROW || coordinate.getColumnIndex() > MAX_COLUMN) {
                throw new SpreadsheetException("Invalid coordinate: " + text);
            }

            return coordinate;
        } catch (NumberFormatException e) {
            throw new SpreadsheetException("Invalid coordinate: " + text);
        }
    }

    public String getColumn() {
        return column;
    }

    public int getRow() {
        return row;
    }

    public int getColumnIndex() {
        int index = 0;
        for (char c : column.toCharArray()) {
            index = index * 26 + (c - 'A' + 1);
        }

        return index;
    }

    public static String columnName(int index) {
        StringBuilder name = new StringBuilder();

        while (index > 0) {
            index--;
            name.insert(0, (char) ('A' + index % 26));
            index /= 26;
        }

        return name.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Coordinate)) {
            return false;
        }

        Coordinate other = (Coordinate) o;
        
        return column.equals(other.column) && row == other.row;
    }

    @Override
    public int hashCode() {
        return Objects.hash(column, row);
    }

    @Override
    public String toString() {
        return column + row;
    }
}
