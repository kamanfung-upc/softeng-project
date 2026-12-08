package spreadsheet.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CommandInterpreterTest {
    private final CommandInterpreter interpreter = new CommandInterpreter();

    @TempDir
    Path dir;

    private void editTheExampleOfTheSpecification() {
        interpreter.execute("E A1 =C1+C2");
        interpreter.execute("E B1 4");
        interpreter.execute("E C1 1");
        interpreter.execute("E C2 2");
        interpreter.execute("E B3 TOTAL");
        interpreter.execute("E C3 =A1+B1");
    }

    @Test
    void editShowsTheNewValueOfTheCell() {
        assertEquals("3\n", interpreter.execute("E A1 =1+2"));
        assertEquals("TOTAL SALES\n", interpreter.execute("E B3 TOTAL SALES"));
        assertEquals("#ERROR: Division by zero\n", interpreter.execute("E C1 =1/0"));
    }

    @Test
    void showsTheContentAndTheValueOfACell() {
        interpreter.execute("E A1 =1+2");

        assertEquals("=1+2\n", interpreter.execute("T A1"));
        assertEquals("3\n", interpreter.execute("V A1"));
        assertEquals("\n", interpreter.execute("T A2"));
        assertEquals("\n", interpreter.execute("V A2"));
    }

    @Test
    void anEditWithoutContentClearsTheCell() {
        interpreter.execute("E A1 5");

        assertEquals("\n", interpreter.execute("E A1"));
        assertEquals("\n", interpreter.execute("T A1"));
    }

    @Test
    void showsTheSpreadsheetAsATable() {
        assertEquals("\n", interpreter.execute("P"));

        editTheExampleOfTheSpecification();

        assertEquals("  | A | B     | C\n"
                + "1 | 3 | 4     | 1\n"
                + "2 |   |       | 2\n"
                + "3 |   | TOTAL | 7\n", interpreter.execute("P"));
    }

    @Test
    void acceptsSpacesTabsAndLowerCase() {
        assertEquals("3\n", interpreter.execute("  e\ta3   =1 + 2  "));
        assertEquals("=1 + 2\n", interpreter.execute("t a3"));
    }

    @Test
    void createDiscardsTheSpreadsheet() {
        interpreter.execute("E A1 5");

        assertEquals("New spreadsheet created\n", interpreter.execute("C"));
        assertEquals("\n", interpreter.execute("V A1"));
    }

    @Test
    void savesAndLoadsAFileWhosePathHasSpaces() {
        editTheExampleOfTheSpecification();
        Path file = dir.resolve("my sheet.s2v");

        assertEquals("Spreadsheet saved to " + file + "\n", interpreter.execute("S " + file));

        interpreter.execute("C");

        assertEquals("Rows read: 3\n", interpreter.execute("L " + file));
        assertEquals("7\n", interpreter.execute("V C3"));
    }

    @Test
    void errorsTakeOneLine() {
        Path missing = dir.resolve("missing.s2v");

        assertEquals("Error: Invalid coordinate: 1A\n", interpreter.execute("E 1A 4"));
        assertEquals("Error: Syntax error at 4: Expected a value\n", interpreter.execute("E A1 =1+"));
        assertEquals("Error: Circular dependency: A1 -> A1\n", interpreter.execute("E A1 =A1"));
        assertEquals("Error: Cannot read file: " + missing + "\n", interpreter.execute("L " + missing));
        assertEquals("Error: Unknown option: X\n", interpreter.execute("X 1"));
    }

    @Test
    void aWrongNumberOfArgumentsShowsTheUsageAndDoesNothing() {
        interpreter.execute("E A1 5");

        assertEquals("Error: Usage: L <file>\n", interpreter.execute("L"));
        assertEquals("Error: Usage: E <cell> <content>\n", interpreter.execute("E"));
        assertEquals("Error: Usage: C\n", interpreter.execute("C now"));
        assertEquals("5\n", interpreter.execute("V A1"));
    }

    @Test
    void runsEachLineOfAFileAndGoesOnAfterAnError() throws IOException {
        Path file = dir.resolve("commands.txt");
        Files.writeString(file, "E A1 5\n\nE 1A 4\nX\nV A1\n");

        assertEquals("> E A1 5\n"
                + "5\n"
                + "> E 1A 4\n"
                + "Error: Invalid coordinate: 1A\n"
                + "> X\n"
                + "Error: Unknown option: X\n"
                + "> V A1\n"
                + "5\n", interpreter.execute("RF " + file));
    }

    @Test
    void aCommandsFileCannotAskForArgumentsOrRunAnotherFile() throws IOException {
        Path file = dir.resolve("commands.txt");
        Files.writeString(file, "L\nRF " + file + "\n");

        assertEquals("> L\n"
                + "Error: Usage: L <file>\n"
                + "> RF " + file + "\n"
                + "Error: A commands file cannot run another commands file\n", interpreter.execute("RF " + file));
    }

    @Test
    void aCommandsFileThatCannotBeReadIsAnError() {
        Path missing = dir.resolve("missing.txt");

        assertEquals("Error: Cannot read file: " + missing + "\n", interpreter.execute("RF " + missing));
        assertEquals("Error: Cannot read file: " + dir + "\n", interpreter.execute("RF " + dir));
    }

    @Test
    void exitFinishesAndStopsTheFile() throws IOException {
        Path file = dir.resolve("commands.txt");
        Files.writeString(file, "E A1 5\nQ\nE A1 6\n");

        assertFalse(interpreter.isFinished());
        assertEquals("> E A1 5\n5\n> Q\n", interpreter.execute("RF " + file));
        assertTrue(interpreter.isFinished());
        assertEquals("5\n", interpreter.execute("V A1"));
    }
}
