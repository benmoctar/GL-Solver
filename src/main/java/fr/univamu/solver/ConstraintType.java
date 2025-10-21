package fr.univamu.solver;

public enum ConstraintType {
    ADD('+'),
    SUB('-'),
    MUL('*'),
    DIV('/'),
    DIFF('#');

    private final char symbol;

    ConstraintType(char symbol) {
        this.symbol = symbol;
    }

    public char getSymbol() {
        return symbol;
    }


    public static ConstraintType fromChar(char c) {
        return switch (c) {
            case '+' -> ADD;
            case '-' -> SUB;
            case '*' -> MUL;
            case '/' -> DIV;
            case '#' -> DIFF;
            default -> throw new IllegalArgumentException("Unknown constraint type: " + c);
        };
    }
}
