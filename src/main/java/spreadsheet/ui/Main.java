package spreadsheet.ui;

import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        new TextMenu(new Scanner(System.in), System.out).run();
    }
}
