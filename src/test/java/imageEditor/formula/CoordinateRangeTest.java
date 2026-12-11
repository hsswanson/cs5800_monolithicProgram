package imageEditor.formula;

import imageEditor.validation.ComparisonOperator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoordinateRangeTest {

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
    void includesBothBoundariesWhenInclusive() {
        CoordinateRange range =
                new CoordinateRange(
                        "x",
                        new FixedBoundary(
                                0,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        ),
                        new FixedBoundary(
                                10,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        )
                );

        EvaluationContext context = createContext();

        assertTrue(range.contains(0, context));
        assertTrue(range.contains(5, context));
        assertTrue(range.contains(10, context));
    }

    @Test
    void excludesBothBoundariesWhenExclusive() {
        CoordinateRange range =
                new CoordinateRange(
                        "x",
                        new FixedBoundary(
                                0,
                                ComparisonOperator.LESS_THAN
                        ),
                        new FixedBoundary(
                                10,
                                ComparisonOperator.LESS_THAN
                        )
                );

        EvaluationContext context = createContext();

        assertFalse(range.contains(0, context));
        assertTrue(range.contains(5, context));
        assertFalse(range.contains(10, context));
    }

    @Test
    void supportsMixedBoundaryTypes() {
        CoordinateRange range =
                new CoordinateRange(
                        "x",
                        new FixedBoundary(
                                0,
                                ComparisonOperator.LESS_THAN
                        ),
                        new FixedBoundary(
                                10,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        )
                );

        EvaluationContext context = createContext();

        assertFalse(range.contains(0, context));
        assertTrue(range.contains(5, context));
        assertTrue(range.contains(10, context));
    }

    @Test
    void evaluatesCoordinateDependentUpperBoundary() {
        CoordinateRange range =
                new CoordinateRange(
                        "x",
                        new FixedBoundary(
                                0,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        ),
                        new ContextBoundary(
                                ComparisonOperator.LESS_THAN,
                                context -> context.getVariable("y")
                        )
                );

        EvaluationContext context = createContext();

        // y is 20, so the range is 0 <= x < 20.
        assertTrue(range.contains(0, context));
        assertTrue(range.contains(19, context));
        assertFalse(range.contains(20, context));
    }

    @Test
    void returnsFalseWhenValueIsOutsideRange() {
        CoordinateRange range =
                new CoordinateRange(
                        "x",
                        new FixedBoundary(
                                10,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        ),
                        new FixedBoundary(
                                20,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        )
                );

        EvaluationContext context = createContext();

        assertFalse(range.contains(9, context));
        assertFalse(range.contains(21, context));
    }

    @Test
    void rejectsNullCoordinateName() {
        assertThrows(
                NullPointerException.class,
                () -> new CoordinateRange(
                        null,
                        new FixedBoundary(
                                0,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        ),
                        new FixedBoundary(
                                10,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        )
                )
        );
    }

    @Test
    void rejectsNullContext() {
        CoordinateRange range =
                new CoordinateRange(
                        "x",
                        new FixedBoundary(
                                0,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        ),
                        new FixedBoundary(
                                10,
                                ComparisonOperator.LESS_THAN_OR_EQUAL
                        )
                );

        assertThrows(
                NullPointerException.class,
                () -> range.contains(5, null)
        );
    }

    private static class FixedBoundary
            extends RangeBoundary {

        private final double value;

        FixedBoundary(
                double value,
                ComparisonOperator operator) {

            super("", operator);
            this.value = value;
        }

        @Override
        public double evaluate(
                EvaluationContext context) {
            return value;
        }
    }

    private static class ContextBoundary
            extends RangeBoundary {

        private final BoundaryEvaluator evaluator;

        ContextBoundary(
                ComparisonOperator operator,
                BoundaryEvaluator evaluator) {

            super("", operator);
            this.evaluator = evaluator;
        }

        @Override
        public double evaluate(
                EvaluationContext context) {
            return evaluator.evaluate(context);
        }
    }

    @FunctionalInterface
    private interface BoundaryEvaluator {
        double evaluate(EvaluationContext context);
    }
}