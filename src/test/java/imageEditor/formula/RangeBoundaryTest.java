package imageEditor.formula;

import imageEditor.symja.SymjaEvaluator;
import imageEditor.symja.SymjaFormulaTranslator;
import imageEditor.validation.ComparisonOperator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class RangeBoundaryTest {

    private final SymjaFormulaTranslator translator =
            new SymjaFormulaTranslator(
                    new SymjaEvaluator()
            );

    private EvaluationContext createContext() {
        return new EvaluationContext(
                10,
                20,
                800,
                600,
                100,
                120,
                140
        );
    }

    @Test
    void evaluatesConstantExpression() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "0",
                        ComparisonOperator
                                .GREATER_THAN_OR_EQUAL,
                        translator
                );

        assertEquals(
                0.0,
                boundary.evaluate(createContext())
        );
    }

    @Test
    void evaluatesXCoordinate() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "x",
                        ComparisonOperator.LESS_THAN,
                        translator
                );

        assertEquals(
                10.0,
                boundary.evaluate(createContext())
        );
    }

    @Test
    void evaluatesYCoordinate() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "y",
                        ComparisonOperator.LESS_THAN,
                        translator
                );

        assertEquals(
                20.0,
                boundary.evaluate(createContext())
        );
    }

    @Test
    void evaluatesImageWidth() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "imageWidth",
                        ComparisonOperator.LESS_THAN,
                        translator
                );

        assertEquals(
                800.0,
                boundary.evaluate(createContext())
        );
    }

    @Test
    void evaluatesCoordinateExpression() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "y + 10",
                        ComparisonOperator.LESS_THAN,
                        translator
                );

        assertEquals(
                30.0,
                boundary.evaluate(createContext())
        );
    }

    @Test
    void rejectsNullContext() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "x",
                        ComparisonOperator.LESS_THAN,
                        translator
                );

        assertThrows(
                NullPointerException.class,
                () -> boundary.evaluate(null)
        );
    }
}