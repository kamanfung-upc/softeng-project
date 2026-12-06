package spreadsheet.formula;

import java.util.HashSet;
import java.util.Set;
import spreadsheet.Coordinate;
import spreadsheet.Spreadsheet;

public class BinaryOperation implements Expression {
    private final Operator operator;
    private final Expression left;
    private final Expression right;

    public BinaryOperation(Operator operator, Expression left, Expression right) {
        this.operator = operator;
        this.left = left;
        this.right = right;
    }

    @Override
    public double evaluate(Spreadsheet spreadsheet) {
        return operator.apply(
            left.evaluate(spreadsheet), 
            right.evaluate(spreadsheet)
        );
    }

    @Override
    public Set<Coordinate> references() {
        Set<Coordinate> references = new HashSet<>(left.references());
        references.addAll(right.references());

        return references;
    }
}
