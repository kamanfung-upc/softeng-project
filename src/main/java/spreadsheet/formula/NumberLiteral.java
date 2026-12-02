package spreadsheet.formula;

import java.util.Set;
import spreadsheet.Coordinate;
import spreadsheet.Spreadsheet;

public class NumberLiteral implements Expression {
    private final double number;

    public NumberLiteral(double number) {
        this.number = number;
    }

    @Override
    public double evaluate(Spreadsheet spreadsheet) {
        return number;
    }

    @Override
    public Set<Coordinate> references() {
        return Set.of();
        
    }
}
