package spreadsheet;

import java.util.Set;
import spreadsheet.formula.Parser;

public abstract class Content {

    public static Content of(String text) {
        if (text.startsWith("=")) {
            return new FormulaContent(text, Parser.parse(text));
        }

        if (text.matches("-?\\d+(\\.\\d+)?")) {
            return new NumericalContent(Double.parseDouble(text));
        }
        
        if (text.contains(";")) {
            throw new SpreadsheetException("Text cannot contain ';'");
        }

        return new TextContent(text);
    }

    public abstract String getText();

    public abstract double getNumber(Spreadsheet spreadsheet);

    public String getValueText() {
        return getText();
    }

    public Set<Coordinate> getReferences() {
        return Set.of();
    }

    public void compute(Spreadsheet spreadsheet) {
        
    }
}
