package spreadsheet.controller;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import spreadsheet.SpreadsheetException;

class SpreadsheetControllerTest {
    private final SpreadsheetController controller = new SpreadsheetController();

    @TempDir
    Path dir;

    private void editTheExampleOfTheSpecification() {
        controller.editCell("A1", "=C1+C2");
        controller.editCell("B1", "4");
        controller.editCell("C1", "1");
        controller.editCell("C2", "2");
        controller.editCell("B3", "TOTAL");
        controller.editCell("C3", "=A1+B1");
    }

    @Test
    void showsTheContentAndTheValueOfACell() {
        editTheExampleOfTheSpecification();
        assertEquals("=C1+C2", controller.getCellContent("A1"));
        assertEquals("3", controller.getCellValue("A1"));
        assertEquals("TOTAL", controller.getCellValue("B3"));
        assertEquals("", controller.getCellContent("A2"));
        assertEquals("", controller.getCellValue("A2"));
    }

    @Test
    void valuesCoverTheUsedArea() {
        editTheExampleOfTheSpecification();
        String[][] expected = {{"3", "4", "1"}, {"", "", "2"}, {"", "TOTAL", "7"}};
        assertArrayEquals(expected, controller.getValues());
    }

    @Test
    void aFormulaThatCannotBeComputedShowsItsError() {
        controller.editCell("A1", "=1/0");
        assertEquals("#ERROR: Division by zero", controller.getCellValue("A1"));
    }

    @Test
    void anInvalidCoordinateIsAnError() {
        assertThrows(SpreadsheetException.class, () -> controller.editCell("1A", "4"));
        assertThrows(SpreadsheetException.class, () -> controller.getCellValue("A0"));
    }

    @Test
    void savesAndLoadsTheSpreadsheet() {
        editTheExampleOfTheSpecification();
        String file = dir.resolve("example.s2v").toString();
        controller.saveSpreadsheet(file);

        controller.createSpreadsheet();
        assertEquals(0, controller.getValues().length);

        controller.loadSpreadsheet(file);
        assertEquals("7", controller.getCellValue("C3"));
    }

    @Test
    void aFailedLoadKeepsTheCurrentSpreadsheet() throws IOException {
        controller.editCell("A1", "5");
        Path file = dir.resolve("bad.s2v");
        Files.writeString(file, "=1+\n");

        assertThrows(SpreadsheetException.class, () -> controller.loadSpreadsheet(file.toString()));
        assertEquals("5", controller.getCellValue("A1"));
    }
}
