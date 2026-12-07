package spreadsheet.ui;

import spreadsheet.Coordinate;

public class TextTable {

    public static String render(String[][] values) {
        int rows = values.length;
        int columns = rows == 0 ? 0 : values[0].length;
        int labelWidth = String.valueOf(rows).length();
        String[] header = new String[columns];
        int[] widths = new int[columns];

        for (int col = 0; col < columns; col++) {
            header[col] = Coordinate.columnName(col + 1);
            widths[col] = header[col].length();

            for (String[] row : values) {
                widths[col] = Math.max(widths[col], row[col].length());
            }
        }

        StringBuilder table = new StringBuilder(line("", header, labelWidth, widths));

        for (int row = 0; row < rows; row++) {
            table.append(line(String.valueOf(row + 1), values[row], labelWidth, widths));
        }

        return table.toString();
    }

    private static String line(String label, String[] cells, int labelWidth, int[] widths) {
        StringBuilder line = new StringBuilder(" ".repeat(labelWidth - label.length()) + label);

        for (int col = 0; col < cells.length; col++) {
            line.append(" | ").append(cells[col]).append(" ".repeat(widths[col] - cells[col].length()));
        }

        return line.toString().stripTrailing() + "\n";
    }
}
