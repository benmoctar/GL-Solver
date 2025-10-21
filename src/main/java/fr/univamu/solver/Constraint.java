/*package fr.univamu.solver;

public record Constraint(ConstraintType type, Variable result, Variable var1, Variable var2) {

    // --- Constructeur de compatibilité (avec char) ---
    public Constraint(char type, Variable result, Variable var1, Variable var2) {
        this(ConstraintType.fromChar(type), result, var1, var2);
    }

    // --- Méthode attendue par les anciens tests ---
    public char typeChar() {
        return type.getSymbol();
    }

    // --- (optionnel) pour ton code refactoré interne ---
    public ConstraintType constraintType() {
        return type;
    }

    @Override
    public String toString() {
        return "Constraint[type=" + type.getSymbol() +
                ", result=" + result +
                ", var1=" + var1 +
                ", var2=" + var2 + "]";
    }
}
*/

package fr.univamu.solver;

public record Constraint(ConstraintType kind, Variable result, Variable var1, Variable var2) {


    public Constraint(char type, Variable result, Variable var1, Variable var2) {
        this(ConstraintType.fromChar(type), result, var1, var2);
    }


    public char type() {
        return kind.getSymbol();
    }


    public ConstraintType constraintType() {
        return kind;
    }

    @Override
    public String toString() {
        return "Constraint[type=" + kind.getSymbol() +
                ", result=" + result +
                ", var1=" + var1 +
                ", var2=" + var2 + "]";
    }
}
