package imageEditor.symja;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SymjaEvaluatorTest {

    private final SymjaEvaluator evaluator =
            new SymjaEvaluator();

    @Test
    void parsesValidExpression() {
        Object result =
                evaluator.parse("2 + 3");

        assertNotNull(result);
    }

    @Test
    void evaluatesArithmeticExpression() {
        double result =
                evaluator.evaluate(
                        "2 + 3 * 4",
                        Map.of()
                );

        assertEquals(14.0, result);
    }

    @Test
    void evaluatesExpressionUsingVariables() {
        double result =
                evaluator.evaluate(
                        "x + currentRed",
                        Map.of(
                                "x", 10.0,
                                "currentRed", 100.0
                        )
                );

        assertEquals(110.0, result);
    }

    @Test
    void rejectsBlankExpression() {
        assertThrows(
                IllegalArgumentException.class,
                () -> evaluator.parse("")
        );
    }
}