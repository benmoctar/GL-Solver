package fr.univamu.solver;

public interface IStrategy {

    /**
     * Étape à exécuter avant la recherche (simplification du problème, propagation...).
     * @return true si tout est cohérent, false sinon.
     */
    boolean before(Problem problem);

    /**
     * Choisit la prochaine variable à instancier.
     */
    Variable chooseVariable(Problem problem);

    /**
     * Définit la taille des pas lors de l’exploration du domaine.
     */
    int step(Variable v);

    /**
     * Vérification après chaque exploration d’un domaine.
     */
    boolean check(Checker checker);

    default void backup(Problem problem) {}
    default void restore() {}
}
