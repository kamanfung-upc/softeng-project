package spreadsheet.ui;

import java.io.PrintStream;
import java.util.Scanner;

public class TextMenu {
    private final CommandInterpreter interpreter = new CommandInterpreter();
    private final Scanner in;
    private final PrintStream out;

    public TextMenu(Scanner in, PrintStream out) {
        this.in = in;
        this.out = out;
    }

    public void run() {
        printOptions();

        while (!interpreter.isFinished() && prompt("> ")) {
            String line = in.nextLine();
            Option option = Option.find(line.strip());

            if (option != null) {
                for (String parameter : option.getParameters()) {
                    if (!prompt(parameter + ": ")) {
                        return;
                    }

                    String answer = in.nextLine();
                    line += " " + answer;

                    if (answer.isBlank()) {
                        break;
                    }
                }
            }

            if (line.isBlank()) {
                printOptions();
            } else {
                out.print(interpreter.execute(line));
            }
        }
    }

    private boolean prompt(String text) {
        out.print(text);

        return in.hasNextLine();
    }

    private void printOptions() {
        out.print("Options (empty line to show them again):\n");

        for (Option option : Option.values()) {
            out.printf("  %-20s%s\n", option.getUsage(), option.getDescription());
        }
    }
}
