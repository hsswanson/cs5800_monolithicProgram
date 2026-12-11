package imageEditor.formula;

import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.TranslatedExpression;
import imageEditor.symja.SymjaEvaluator;
import imageEditor.validation.ComparisonOperator;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FormulaTest {

    @Test
    void evaluatesUsingTranslatedExpression() {
        Formula formula = createFormula(
                new StubFormulaTranslator(275.0),
                new AlwaysValidRange(),
                new AlwaysValidRange()
        );

        EvaluationContext context = createContext();

        assertEquals(
                275.0,
                formula.evaluate(context)
        );
    }

    @Test
    void rejectsPixelOutsideXRange() {
        Formula formula = createFormula(
                new StubFormulaTranslator(100.0),
                new FixedCoordinateRange(0, 40),
                new AlwaysValidRange()
        );

        EvaluationContext context =
                new EvaluationContext(
                        50,
                        20,
                        800,
                        600,
                        100,
                        120,
                        140
                );

        assertFalse(
                formula.isPixelInRange(context)
        );
    }

    private Formula createFormula(
            FormulaTranslator translator,
            CoordinateRange xRange,
            CoordinateRange yRange) {

        return new Formula(
                "currentRed + 10",
                new RedChannel(),
                xRange,
                yRange,
                new ClampOverflowMode(),
                translator
        );
    }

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

    // Place StubFormulaTranslator,
    // AlwaysValidRange, and FixedCoordinateRange here.
    private static class FixedCoordinateRange
            extends CoordinateRange {

        private final double minimum;
        private final double maximum;

        private FixedCoordinateRange(
                double minimum,
                double maximum) {

            super(
                    "x",
                    new RangeBoundary(
                            "0",
                            ComparisonOperator
                                    .GREATER_THAN_OR_EQUAL
                    ),
                    new RangeBoundary(
                            "0",
                            ComparisonOperator
                                    .LESS_THAN
                    )
            );

            this.minimum = minimum;
            this.maximum = maximum;
        }

        @Override
        public boolean contains(
                double value,
                EvaluationContext context) {

            return value >= minimum
                    && value < maximum;
        }
    }
    private static class StubFormulaTranslator
            implements FormulaTranslator {

        private final double result;

        private StubFormulaTranslator(
                double result) {
            this.result = result;
        }

        @Override
        public TranslatedExpression translate(
                String expression) {

            return new TranslatedExpression(expression, new SymjaEvaluator()) {
                @Override
                public double evaluate(
                        EvaluationContext context) {
                    return result;
                }
            };
        }

        @Override
        public boolean isValid(
                String expression) {
            return true;
        }
    }
    private static class AlwaysValidRange
            extends CoordinateRange {

        private AlwaysValidRange() {
            super(
                    "coordinate",
                    new RangeBoundary(
                            "0",
                            ComparisonOperator
                                    .GREATER_THAN_OR_EQUAL
                    ),
                    new RangeBoundary(
                            "imageWidth",
                            ComparisonOperator
                                    .LESS_THAN
                    )
            );
        }

        @Override
        public boolean contains(
                double value,
                EvaluationContext context) {
            return true;
        }
    }

}
