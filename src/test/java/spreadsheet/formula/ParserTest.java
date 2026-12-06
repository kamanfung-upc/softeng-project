package spreadsheet.formula;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import spreadsheet.Content;
import spreadsheet.Coordinate;
import spreadsheet.Spreadsheet;
import spreadsheet.SpreadsheetException;

class ParserTest {
    private final Spreadsheet spreadsheet = new Spreadsheet();

    private double value(String formula) {
        return Parser.parse(formula).evaluate(spreadsheet);
    }

    private void set(String coordinate, String text) {
        spreadsheet.setContent(Coordinate.parse(coordinate), Content.of(text));
    }

    @Test
    void simpleFormulas() {
        assertEquals(3, value("1+2"));
        assertEquals(19, value("3*5+4"));
        assertEquals(53, value("12*4+5"));
        assertEquals(1.5, value("1.5"));

    }

    @Test
    void precedenceAndParentheses() {
        assertEquals(7, value("1+2*3"));
        assertEquals(9, value("(1+2)*3"));
        assertEquals(2, value("8/2/2"));
        assertEquals(5, value("8-2-1"));
        assertEquals(3, value(" 1 + 2 "));
    }

    @Test
    void cellReferencesUseTheValueOfTheCell() {
        set("A1","4");
        assertEquals(5, value("A1+1"));
        assertEquals(5, value("a1+1"));
    }

    @Test
    void formulasInCellsAreComputedFromOtherCells() {
        set("A1", "=C1+C2");
        set("B1", "4");
        set("C1", "1");
        set("C2", "2");
        set("C3", "=A1+B1");
        assertEquals(3, spreadsheet.getNumber(Coordinate.parse("A1")));
        assertEquals(7, spreadsheet.getNumber(Coordinate.parse("C3")));
    }

    @Test
    void functionsAndRanges() {
        set("A1", "1");
        set("B1", "2");
        set("A2", "3");
        set("B2", "4");
        assertEquals(10, value("SUMA(A1:B2)"));
        assertEquals(100, value("MAX(A1;C2;100)"));
        assertEquals(4, value("max(a1:b5)"));
        assertEquals(2.5, value("PROMEDIO(A1:B2)"));
    }

    @Test
    void theComplexExampleOfTheSpecification() {
        set("A1", "2");
        set("C1", "3");

        for (String c : new String[] {"A2", "A3", "A4", "A5", "B2", "B3", "B4", "B5"}) {
            set(c, "1");
        }

        for (String c : new String[] {"B6", "B7", "B8", "C6", "C7", "C8", "D7"}) {
            set(c, "2");
        }
        
        set("D6", "3");
        set("D8", "1");
        assertEquals(25, value("1 + A1*((SUMA(A2:B5;PROMEDIO(B6:D8);C1;27)/4)+(D6-D8))"));
    }

    @Test
    void syntaxErrorsAreRejected() {
        for (String formula : new String[] {"", "1+", "-", "2*-", "*1", "1 2", "(1", "1)", "()", "1 $ 2", "1.",
                "SUMA()", "SUMA(1;;2)", "SUMA 1", "FOO(1)", "(1;2)", "A1:", "1 e3", "٣+1", "é1"}) {
            SpreadsheetException e = assertThrows(SpreadsheetException.class, () -> value(formula), formula);
            assertTrue(e.getMessage().startsWith("Syntax error"), formula + " -> " + e.getMessage());
        }
    }

    @Test
    void unaryOperators() {
        set("A1", "4");
        assertEquals(-3, value("-3"));
        assertEquals(5, value("+5"));
        assertEquals(-6, value("2*-3"));
        assertEquals(-6, value("-2*3"));
        assertEquals(3, value("--3"));
        assertEquals(2, value("1--1"));
        assertEquals(-3, value("-(1+2)"));
        assertEquals(-4, value("-A1"));
        assertEquals(1, value("SUMA(-1;2)"));
    }

    @Test
    void aRangeCannotBeAnOperand() {
        assertThrows(SpreadsheetException.class, () -> Parser.parse("A1:B2"));
        assertThrows(SpreadsheetException.class, () -> Parser.parse("1+A1:B2"));
        assertThrows(SpreadsheetException.class, () -> Parser.parse("-A1:B2"));
    }
}
