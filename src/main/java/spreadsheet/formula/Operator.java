package spreadsheet.formula;

import spreadsheet.SpreadsheetException;

public enum Operator {
    ADD('+', 1) {
        @Override
        public double apply(double a, double b) {
            return a + b;
        }
    },
    SUBTRACT('-', 1) {
        @Override
        public double apply(double a, double b) {
            return a - b;
        }
    },
    MULTIPLY('*', 2) {
        @Override
        public double apply(double a, double b) {
            return a * b;
        }
    },
    DIVIDE('/', 2) {
        @Override
        public double apply(double a, double b) {
            if (b==0) {
                throw new SpreadsheetException("Division by zero");
            }

            return a / b;
        }
    };


    private final char symbol;
    private final int precedence;

    Operator(char symbol, int precedence) {
        this.symbol = symbol;
        this.precedence = precedence;
    }

    public static Operator of(char symbol) {
        for (Operator operator : values()) {
            
            if (operator.symbol == symbol) {
                return operator;
            }
        }

        throw new SpreadsheetException("Unknown operator: " + symbol);
    }

    public int getPrecedence() {
        return precedence;
    }

    public abstract double apply(double a, double b);
    
}
