package spreadsheet.formula;

import java.util.Set;
import spreadsheet.Coordinate;
import spreadsheet.Spreadsheet;

public class Negation implements Expression {
    private final Expression operand;

    public Negation(Expression operand) {
        this.operand = operand;
    }

    @Override
    public double evaluate(Spreadsheet spreadsheet) {
        return -operand.evaluate(spreadsheet);
    }

    @Override
    public Set<Coordinate> references() {
        return operand.references();
    }
}
