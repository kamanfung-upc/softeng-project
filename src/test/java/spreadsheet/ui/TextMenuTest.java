package spreadsheet.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Scanner;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class TextMenuTest {
    private static final String OPTIONS = "Options (empty line to show them again):\n"
            + "  C                   Create spreadsheet\n"
            + "  L <file>            Load spreadsheet\n"
            + "  S <file>            Save spreadsheet\n"
            + "  E <cell> <content>  Edit cell\n"
            + "  T <cell>            Show cell content\n"
            + "  V <cell>            Show cell value\n"
            + "  P                   Show spreadsheet\n"
            + "  RF <file>           Run commands from file\n"
            + "  Q                   Exit\n";

    @TempDir
    Path dir;

    private static String run(String input) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        new TextMenu(new Scanner(input), new PrintStream(output)).run();

        return output.toString();
    }

    @Test
    void showsTheOptionsAndTheResultOfEachOne() {
        assertEquals(OPTIONS + "> 5\n> 5\n> ", run("E A1 5\nV A1\nQ\n"));
    }

    @Test
    void asksForTheArgumentsOfAnOptionTypedAlone() {
        assertEquals(OPTIONS + "> cell: content: TOTAL SALES\n> TOTAL SALES\n> ",
                run("E\nB3\nTOTAL SALES\nT B3\nQ\n"));
    }

    @Test
    void anEmptyAnswerStopsTheQuestions() {
        assertEquals(OPTIONS + "> cell: Error: Usage: E <cell> <content>\n> ", run("E\n\nQ\n"));
    }

    @Test
    void anEmptyLineShowsTheOptionsAgain() {
        assertEquals(OPTIONS + "> " + OPTIONS + "> ", run("\nQ\n"));
    }

    @Test
    void theEndOfTheInputEndsTheProgram() {
        assertEquals(OPTIONS + "> 5\n> ", run("E A1 5\n"));
        assertEquals(OPTIONS + "> cell: content: ", run("E\nA1\n"));
    }

    @Test
    void exitInsideACommandsFileEndsTheProgram() throws IOException {
        Path file = dir.resolve("commands.txt");
        Files.writeString(file, "Q\n");

        assertEquals(OPTIONS + "> > Q\n", run("RF " + file + "\nV A1\n"));
    }
}
