package spreadsheet.ui;

public enum Option {
    CREATE("C", "Create spreadsheet"),
    LOAD("L", "Load spreadsheet", "file"),
    SAVE("S", "Save spreadsheet", "file"),
    EDIT("E", "Edit cell", "cell", "content"),
    SHOW_CONTENT("T", "Show cell content", "cell"),
    SHOW_VALUE("V", "Show cell value", "cell"),
    SHOW_SPREADSHEET("P", "Show spreadsheet"),
    RUN_FILE("RF", "Run commands from file", "file"),
    EXIT("Q", "Exit");

    private final String code;
    private final String description;
    private final String[] parameters;

    Option(String code, String description, String... parameters) {
        this.code = code;
        this.description = description;
        this.parameters = parameters;
    }

    public static Option find(String code) {
        for (Option option : values()) {
            if (option.code.equalsIgnoreCase(code)) {
                return option;
            }
        }

        return null;
    }

    public String getUsage() {
        if (parameters.length == 0) {
            return code;
        }

        return code + " <" + String.join("> <", parameters) + ">";
    }

    public String getDescription() {
        return description;
    }

    public String[] getParameters() {
        return parameters;
    }
}
