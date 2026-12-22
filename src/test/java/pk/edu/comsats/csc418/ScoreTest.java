package pk.edu.comsats.csc418;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ScoreTest {
    private final Calculator calc = new Calculator();

    @Test
    void positiveInput() {
        assertEquals(25L, calc.score(5));
    }

    @Test
    void zeroInput() {
        assertEquals(5L, calc.score(0));
    }

    @Test
    void negativeInput() {
        assertEquals(-7L, calc.score(-3));
    }

    @Test
    void largeInputDoesNotOverflowInt() {
        assertEquals(8589934593L, calc.score(Integer.MAX_VALUE));
    }
}
