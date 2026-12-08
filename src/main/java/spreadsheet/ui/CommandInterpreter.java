package spreadsheet.ui;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import spreadsheet.SpreadsheetException;
import spreadsheet.controller.SpreadsheetController;

public class CommandInterpreter {
    private final SpreadsheetController controller = new SpreadsheetController();
    private boolean runningFile;
    private boolean finished;

    public boolean isFinished() {
        return finished;
    }

    public String execute(String line) {
        try {
            String[] words = line.strip().split("\\s+", 2);
            Option option = Option.find(words[0]);

            if (option == null) {
                throw new SpreadsheetException("Unknown option: " + words[0]);
            }

            int parameters = option.getParameters().length;

            if ((words.length > 1) != (parameters > 0)) {
                throw new SpreadsheetException("Usage: " + option.getUsage());
            }

            String[] arguments = parameters == 0 ? new String[0] : words[1].split("\\s+", parameters);

            return run(option, arguments);
        } catch (RuntimeException e) {
            return "Error: " + e.getMessage() + "\n";
        }
    }

    private String run(Option option, String[] arguments) {
        return switch (option) {
            case CREATE -> {
                controller.createSpreadsheet();

                yield "New spreadsheet created\n";
            }
            case LOAD -> {
                controller.loadSpreadsheet(arguments[0]);

                yield "Rows read: " + controller.getValues().length + "\n";
            }
            case SAVE -> {
                controller.saveSpreadsheet(arguments[0]);

                yield "Spreadsheet saved to " + arguments[0] + "\n";
            }
            case EDIT -> {
                controller.editCell(arguments[0], arguments.length > 1 ? arguments[1] : "");

                yield controller.getCellValue(arguments[0]) + "\n";
            }
            case SHOW_CONTENT -> controller.getCellContent(arguments[0]) + "\n";
            case SHOW_VALUE -> controller.getCellValue(arguments[0]) + "\n";
            case SHOW_SPREADSHEET -> TextTable.render(controller.getValues());
            case RUN_FILE -> runFile(arguments[0]);
            case EXIT -> {
                finished = true;

                yield "";
            }
        };
    }

    private String runFile(String path) {
        if (runningFile) {
            throw new SpreadsheetException("A commands file cannot run another commands file");
        }

        List<String> lines;

        try {
            lines = Files.readAllLines(Path.of(path));
        } catch (IOException e) {
            throw new SpreadsheetException("Cannot read file: " + path);
        }

        StringBuilder output = new StringBuilder();
        runningFile = true;

        for (String line : lines) {
            if (!finished && !line.isBlank()) {
                output.append("> ").append(line).append("\n").append(execute(line));
            }
        }

        runningFile = false;

        return output.toString();
    }
}
