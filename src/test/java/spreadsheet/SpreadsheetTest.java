package spreadsheet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class SpreadsheetTest {
    private final Spreadsheet spreadsheet = new Spreadsheet();

    private void set(String coordinate, String text) {
        spreadsheet.setContent(Coordinate.parse(coordinate), Content.of(text));
    }

    private double number(String coordinate) {
        return spreadsheet.getNumber(Coordinate.parse(coordinate));
    }

    private FormulaContent formula(String coordinate) {
        return (FormulaContent) spreadsheet.getContent(Coordinate.parse(coordinate));
    }

    @Test
    void setsAndViewsTheContentOfACell() {
        Spreadsheet spreadsheet = new Spreadsheet();
        Coordinate a1 = Coordinate.parse("A1");
        
        spreadsheet.setContent(a1, Content.of("=C1+C2"));
        assertEquals("=C1+C2", spreadsheet.getContent(a1).getText());

        spreadsheet.setContent(a1, Content.of("hello"));
        assertEquals("hello", spreadsheet.getContent(a1).getText());
        assertEquals(1, spreadsheet.getCells().size());
    }

    @Test
    void emptyCellHasNoContentAndIsZero() {
        Spreadsheet spreadsheet = new Spreadsheet();
        assertNull(spreadsheet.getContent(Coordinate.parse("Z9")));
        assertEquals(0, spreadsheet.getNumber(Coordinate.parse("Z9")));
    }

    @Test
    void cellsAreIteratedRowByRow() {
        set("C3", "1");
        set("B1", "2");
        set("A2", "3");
        set("C1", "4");
        StringBuilder order = new StringBuilder();
        CellIterator it = spreadsheet.iterator();

        while (it.hasNext()) {
            order.append(it.next().getCoordinate()).append(' ');
        }

        assertEquals("B1 C1 A2 C3 ", order.toString());
    }

    @Test
    void dependentCellsAreRecomputedAfterAnEdit() {
        set("A1", "=C1+C2");
        set("B1", "4");
        set("C3", "=A1+B1");
        set("C1", "1");
        set("C2", "2");
        assertEquals(3, number("A1"));
        assertEquals(7, number("C3"));

        set("C1", "10");
        assertEquals(12, formula("A1").getValue());
        assertEquals(16, formula("C3").getValue());
    }

    @Test
    void circularDependenciesAreRejectedAndNothingChanges() {
        set("A1", "=B1");
        set("B1", "=C1");
        SpreadsheetException e = assertThrows(SpreadsheetException.class, () -> set("C1", "=A1+1"));
        assertEquals("Circular dependency: C1 -> B1 -> A1 -> C1", e.getMessage());
        assertNull(spreadsheet.getContent(Coordinate.parse("C1")));

        assertThrows(SpreadsheetException.class, () -> set("D1", "=D1"));
        assertThrows(SpreadsheetException.class, () -> set("C1", "=SUMA(A1:B2)"));
        assertNull(spreadsheet.getContent(Coordinate.parse("D1")));
    
    }

    @Test
    void oldDependenciesAreForgottenWhenACellChanges() {
        set("A1", "=B1");
        set("A1", "5");
        set("B1", "=A1");
        assertEquals(5, number("B1"));
    }

    @Test
    void emptyContentClearsTheCell() {
        set("A1", "2");
        set("A2", "4");
        set("A3", "6");
        set("B1", "=PROMEDIO(A1:A3)");
        set("A3", "");

        assertNull(spreadsheet.getContent(Coordinate.parse("A3")));
        assertEquals(3, formula("B1").getValue());
    }

    @Test
    void formulaKeepsItsErrorUntilItCanBeComputedAgain() {
        set("A1", "=1/B1");
        set("C1", "=A1+1");
        assertEquals("Division by zero", formula("A1").getError());
        assertEquals("Division by zero", formula("C1").getError());
        assertThrows(SpreadsheetException.class, () -> number("A1"));

        set("B1", "2");
        assertEquals(0.5, formula("A1").getValue());
        assertEquals(1.5, formula("C1").getValue());
        assertNull(formula("C1").getError());
    }

    @Test
    void numbersThatAreNotFiniteAreErrors() {
        set("A1", "NaN");
        set("B1", "=A1+1");
        assertEquals("Text is not a number: NaN", formula("B1").getError());

        set("A2", "1" + "0".repeat(200));
        set("B2", "=A2*A2");
        assertEquals("Number out of range", formula("B2").getError());

        assertThrows(SpreadsheetException.class, () -> set("A3", "9".repeat(400)));
    }
}
