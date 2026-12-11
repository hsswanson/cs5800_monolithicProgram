package imageEditor.formula;

import imageEditor.validation.ComparisonOperator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RangeBoundaryTest {

    @Test
    void lessThanIsExclusive() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "imageWidth",
                        ComparisonOperator.LESS_THAN
                );

        assertFalse(boundary.isInclusive());
    }

    @Test
    void lessThanOrEqualIsInclusive() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "imageWidth",
                        ComparisonOperator.LESS_THAN_OR_EQUAL
                );

        assertTrue(boundary.isInclusive());
    }

    @Test
    void greaterThanIsExclusive() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "0",
                        ComparisonOperator.GREATER_THAN
                );

        assertFalse(boundary.isInclusive());
    }

    @Test
    void greaterThanOrEqualIsInclusive() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "0",
                        ComparisonOperator.GREATER_THAN_OR_EQUAL
                );

        assertTrue(boundary.isInclusive());
    }

    @Test
    void returnsBoundaryExpression() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "imageWidth",
                        ComparisonOperator.LESS_THAN
                );

        assertEquals(
                "imageWidth",
                boundary.getExpression()
        );
    }

    @Test
    void returnsComparisonOperator() {
        RangeBoundary boundary =
                new RangeBoundary(
                        "imageWidth",
                        ComparisonOperator.LESS_THAN
                );

        assertEquals(
                ComparisonOperator.LESS_THAN,
                boundary.getOperator()
        );
    }

    @Test
    void rejectsNullExpression() {
        assertThrows(
                NullPointerException.class,
                () -> new RangeBoundary(
                        null,
                        ComparisonOperator.LESS_THAN
                )
        );
    }

    @Test
    void rejectsNullOperator() {
        assertThrows(
                NullPointerException.class,
                () -> new RangeBoundary(
                        "imageWidth",
                        null
                )
        );
    }
}