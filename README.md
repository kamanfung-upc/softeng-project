# Software Engineering project - Spreadsheet

Ka Man Fung Ng

## Index

1. [Deliverable 1. Use cases and domain model](docs/deliverable-1.md) ([PDF](docs/deliverable-1.pdf))
2. [Deliverable 2. Domain model implementation in Java](src/main/java/spreadsheet)
3. [Project delivery. Source code](src/main/java/spreadsheet) ([examples](examples))

## How to run

The project needs JDK 21 and Maven. In IntelliJ, open the folder as a Maven project and run `spreadsheet.ui.Main`. From a terminal, run these commands in the project folder.

```
mvn compile
java -cp target/classes spreadsheet.ui.Main
```

The program shows its options when it starts. `RF examples/commands.txt` runs an example that loads `examples/example.s2v`.
