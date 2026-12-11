package imageEditor.validation;

import imageEditor.formula.ComparisonOperator;
import imageEditor.formula.CoordinateRange;
import imageEditor.formula.EvaluationContext;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RangeExpressionParserTest {

    private final RangeExpressionParser parser =
            new RangeExpressionParser();

    @Test
    void parsesInclusiveLowerAndExclusiveUpperRange() {
        CoordinateRange range =
                parser.parse(
                        "0 <= x < imageWidth",
                        "x"
                );

        assertEquals(
                "x",
                range.getCoordinateName()
        );

        assertEquals(
                "0",
                range.getLowerBoundary()
                        .getExpression()
        );

        assertEquals(
                ComparisonOperator
                        .GREATER_THAN_OR_EQUAL,
                range.getLowerBoundary()
                        .getOperator()
        );

        assertEquals(
                "imageWidth",
                range.getUpperBoundary()
                        .getExpression()
        );

        assertEquals(
                ComparisonOperator.LESS_THAN,
                range.getUpperBoundary()
                        .getOperator()
        );
    }

    @Test
    void parsesExclusiveCoordinateDependentRange() {
        CoordinateRange range =
                parser.parse(
                        "0 < x < y",
                        "x"
                );

        assertEquals(
                "0",
                range.getLowerBoundary()
                        .getExpression()
        );

        assertEquals(
                ComparisonOperator.GREATER_THAN,
                range.getLowerBoundary()
                        .getOperator()
        );

        assertEquals(
                "y",
                range.getUpperBoundary()
                        .getExpression()
        );

        assertEquals(
                ComparisonOperator.LESS_THAN,
                range.getUpperBoundary()
                        .getOperator()
        );
    }

    @Test
    void parsesYRange() {
        CoordinateRange range =
                parser.parse(
                        "0 <= y <= imageHeight",
                        "y"
                );

        assertEquals(
                "y",
                range.getCoordinateName()
        );

        assertEquals(
                ComparisonOperator
                        .GREATER_THAN_OR_EQUAL,
                range.getLowerBoundary()
                        .getOperator()
        );

        assertEquals(
                ComparisonOperator
                        .LESS_THAN_OR_EQUAL,
                range.getUpperBoundary()
                        .getOperator()
        );
    }

    @Test
    void preservesComplexBoundaryExpressions() {
        CoordinateRange range =
                parser.parse(
                        "0 < x < y * 2 + 10",
                        "x"
                );

        assertEquals(
                "y * 2 + 10",
                range.getUpperBoundary()
                        .getExpression()
        );
    }

    @Test
    void rejectsMalformedRange() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(
                        "0 x imageWidth",
                        "x"
                )
        );
    }

    @Test
    void rejectsWrongCoordinate() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(
                        "0 <= y < imageHeight",
                        "x"
                )
        );
    }

    @Test
    void rejectsUnsupportedCoordinateName() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(
                        "0 <= z < imageWidth",
                        "z"
                )
        );
    }

    @Test
    void rejectsBlankExpression() {
        assertThrows(
                IllegalArgumentException.class,
                () -> parser.parse(
                        "   ",
                        "x"
                )
        );
    }

    @Test
    void parsedXRangeWorksWithCoordinateRange() {
        CoordinateRange range =
                parser.parse(
                        "0 <= x < imageWidth",
                        "x"
                );

        EvaluationContext firstPixel =
                new EvaluationContext(
                        0, 20, 800, 600,
                        100, 120, 140
                );

        EvaluationContext lastValidPixel =
                new EvaluationContext(
                        799, 20, 800, 600,
                        100, 120, 140
                );

        EvaluationContext firstInvalidPixel =
                new EvaluationContext(
                        800, 20, 800, 600,
                        100, 120, 140
                );

        assertTrue(range.contains(0, firstPixel));
        assertTrue(range.contains(799, lastValidPixel));
        assertFalse(range.contains(800, firstInvalidPixel));
    }

    @Test
    void parsedCoordinateDependentRangeWorks() {
        CoordinateRange range =
                parser.parse(
                        "0 < x < y",
                        "x"
                );

        EvaluationContext validContext =
                new EvaluationContext(
                        10, 20, 800, 600,
                        100, 120, 140
                );

        EvaluationContext invalidContext =
                new EvaluationContext(
                        20, 20, 800, 600,
                        100, 120, 140
                );

        assertTrue(range.contains(10, validContext));
        assertFalse(range.contains(20, invalidContext));
    }

    @Test
    void parsedYRangeWorks() {
        CoordinateRange range =
                parser.parse(
                        "0 <= y <= imageHeight",
                        "y"
                );

        EvaluationContext context =
                new EvaluationContext(
                        10, 600, 800, 600,
                        100, 120, 140
                );

        assertTrue(range.contains(600, context));
    }


}