package spreadsheet;

import java.math.BigDecimal;

public class NumericalContent extends Content {
    private final double number;

    public NumericalContent(double number) {
        if (!Double.isFinite(number)) {
            throw new SpreadsheetException("Number out of range");
        }

        this.number = number;
    }
    

    @Override
    public String getText() {
        return format(number);
    }

    @Override
    public double getNumber(Spreadsheet spreadsheet) {
        return number;
    }

    public static String format(double number) {
        return BigDecimal.valueOf(number).stripTrailingZeros().toPlainString();
    }
}
