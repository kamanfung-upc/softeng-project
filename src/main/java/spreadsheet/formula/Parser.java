package spreadsheet.formula;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import spreadsheet.Coordinate;
import spreadsheet.SpreadsheetException;

public class Parser {
    private final Deque<Argument> output = new ArrayDeque<>();
    private final Deque<Token> operators = new ArrayDeque<>();
    private final Deque<Integer> argumentCounts = new ArrayDeque<>();
    private boolean expectOperand = true;

    public static Expression parse(String text) {
        Parser parser = new Parser();
        for (Token token : new Tokenizer(text).tokenize()) {
            parser.read(token);
        }
        return parser.finish(text.length());
    }

    private void read(Token token) {
        switch (token.type()) {
            case NUMBER -> operand(
                token, new NumberLiteral(Double.parseDouble(token.text()))
            );
            case CELL -> operand(
                token, new CellReference(Coordinate.parse(token.text()))
            );
            case RANGE -> operand(token, range(token.text()));
            case FUNCTION -> function(token);
            case OPERATOR -> operator(token);
            case LEFT_PAREN -> leftParen(token);
            case RIGHT_PAREN -> rightParen(token);
            case SEPARATOR -> separator(token);
        }
    }

    private Expression finish(int end) {
        if (expectOperand) {
            throw error("Expected a value", end);
        }
        while (!operators.isEmpty()) {
            Token top = operators.pop();
            if (top.type() != Token.Type.OPERATOR) {
                throw error("Missing ')'", top.position());
            }
            apply(top);
        }
        return expression(output.pop());
    }

    private void operand(Token token, Argument argument) {
        check(true, token);

        output.push(argument);

        expectOperand = false;
    }

    private void function(Token token) {
        check(true, token);

        try {
            Function.valueOf(token.text());
        } catch (IllegalArgumentException e) {
            throw error("Unknown function " + token.text(), token.position());
        }

        operators.push(token);
        argumentCounts.push(1);

        expectOperand = true;
    }

    private void operator(Token token) {
        check(false, token);
        while (!operators.isEmpty() && operators.peek().type() == Token.Type.OPERATOR
                && precedence(operators.peek()) >= precedence(token)) {
            apply(operators.pop());
        }
        operators.push(token);
        expectOperand = true;
    }

    private void leftParen(Token token) {
        check(true, token);
        operators.push(token);
        expectOperand = true;
    }

    private void rightParen(Token token) {
        check(false, token);
        Token open = popUntilOpen(token);
        operators.pop();

        if (open.type() == Token.Type.FUNCTION) {
            int count = argumentCounts.pop();
            List<Argument> arguments = new ArrayList<>();

            for (int i = 0; i < count; i++) {
                
                arguments.add(0, output.pop());
            }

            output.push(
                new FunctionCall(
                    Function.valueOf(open.text()), 
                    arguments
                )
            );
        }
        expectOperand = false;
    }

    private void separator(Token token) {
        check(false, token);

        if (popUntilOpen(token).type() != Token.Type.FUNCTION) {
            throw error("Unexpected ';'", token.position());
        }

        argumentCounts.push(argumentCounts.pop()+ 1);
        expectOperand = true;
    }

    private Token popUntilOpen(Token token) {
        while (!operators.isEmpty() && operators.peek().type() == Token.Type.OPERATOR) {
            apply(operators.pop());
        }
        if (operators.isEmpty()) {
            throw error("Missing '('", token.position());
        }
        return operators.peek();
    }

    private void apply(Token operator) {
        Expression right = expression(output.pop());
        Expression left = expression(output.pop());
        output.push(new BinaryOperation(operator.text().charAt(0), left, right));
    }

    private void check(boolean operandExpected, Token token) {
        if (expectOperand != operandExpected) {
            String expected = expectOperand ? "a value" : "an operator";
            throw error("Expected " + expected + " before '" + token.text() + "'", token.position());
        }
    }

    private static int precedence(Token operator) {
        return operator.text().equals("*") || operator.text().equals("/") ? 2 : 1;
    }

    private static Range range(String text) {
        String[] corners = text.split(":");
        return new Range(Coordinate.parse(corners[0]), Coordinate.parse(corners[1]));
    }

    private static Expression expression(Argument argument) {
        if (argument instanceof Expression expression) {
            return expression;
        }
        throw new SpreadsheetException("A range can only be a function argument");
    }


    private static SpreadsheetException error(String message, int position) {
        return new SpreadsheetException("Syntax error at " + position + ": " + message);
    }

}
