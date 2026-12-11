package imageEditor.model;

import imageEditor.formula.ClampOverflowMode;
import imageEditor.formula.ColorChannelFactory;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.Formula;
import imageEditor.formula.RedChannel;
import imageEditor.symja.FormulaTranslator;
import imageEditor.symja.TranslatedExpression;
import imageEditor.validation.ComparisonOperator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FormulaFactoryTest {

    private final FormulaTranslator translator =
            new StubFormulaTranslator();

    private final FormulaFactory factory =
            new FormulaFactory(
                    new ColorChannelFactory(),
                    translator
            );

    @Test
    void createsFormulaWithEmptyExpression() {
        Formula formula =
                factory.createDefaultFormula(
                        800,
                        600
                );

        assertEquals(
                "",
                formula.getExpressionText()
        );
    }

    @Test
    void defaultsToRedChannel() {
        Formula formula =
                factory.createDefaultFormula(
                        800,
                        600
                );

        assertInstanceOf(
                RedChannel.class,
                formula.getTargetChannel()
        );
    }

    @Test
    void defaultsToClampOverflowMode() {
        Formula formula =
                factory.createDefaultFormula(
                        800,
                        600
                );

        assertInstanceOf(
                ClampOverflowMode.class,
                formula.getOverflowMode()
        );
    }

    @Test
    void createsDefaultXRange() {
        Formula formula =
                factory.createDefaultFormula(
                        800,
                        600
                );

        CoordinateRange xRange =
                formula.getXRange();

        assertEquals(
                "x",
                xRange.getCoordinateName()
        );

        assertEquals(
                "0",
                xRange.getLowerBoundary()
                        .getExpression()
        );

        assertEquals(
                ComparisonOperator
                        .GREATER_THAN_OR_EQUAL,
                xRange.getLowerBoundary()
                        .getOperator()
        );

        assertEquals(
                "imageWidth",
                xRange.getUpperBoundary()
                        .getExpression()
        );

        assertEquals(
                ComparisonOperator.LESS_THAN,
                xRange.getUpperBoundary()
                        .getOperator()
        );
    }

    @Test
    void createsDefaultYRange() {
        Formula formula =
                factory.createDefaultFormula(
                        800,
                        600
                );

        CoordinateRange yRange =
                formula.getYRange();

        assertEquals(
                "y",
                yRange.getCoordinateName()
        );

        assertEquals(
                "0",
                yRange.getLowerBoundary()
                        .getExpression()
        );

        assertEquals(
                ComparisonOperator
                        .GREATER_THAN_OR_EQUAL,
                yRange.getLowerBoundary()
                        .getOperator()
        );

        assertEquals(
                "imageHeight",
                yRange.getUpperBoundary()
                        .getExpression()
        );

        assertEquals(
                ComparisonOperator.LESS_THAN,
                yRange.getUpperBoundary()
                        .getOperator()
        );
    }

    @Test
    void createsIndependentFormulaInstances() {
        Formula first =
                factory.createDefaultFormula(
                        800,
                        600
                );

        Formula second =
                factory.createDefaultFormula(
                        1920,
                        1080
                );

        assertNotSame(first, second);
        assertNotSame(
                first.getXRange(),
                second.getXRange()
        );

        assertNotSame(
                first.getYRange(),
                second.getYRange()
        );
    }

    @Test
    void rejectsNullColorChannelFactory() {
        assertThrows(
                NullPointerException.class,
                () -> new FormulaFactory(
                        null,
                        translator
                )
        );
    }

    @Test
    void rejectsNullFormulaTranslator() {
        assertThrows(
                NullPointerException.class,
                () -> new FormulaFactory(
                        new ColorChannelFactory(),
                        null
                )
        );
    }

    private static class StubFormulaTranslator
            implements FormulaTranslator {

        @Override
        public TranslatedExpression translate(
                String expression) {
            return null;
        }

        @Override
        public boolean isValid(
                String expression) {
            return true;
        }
    }
}