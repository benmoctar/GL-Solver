package fr.univamu.solver;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;

public class TestInterval {
	
	@Test
	void testEmpty() {
		var i = new Interval(20, 10);
		assertTrue(i.isEmpty());
	}

	@Test
	void testFixed() {
		var i = new Interval(20, 20);
		assertTrue(i.isOneValue());
	}

	@Test
	void testAdd() {
		var a = new Interval(20, 30);
		var b = new Interval(-33, -5);
		assertEquals("[-13,25]", a.add(b).toString());
	}
    @Test
    void testSubtract() {
        var a = new Interval(20, 30);
        var b = new Interval(-33, -5);
        assertEquals("[25,63]", a.sub(b).toString());
    }
    @Test
    void testMultiply() {
        var a = new Interval(20, 30);
        var b = new Interval(-33, -5);
        assertEquals("[-990,-100]", a.mul(b).toString());
    }
    @Test
    void testDivide() {
        var a = new Interval(20, 30);
        var b = new Interval(-33, -5);
        assertEquals("[-6,0]", a.div(b).toString());
    }

    private Interval exploreOperation(
            java.util.function.BiFunction<Integer, Integer, Integer> operation,
            Interval a, Interval b) {

        if (a.isEmpty() || b.isEmpty()) {
            return Interval.empty();
        }

        Integer min = null;
        Integer max = null;

        for (int x = a.getMin(); x <= a.getMax(); x++) {
            for (int y = b.getMin(); y <= b.getMax(); y++) {
                try {
                    int res = operation.apply(x, y);
                    if (min == null || res < min) min = res;
                    if (max == null || res > max) max = res;
                } catch (ArithmeticException e) {
                    // Cas de division par zéro ignoré
                }
            }
        }

        return (min == null) ? Interval.empty() : new Interval(min, max);
    }

    private List<Interval> buildAllNotEmptyIntervals(int min, int max) {
        List<Interval> list = new ArrayList<>();
        for (int i = min; i <= max; i++) {
            for (int j = i; j <= max; j++) {
                list.add(new Interval(i, j));
            }
        }
        return list;
    }

    private void testBiOperation(
            BiFunction<Integer, Integer, Integer> intOp,
            BiFunction<Interval, Interval, Interval> intervalOp,
            String name) {

        var all = buildAllNotEmptyIntervals(-8, 8);
        all.add(Interval.empty()); // inclut le cas de l’intervalle vide

        for (Interval a : all) {
            for (Interval b : all) {
                Interval expected = exploreOperation(intOp, a, b);   // vérité mathématique
                Interval actual = intervalOp.apply(a, b);            // code testé

                assertEquals(expected, actual,
                        () -> name + " failed for a=" + a + ", b=" + b +
                                " (expected " + expected + ", got " + actual + ")");
            }
        }
    }

    @Test
    void testExploreOperationAddition() {
        var a = new Interval(3, 10);
        var b = new Interval(-5, 0);
        var result = exploreOperation((x, y) -> x + y, a, b);
        assertEquals(new Interval(-2, 10), result);
    }
    @Test
    void testExploreOperationDivision() {
        var a = new Interval(-10, 10);
        var b = new Interval(-2, 2);
        var result = exploreOperation((x, y) -> x / y, a, b);
        assertTrue(result != null);
        assertTrue(!result.isEmpty());
    }
    @Test
    void exhaustiveAdd(){
        testBiOperation((x, y) -> x + y, Interval::add, "ADD");
    }
    @Test
    void exhaustiveSub(){
        testBiOperation((x, y) -> x - y, Interval::sub, "SUB");
    }
    @Test
    void exhaustiveMul(){
        testBiOperation((x, y) -> x * y, Interval::mul, "MUL");
    }
    @Test
    void exhaustiveDiv(){
        testBiOperation((x, y) -> x / y, Interval::div, "DIV");
    }
}
