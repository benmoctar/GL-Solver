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

    private Interval exploreOperation(java.util.function.BiFunction<Integer, Integer, Integer> operation, Interval a, Interval b) {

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
        all.add(Interval.empty());

        for (Interval a : all) {
            for (Interval b : all) {
                Interval expected = exploreOperation(intOp, a, b);
                Interval actual = intervalOp.apply(a, b);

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
   /* @Test
    void testExploreOperationSubtraction() {
        var a = new Interval(3, 10);
        var b = new Interval(-5, 0);
        var result = exploreOperation((x, y) -> x - y, a, b);
        assertEquals(new Interval(3, 15), result);
    }*/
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

    @Test
    void testBuildAllNotEmptyIntervals() {
        var intervals = buildAllNotEmptyIntervals(0, 9);
        assertEquals(55, intervals.size());
        assertTrue(intervals.contains(new Interval(0, 0)));
        assertTrue(intervals.contains(new Interval(0, 9)));
        assertTrue(intervals.contains(new Interval(9, 9)));
    }

    @Test
    void testOperationsWithEmptyIntervals() {
        var empty = Interval.empty();
        var full = new Interval(-5, 5);

        assertTrue(empty.add(full).isEmpty());
        assertTrue(full.add(empty).isEmpty());
        assertTrue(empty.sub(full).isEmpty());
        assertTrue(full.sub(empty).isEmpty());
        assertTrue(empty.mul(full).isEmpty());
        assertTrue(full.mul(empty).isEmpty());
        assertTrue(empty.div(full).isEmpty());
        assertTrue(full.div(empty).isEmpty());
    }

    @Test
    void testDivisionIncludingZero() {
        var a = new Interval(-10, 10);
        var b = new Interval(-2, 2);
        var result = a.div(b);
        assertTrue(result.isNotEmpty());
    }

    @Test
    void testSingletonOperations() {
        var a = new Interval(5, 5);
        var b = new Interval(2, 2);
        assertEquals(new Interval(7, 7), a.add(b));
        assertEquals(new Interval(3, 3), a.sub(b));
        assertEquals(new Interval(10, 10), a.mul(b));
        assertEquals(new Interval(2, 2), a.div(b));
    }

    @Test
    void testSignsOperations() {
        var pos = new Interval(1, 3);
        var neg = new Interval(-4, -2);
        assertEquals(new Interval(-12, -2), pos.mul(neg));
        assertEquals(new Interval(-1, 0), pos.div(neg));
    }


}
