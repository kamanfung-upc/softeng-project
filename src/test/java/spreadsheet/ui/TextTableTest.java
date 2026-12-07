package spreadsheet.ui;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TextTableTest {

    @Test
    void showsColumnLettersRowNumbersAndValues() {
        String[][] values = {{"3", "4", "1"}, {"", "", "2"}, {"", "TOTAL", "7"}};

        assertEquals("  | A | B     | C\n"
                + "1 | 3 | 4     | 1\n"
                + "2 |   |       | 2\n"
                + "3 |   | TOTAL | 7\n", TextTable.render(values));
    }

    @Test
    void anEmptySpreadsheetShowsOnlyTheHeader() {
        assertEquals("\n", TextTable.render(new String[0][0]));
    }
}
