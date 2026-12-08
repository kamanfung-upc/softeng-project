package spreadsheet;

import java.util.Set;
import spreadsheet.formula.Expression;

public class FormulaContent extends Content {
    private final String text;
    private Expression root;
    private Double value;
    private String error;

    public FormulaContent(String text) {
        this.text = text;
    }

    public FormulaContent(String text, Expression root) {
        this.text = text;
        this.root = root;
    }

    public Expression getRoot() {
        return root;
    }

    public void setRoot(Expression root) {
        this.root = root;
    }

    public Double getValue() {
        return value;
    }

    public String getError() {
        return error;
    }

    public void setValue(double value) {
        this.value = value;
        this.error = null;
    }

    public void setError(String error) {
        this.error = error;
        this.value = null;
    }

    @Override
    public String getText() {
        return text;
    }

    @Override
    public String getValueText() {
        if (value != null) {
            return NumericalContent.format(value);
        }

        return "#ERROR: " + error;
    }

    @Override
    public double getNumber(Spreadsheet spreadsheet) {
        if (value != null) {
            return value;
        }

        throw new SpreadsheetException(
            error != null ? error : "Formula not evaluated: " + text
        );
    }

    @Override
    public Set<Coordinate> getReferences() {
        return root.references();
    }

    @Override
    public void compute(Spreadsheet spreadsheet) {
        try {
            double result = root.evaluate(spreadsheet);

            if (Double.isFinite(result)) {
                setValue(result);
            } else {
                setError("Number out of range");
            }
        } catch (SpreadsheetException e) {
            setError(e.getMessage());
        }
    }
}
