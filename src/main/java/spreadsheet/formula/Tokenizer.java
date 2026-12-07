package spreadsheet.formula;

import java.util.ArrayList;
import java.util.List;
import spreadsheet.SpreadsheetException;

public class Tokenizer {
    private final String text;
    private int pos;

    public Tokenizer(String text) {
        this.text = text;
        this.pos = text.startsWith("=") ? 1 : 0;
    }

    public List<Token> tokenize() {
        List<Token> tokens = new ArrayList<>();
        while (pos < text.length()) {
            char c = text.charAt(pos);

            if (Character.isWhitespace(c)) {
                pos++;
            } else if (isDigit(c)) {
                tokens.add(number());
            } else if (isLetter(c)) {
                tokens.add(identifier());
            } else {
                tokens.add(symbol(c));
            }

        }
        return tokens;
    }

    private Token number() {
        int start = pos;
        digits();
        if (pos < text.length() && text.charAt(pos) == '.') {
            pos++;
            if (!digits()) {
                throw error("Expected digits after '.'", pos);
            }
        }
        return new Token(
            Token.Type.NUMBER, 
            text.substring(start, pos), 
            start
        );
    }

    private Token identifier() {
        int start = pos;
        letters();

        if (!digits()) {
            String name = text.substring(start, pos).toUpperCase();

            if (pos == text.length() || text.charAt(pos) != '(') {
                throw error("Expected '(' after " + name, pos);
            }

            pos++;
            return new Token(Token.Type.FUNCTION, name, start);
        }

        if (pos < text.length() && text.charAt(pos) == ':') {
            pos++;
            if (!letters() || !digits()) {
                throw error("Expected a cell after ':'", pos);
            }

            return new Token(
                Token.Type.RANGE, 
                text.substring(start, pos).toUpperCase(), 
                start
            );
        }
        return new Token(
            Token.Type.CELL, 
            text.substring(start, pos).toUpperCase(), 
            start
        );
    }

    private Token symbol(char c) {
        Token.Type type = switch (c) {
            case '+', '-', '*', '/' -> Token.Type.OPERATOR;
            case '(' -> Token.Type.LEFT_PAREN;
            case ')' -> Token.Type.RIGHT_PAREN;
            case ';' -> Token.Type.SEPARATOR;
            default -> throw error("Unexpected character '" + c + "'", pos);
        };

        return new Token(type, String.valueOf(c), pos++);
    }

    private boolean letters() {
        int start = pos;

        while (pos < text.length() && isLetter(text.charAt(pos))) {
            pos++;
        }

        return pos > start;
    }

    private boolean digits() {
        int start = pos;
        while (pos < text.length() && isDigit(text.charAt(pos))) {
            pos++;
        }
        
        return pos > start;
    }

    private static boolean isLetter(char c) {
        return (c >= 'A' && c <= 'Z') || (c >= 'a' && c <= 'z');
    }

    private static boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    private SpreadsheetException error(String message, int position) {
        return new SpreadsheetException("Syntax error at " + (position + 1) + ": " + message);
    }
}
