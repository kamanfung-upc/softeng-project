package spreadsheet.formula;

public record Token(Type type, String text, int position) {

    public enum Type { NUMBER, CELL, RANGE, FUNCTION, OPERATOR, LEFT_PAREN, RIGHT_PAREN, SEPARATOR }
}
