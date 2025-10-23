package fr.univamu.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

public class TestNQueensProblem {

    @Test
    public void testMakeQueens8() {
        ISolver solver = NQueensProblem.makeQueens(8);
        long solutions = solver.solve();
        assertEquals(92, solutions, "Le problème des 8 reines doit avoir 92 solutions");
    }

    @Test
    public void testMakeQueens4() {
        ISolver solver = NQueensProblem.makeQueens(4);
        long solutions = solver.solve();
        assertEquals(2, solutions, "Le problème des 4 reines doit avoir 2 solutions");
    }

    @Test
    public void testMakeQueens1() {
        ISolver solver = NQueensProblem.makeQueens(1);
        long solutions = solver.solve();
        assertEquals(1, solutions, "Le problème de 1 reine doit avoir 1 solution");
    }

    @Test
    public void testMakeQueens2() {
        ISolver solver = NQueensProblem.makeQueens(2);
        long solutions = solver.solve();
        assertEquals(0, solutions, "Le problème des 2 reines doit avoir 0 solutions");
    }

    @Test
    public void testMakeQueens3() {
        ISolver solver = NQueensProblem.makeQueens(3);
        long solutions = solver.solve();
        assertEquals(0, solutions, "Le problème des 3 reines doit avoir 0 solutions");
    }
}

